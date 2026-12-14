"""NearHelp AI — Smart SOS Engine Business Logic Service."""

import asyncio
import hashlib
import hmac
import logging
import secrets
import uuid
from datetime import UTC, datetime, timedelta

from fastapi import HTTPException, status
from sqlalchemy import desc, func, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import settings
from app.models.response import SOSResponse
from app.models.sos_event import SOSEvent
from app.models.timeline_event import TimelineEvent
from app.models.user import User
from app.schemas.ai import SeverityRequest
from app.schemas.sos import (
    SOSActiveListItem,
    SOSActiveListResponse,
    SOSCreateRequest,
    SOSCreateResponse,
    SOSDetailResponse,
    SOSEscalateRequest,
    SOSEscalationStatus,
    SOSResolveRequest,
    SOSResolveResponse,
    SOSResponseItem,
    SOSResponseRequest,
    TimelineEventItem,
)
from app.services.ai_client import ai_client
from app.services.geo_service import geo_service
from app.services.notification_service import notification_service
from app.services.ranking_service import ranking_service

logger = logging.getLogger(__name__)


class SOSService:
    """Core coordinator for Smart SOS emergency creation, PostGIS routing, and 3-layer escalation."""

    UNACCEPTED_STATUSES = ("SOS_TRIGGERED", "AI_TRIAGING")
    TERMINAL_STATUSES = ("RESOLVED", "CANCELLED", "EXPIRED")
    ENGAGED_RESPONSE_STATUSES = ("ACCEPTED", "EN_ROUTE", "ARRIVED", "ON_SCENE", "HANDOVER_108")

    @staticmethod
    def _normalize_utc(dt: datetime) -> datetime:
        """Ensure timestamps from SQLite or PostgreSQL compare cleanly in UTC."""
        return dt.replace(tzinfo=UTC) if dt.tzinfo is None else dt.astimezone(UTC)

    @classmethod
    def _is_response_window_expired(cls, event: SOSEvent, now_utc: datetime | None = None) -> bool:
        """Return True when an unaccepted SOS has exceeded the 5-minute response window."""
        if event.status not in cls.UNACCEPTED_STATUSES or event.created_at is None:
            return False
        now = now_utc or datetime.now(UTC)
        elapsed_sec = (now - cls._normalize_utc(event.created_at)).total_seconds()
        return elapsed_sec > settings.SOS_RESPONSE_WINDOW_SECONDS

    @classmethod
    def _expire_event_in_session(cls, db: AsyncSession, event: SOSEvent, now_utc: datetime | None = None) -> bool:
        """Transition an unaccepted SOS past the 5-minute window to EXPIRED in the current session."""
        now = now_utc or datetime.now(UTC)
        if not cls._is_response_window_expired(event, now):
            return False
        elapsed_sec = int(max(0, (now - cls._normalize_utc(event.created_at)).total_seconds()))
        event.status = "EXPIRED"
        event.resolved_at = now
        db.add(
            TimelineEvent(
                id=uuid.uuid4(),
                sos_event_id=event.id,
                actor_id=None,
                event_type="sos_expired",
                details={
                    "reason": "No responder responded within 5 minutes",
                    "elapsed_seconds": elapsed_sec,
                },
            )
        )
        return True

    @staticmethod
    def _extract_skill_names(raw_skills: list | None) -> list[str]:
        """Normalize skills collection into a clean list of string names."""
        if not raw_skills or not isinstance(raw_skills, list):
            return []
        names = []
        for s in raw_skills:
            if isinstance(s, dict):
                n = s.get("name") or s.get("skill_type") or ""
                if n:
                    names.append(str(n))
            elif isinstance(s, str) and s:
                names.append(s)
        return names

    @classmethod
    def _build_escalation_status(cls, event: SOSEvent, elapsed_seconds: int = 0) -> SOSEscalationStatus:
        """Construct escalation status DTO based on active layer and elapsed time."""
        layer = event.escalation_layer or 1
        if elapsed_seconds >= 60:
            layer = 2

        descriptions = {
            1: f"Layer 1: Community Network Radial Dispatch ({int(event.current_radius_meters)}m)",
            2: "Layer 2: Direct 108/112 Municipal Ambulance Gateway Active",
            3: "Layer 3: Guided Self-Care AI Fallback (Cached Protocol)",
        }

        emergency_number_map = {
            "fire": "101",
            "crime": "100",
            "gas_leak": "101",
            "medical": "108",
        }
        emergency_num = emergency_number_map.get(event.crisis_type, "108")

        return SOSEscalationStatus(
            current_layer=layer,
            current_radius_meters=float(event.current_radius_meters),
            max_radius_meters=float(event.max_radius_meters),
            elapsed_seconds=elapsed_seconds,
            auto_call_108_triggered=bool(event.auto_call_108_triggered or layer >= 2),
            recommended_emergency_number=emergency_num,
            offline_fallback_ready=True,
            layer_description=descriptions.get(layer, descriptions[1]),
        )

    @classmethod
    async def create_sos_event(
        cls,
        db: AsyncSession,
        user: User | None,
        req: SOSCreateRequest,
        idempotency_key: str | None = None,
    ) -> SOSCreateResponse:
        """Create and dispatch a new SOS emergency event, safely replaying mobile retries."""
        fingerprint = hashlib.sha256(req.model_dump_json().encode()).hexdigest()
        event_id = uuid.uuid5(uuid.NAMESPACE_URL, f"nearhelp:sos:{user.id if user else 'guest'}:{idempotency_key}") if idempotency_key else uuid.uuid4()
        existing = (await db.execute(select(SOSEvent).where(SOSEvent.id == event_id))).scalars().first()
        if existing:
            if (existing.metadata_info or {}).get("request_fingerprint") != fingerprint:
                raise HTTPException(status_code=409, detail="This request key was already used with different SOS details.")
            detail = await cls.get_sos_details(db, event_id)
            return SOSCreateResponse(**detail.model_dump())
        # 1. AI Triage Prediction
        severity_req = SeverityRequest(
            emergency_type=req.crisis_type,
            sub_type=req.sub_type,
            text=req.description or req.voice_transcript,
            detected_symptoms=req.symptoms or [],
        )
        ai_triage = await ai_client.predict_severity(severity_req)

        # 2. Determine initial search radius based on clinical severity
        if req.initial_radius_meters:
            initial_radius = req.initial_radius_meters
        else:
            initial_radius = float(ai_triage.recommended_radius_km * 1000.0)

        # 3. Create SOSEvent DB Entity
        broadcaster_id = user.id if (user and not req.is_anonymous) else None
        guest_cancel_token = secrets.token_urlsafe(32) if user is None else None
        metadata_info = {
            "voice_transcript": req.voice_transcript,
            "photo_url": req.photo_url,
            "created_via": "smart_sos_engine",
            "request_fingerprint": fingerprint,
        }
        if guest_cancel_token:
            metadata_info["guest_cancel_token_hash"] = hashlib.sha256(guest_cancel_token.encode()).hexdigest()

        sos_event = SOSEvent(
            id=event_id,
            broadcaster_id=broadcaster_id,
            crisis_type=req.crisis_type,
            sub_type=req.sub_type or ai_triage.sub_type if hasattr(ai_triage, "sub_type") else req.sub_type,
            severity_score=ai_triage.severity_score,
            severity_level=ai_triage.severity_level,
            priority=ai_triage.priority,
            description=req.description or req.voice_transcript,
            symptoms=req.symptoms or [],
            immediate_action=ai_triage.recommended_actions[0] if ai_triage.recommended_actions else None,
            required_skills=ai_triage.required_responder_skills,
            latitude=req.latitude,
            longitude=req.longitude,
            address=req.address,
            sub_address=req.sub_address,
            status="SOS_TRIGGERED",
            is_anonymous=req.is_anonymous,
            current_radius_meters=initial_radius,
            max_radius_meters=5000.0,
            escalation_layer=1,
            auto_call_108_triggered=ai_triage.auto_call_emergency_services,
            ai_triage_data=ai_triage.model_dump(),
            metadata_info=metadata_info,
        )

        # Set user location if known
        if user and not user.is_anonymous:
            await geo_service.update_user_location(db, user.id, req.latitude, req.longitude)

        db.add(sos_event)

        # 4. Insert Timeline Event: "sos_created"
        timeline_create = TimelineEvent(
            id=uuid.uuid4(),
            sos_event_id=event_id,
            actor_id=broadcaster_id,
            event_type="sos_created",
            details={
                "crisis_type": req.crisis_type,
                "sub_type": req.sub_type,
                "is_anonymous": req.is_anonymous,
                "initial_radius_meters": initial_radius,
            },
        )
        db.add(timeline_create)

        # 5. Insert Timeline Event: "ai_classified"
        timeline_ai = TimelineEvent(
            id=uuid.uuid4(),
            sos_event_id=event_id,
            actor_id=None,
            event_type="ai_classified",
            details={
                "severity_score": ai_triage.severity_score,
                "severity_level": ai_triage.severity_level,
                "priority": ai_triage.priority,
                "required_skills": ai_triage.required_responder_skills,
                "immediate_action": sos_event.immediate_action,
            },
        )
        db.add(timeline_ai)

        try:
            await db.commit()
        except IntegrityError:
            await db.rollback()
            if not idempotency_key:
                raise
            existing = (await db.execute(select(SOSEvent).where(SOSEvent.id == event_id))).scalars().first()
            if not existing or (existing.metadata_info or {}).get("request_fingerprint") != fingerprint:
                raise HTTPException(status_code=409, detail="SOS request conflicts with an existing incident.") from None
            detail = await cls.get_sos_details(db, event_id)
            return SOSCreateResponse(**detail.model_dump())
        await db.refresh(sos_event)

        # 6. PostGIS Spatial Dispatch & Responder Ranking
        candidates = await geo_service.find_nearby_active_responders(
            db=db,
            latitude=req.latitude,
            longitude=req.longitude,
            radius_meters=initial_radius,
            exclude_user_id=broadcaster_id,
        )

        ranked_responders = ranking_service.rank_responders(
            candidates=candidates,
            max_radius_meters=sos_event.max_radius_meters,
            required_skills=sos_event.required_skills,
            severity_level=sos_event.severity_level,
        )

        # 7. Fan-out Push Notifications to Ranked Candidates concurrently
        candidate_tokens = {str(u.id): u.fcm_token for u, _ in candidates}
        delivered_count = 0
        if ranked_responders:
            tasks = [
                notification_service.send_emergency_dispatch_alert(
                    user_id=responder.responder_id,
                    fcm_token=candidate_tokens.get(str(responder.responder_id)),
                    sos_event_id=event_id,
                    crisis_type=sos_event.crisis_type,
                    severity=sos_event.priority,
                    distance_str=f"{int(responder.distance_meters)}m",
                    eta_str=f"{responder.eta_minutes} min",
                    required_skills=sos_event.required_skills,
                )
                for responder in ranked_responders
            ]
            deliveries = await asyncio.gather(*tasks, return_exceptions=True)
            for delivery in deliveries:
                if isinstance(delivery, dict):
                    delivered_count += int(delivery.get("delivered", False))
                else:
                    logger.debug(f"Notification delivery log: {delivery}")

        escalation_status = cls._build_escalation_status(sos_event, elapsed_seconds=0)

        return SOSCreateResponse(
            id=sos_event.id,
            broadcaster_id=sos_event.broadcaster_id,
            status=sos_event.status,
            crisis_type=sos_event.crisis_type,
            sub_type=sos_event.sub_type,
            severity_score=sos_event.severity_score,
            severity_level=sos_event.severity_level,
            priority=sos_event.priority,
            immediate_action=sos_event.immediate_action,
            required_skills=sos_event.required_skills,
            latitude=sos_event.latitude,
            longitude=sos_event.longitude,
            address=sos_event.address,
            sub_address=sos_event.sub_address,
            is_anonymous=sos_event.is_anonymous,
            current_radius_meters=sos_event.current_radius_meters,
            escalation=escalation_status,
            top_ranked_responders=ranked_responders,
            candidates_notified_count=delivered_count,
            guest_cancel_token=guest_cancel_token,
            created_at=sos_event.created_at,
        )

    @classmethod
    async def _broadcast_incident_update(
        cls,
        db: AsyncSession,
        sos_id: uuid.UUID,
        timeline_entry: TimelineEvent | None = None,
        actor_name: str | None = None,
    ) -> None:
        """Push timeline event and tracking snapshot to connected WebSocket clients immediately."""
        try:
            from app.core.websocket_manager import ws_manager
            from app.schemas.tracking import TimelineTrackingEvent
            from app.services.tracking_service import tracking_service

            if timeline_entry is not None:
                await ws_manager.broadcast_to_incident(
                    sos_id,
                    TimelineTrackingEvent(
                        id=timeline_entry.id,
                        sos_event_id=sos_id,
                        actor_id=timeline_entry.actor_id,
                        actor_name=actor_name,
                        event_type=timeline_entry.event_type,
                        details=timeline_entry.details or {},
                        timestamp=timeline_entry.timestamp or datetime.now(UTC),
                    ),
                )

            snapshot = await tracking_service.build_tracking_snapshot(
                db=db,
                incident_id=sos_id,
                connected_clients_count=ws_manager.get_connected_count(sos_id),
            )
            if snapshot is not None:
                await ws_manager.broadcast_to_incident(sos_id, snapshot)
        except Exception as e:
            logger.debug(f"WebSocket broadcast notice for SOS {sos_id}: {e}")

    @classmethod
    async def get_sos_details(
        cls,
        db: AsyncSession,
        sos_id: uuid.UUID,
        requester: User | None = None,
    ) -> SOSDetailResponse:
        """Fetch complete details, response tracking, and timeline for an emergency."""
        stmt = select(SOSEvent).where(SOSEvent.id == sos_id)
        res = await db.execute(stmt)
        event = res.scalars().first()

        if not event:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"SOS emergency with ID '{sos_id}' was not found.",
            )

        if cls._expire_event_in_session(db, event):
            await db.commit()
            await db.refresh(event)

        # Fetch responses
        resp_stmt = select(SOSResponse).where(SOSResponse.sos_event_id == sos_id).order_by(SOSResponse.joined_at.asc())
        resp_res = await db.execute(resp_stmt)
        responses = resp_res.scalars().all()

        # Fetch timeline
        time_stmt = (
            select(TimelineEvent).where(TimelineEvent.sos_event_id == sos_id).order_by(TimelineEvent.timestamp.asc())
        )
        time_res = await db.execute(time_stmt)
        timeline_records = time_res.scalars().all()

        # Batch-load broadcaster, responders, and timeline actors in one query
        user_ids: set[uuid.UUID] = set()
        if event.broadcaster_id:
            user_ids.add(event.broadcaster_id)
        for r in responses:
            user_ids.add(r.responder_id)
        for t in timeline_records:
            if t.actor_id:
                user_ids.add(t.actor_id)

        users_by_id: dict[uuid.UUID, User] = {}
        if user_ids:
            u_res = await db.execute(select(User).where(User.id.in_(user_ids)))
            users_by_id = {u.id: u for u in u_res.scalars().all()}

        broadcaster_name = None
        broadcaster_phone = None
        if event.broadcaster_id:
            broadcaster = users_by_id.get(event.broadcaster_id)
            if broadcaster:
                broadcaster_name = broadcaster.name
                if requester is not None and not event.is_anonymous:
                    broadcaster_phone = broadcaster.phone

        response_items: list[SOSResponseItem] = []
        for r in responses:
            r_user = users_by_id.get(r.responder_id)
            r_name = r_user.name if r_user else f"Responder #{str(r.responder_id)[:6]}"
            r_phone = r_user.phone if (r_user and requester is not None) else None
            r_trust = float(r_user.trust_score) if r_user else 50.0

            response_items.append(
                SOSResponseItem(
                    id=r.id,
                    sos_event_id=r.sos_event_id,
                    responder_id=r.responder_id,
                    responder_name=r_name,
                    responder_phone=r_phone,
                    responder_trust_score=r_trust,
                    responder_skills=cls._extract_skill_names(r_user.skills) if r_user else [],
                    status=r.status,
                    initial_distance_meters=r.initial_distance_meters,
                    initial_eta_seconds=r.initial_eta_seconds,
                    ranking_score=r.ranking_score,
                    joined_at=r.joined_at,
                    arrived_at=r.arrived_at,
                )
            )

        timeline_items: list[TimelineEventItem] = []
        for t in timeline_records:
            actor = users_by_id.get(t.actor_id) if t.actor_id else None
            timeline_items.append(
                TimelineEventItem(
                    id=t.id,
                    sos_event_id=t.sos_event_id,
                    actor_id=t.actor_id,
                    actor_name=actor.name if actor else None,
                    event_type=t.event_type,
                    details=t.details,
                    timestamp=t.timestamp,
                )
            )

        # Compute elapsed seconds
        now_utc = datetime.now(UTC)
        created_time = event.created_at.replace(tzinfo=UTC) if event.created_at.tzinfo is None else event.created_at
        elapsed_sec = int(max(0, (now_utc - created_time).total_seconds()))

        escalation_status = cls._build_escalation_status(event, elapsed_seconds=elapsed_sec)

        return SOSDetailResponse(
            id=event.id,
            broadcaster_id=event.broadcaster_id,
            broadcaster_name=broadcaster_name,
            broadcaster_phone=broadcaster_phone,
            status=event.status,
            crisis_type=event.crisis_type,
            sub_type=event.sub_type,
            severity_score=event.severity_score,
            severity_level=event.severity_level,
            priority=event.priority,
            description=event.description,
            symptoms=event.symptoms,
            immediate_action=event.immediate_action,
            required_skills=event.required_skills,
            latitude=event.latitude,
            longitude=event.longitude,
            address=event.address,
            sub_address=event.sub_address,
            is_anonymous=event.is_anonymous,
            current_radius_meters=event.current_radius_meters,
            escalation=escalation_status,
            responses=response_items,
            timeline=timeline_items,
            ai_triage_data=event.ai_triage_data,
            created_at=event.created_at,
            resolved_at=event.resolved_at,
        )

    @classmethod
    async def respond_to_sos(
        cls,
        db: AsyncSession,
        responder: User,
        sos_id: uuid.UUID,
        req: SOSResponseRequest,
    ) -> SOSResponseItem:
        """Handle responder acceptance or decline of an emergency alert."""
        # 1. Fetch SOS Event
        stmt = select(SOSEvent).where(SOSEvent.id == sos_id)
        res = await db.execute(stmt)
        event = res.scalars().first()

        if not event:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="SOS emergency event not found.",
            )

        now_utc = datetime.now(UTC)
        if cls._expire_event_in_session(db, event, now_utc):
            await db.commit()
            await db.refresh(event)

        if event.status in cls.TERMINAL_STATUSES:
            detail_msg = (
                "This SOS request expired after 5 minutes without a responder response."
                if event.status == "EXPIRED"
                else f"Cannot respond to an emergency with status '{event.status}'."
            )
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail=detail_msg,
            )

        if responder.id == event.broadcaster_id:
            raise HTTPException(status_code=400, detail="You cannot respond to your own SOS.")

        # Check existing response record before evaluating new-responder 5-minute cutoff
        existing_resp_stmt = select(SOSResponse).where(
            SOSResponse.sos_event_id == sos_id,
            SOSResponse.responder_id == responder.id,
        )
        existing_res = await db.execute(existing_resp_stmt)
        response_record = existing_res.scalars().first()
        already_engaged = bool(
            response_record and response_record.status in cls.ENGAGED_RESPONSE_STATUSES
        )

        if not already_engaged and event.created_at is not None:
            elapsed_sec = (now_utc - cls._normalize_utc(event.created_at)).total_seconds()
            if elapsed_sec > settings.SOS_RESPONSE_WINDOW_SECONDS:
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail="This SOS request is past the 5-minute response window and is no longer accepting new responders.",
                )

        # 2. Update responder coordinate if provided
        if req.current_latitude is not None and req.current_longitude is not None:
            await geo_service.update_user_location(db, responder.id, req.current_latitude, req.current_longitude)
            dist_meters = geo_service.calculate_distance(
                req.current_latitude, req.current_longitude, event.latitude, event.longitude
            )
        else:
            # Fallback calculation
            dist_meters = 800.0

        # Calculate initial ETA seconds
        eta_seconds = int((req.eta_minutes * 60) if req.eta_minutes else (dist_meters / 5.55))

        if response_record:
            response_record.status = req.status
            if req.status == "ARRIVED":
                response_record.arrived_at = datetime.now(UTC)
        else:
            # Compute score
            ranked_item = ranking_service.score_responder(
                user=responder,
                distance_meters=dist_meters,
                max_radius_meters=event.max_radius_meters,
                required_skills=event.required_skills,
            )

            response_record = SOSResponse(
                id=uuid.uuid4(),
                sos_event_id=sos_id,
                responder_id=responder.id,
                status=req.status,
                initial_distance_meters=round(dist_meters, 1),
                initial_eta_seconds=eta_seconds,
                ranking_score=ranked_item.total_ranking_score,
                joined_at=datetime.now(UTC),
                arrived_at=datetime.now(UTC) if req.status == "ARRIVED" else None,
            )
            db.add(response_record)

        # 3. Transition event status to RESPONDER_ACCEPTED if first responder
        if req.status in ("ACCEPTED", "EN_ROUTE") and event.status in ("SOS_TRIGGERED", "AI_TRIAGING"):
            event.status = "RESPONDER_ACCEPTED"

        # 4. Log Timeline Event: "response_accepted"
        timeline_entry = TimelineEvent(
            id=uuid.uuid4(),
            sos_event_id=sos_id,
            actor_id=responder.id,
            event_type="response_accepted" if req.status != "ARRIVED" else "responder_arrived",
            details={
                "responder_name": responder.name or "Volunteer",
                "status": req.status,
                "initial_distance_meters": dist_meters,
                "eta_minutes": req.eta_minutes or round(eta_seconds / 60.0, 1),
            },
        )
        db.add(timeline_entry)

        await db.commit()
        await db.refresh(response_record)

        await cls._broadcast_incident_update(
            db=db,
            sos_id=sos_id,
            timeline_entry=timeline_entry,
            actor_name=responder.name or "Volunteer",
        )

        # 5. Notify broadcaster if not anonymous
        if event.broadcaster_id and req.status in ("ACCEPTED", "EN_ROUTE", "ARRIVED"):
            try:
                victim = (await db.execute(select(User).where(User.id == event.broadcaster_id))).scalars().first()
                await notification_service.send_responder_arrival_notification(
                    fcm_token=victim.fcm_token if victim else None,
                    victim_id=event.broadcaster_id,
                    sos_event_id=sos_id,
                    responder_name=responder.name or "A verified volunteer",
                    eta_str=f"{round(eta_seconds / 60.0, 1)} min",
                )
            except Exception as e:
                logger.debug(f"Victim notification delivery log: {e}")

        return SOSResponseItem(
            id=response_record.id,
            sos_event_id=response_record.sos_event_id,
            responder_id=response_record.responder_id,
            responder_name=responder.name or f"Volunteer #{str(responder.id)[:6]}",
            responder_phone=responder.phone,
            responder_trust_score=float(responder.trust_score),
            responder_skills=cls._extract_skill_names(responder.skills),
            status=response_record.status,
            initial_distance_meters=response_record.initial_distance_meters,
            initial_eta_seconds=response_record.initial_eta_seconds,
            ranking_score=response_record.ranking_score,
            joined_at=response_record.joined_at,
            arrived_at=response_record.arrived_at,
        )

    @classmethod
    async def escalate_sos(
        cls,
        db: AsyncSession,
        sos_id: uuid.UUID,
        req: SOSEscalateRequest,
    ) -> SOSEscalationStatus:
        """Evaluate and apply 3-Layer Escalation (radius expansion, 108/112 auto-call, AI fallback)."""
        stmt = select(SOSEvent).where(SOSEvent.id == sos_id)
        res = await db.execute(stmt)
        event = res.scalars().first()

        if not event:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="SOS emergency event not found.",
            )

        if cls._expire_event_in_session(db, event):
            await db.commit()
            await db.refresh(event)

        if event.status in cls.TERMINAL_STATUSES:
            return cls._build_escalation_status(event)

        elapsed = req.elapsed_seconds if req.elapsed_seconds is not None else 35
        old_radius = event.current_radius_meters
        new_radius = old_radius
        old_layer = event.escalation_layer
        new_layer = old_layer

        # Layer 1: Auto-radius expansion gates (30s: 2x, 45s: 3x)
        if 30 <= elapsed < 60:
            if elapsed < 45:
                # 2x radius expansion
                new_radius = min(float(event.max_radius_meters), old_radius * 2.0)
            else:
                # 3x radius expansion
                new_radius = min(float(event.max_radius_meters), old_radius * 3.0)
            new_layer = 1
        elif elapsed >= 60 or req.force_layer == 2:
            # Layer 2: Municipal Ambulance Gateway Auto-Call
            new_layer = 2
            event.auto_call_108_triggered = True
            new_radius = float(event.max_radius_meters)

        if req.force_layer == 3:
            new_layer = 3

        event.current_radius_meters = new_radius
        event.escalation_layer = new_layer

        # Log timeline expansion if radius changed
        if new_radius > old_radius:
            timeline_exp = TimelineEvent(
                id=uuid.uuid4(),
                sos_event_id=sos_id,
                actor_id=None,
                event_type="radius_expanded",
                details={
                    "old_radius_meters": old_radius,
                    "new_radius_meters": new_radius,
                    "elapsed_seconds": elapsed,
                },
            )
            db.add(timeline_exp)

        # Log timeline layer transition
        if new_layer != old_layer:
            timeline_layer = TimelineEvent(
                id=uuid.uuid4(),
                sos_event_id=sos_id,
                actor_id=None,
                event_type="escalation_layer_updated",
                details={
                    "layer": new_layer,
                    "reason": f"Elapsed {elapsed}s without on-scene volunteer response",
                },
            )
            db.add(timeline_layer)

        await db.commit()
        await db.refresh(event)

        # If radius expanded, notify newly covered responders
        if new_radius > old_radius:
            candidates = await geo_service.find_nearby_active_responders(
                db=db,
                latitude=event.latitude,
                longitude=event.longitude,
                radius_meters=new_radius,
                exclude_user_id=event.broadcaster_id,
            )
            ranked_new = ranking_service.rank_responders(
                candidates=candidates,
                max_radius_meters=event.max_radius_meters,
                required_skills=event.required_skills,
                severity_level=event.severity_level,
            )
            candidate_tokens = {str(u.id): u.fcm_token for u, _ in candidates}
            if ranked_new:
                await asyncio.gather(
                    *(
                        notification_service.send_emergency_dispatch_alert(
                            user_id=resp.responder_id,
                            fcm_token=candidate_tokens.get(str(resp.responder_id)),
                            sos_event_id=sos_id,
                            crisis_type=event.crisis_type,
                            severity=event.priority,
                            distance_str=f"{int(resp.distance_meters)}m",
                            eta_str=f"{resp.eta_minutes} min",
                            required_skills=event.required_skills,
                        )
                        for resp in ranked_new
                    ),
                    return_exceptions=True,
                )

        return cls._build_escalation_status(event, elapsed_seconds=elapsed)

    @classmethod
    async def resolve_sos(
        cls,
        db: AsyncSession,
        actor: User,
        sos_id: uuid.UUID,
        req: SOSResolveRequest,
    ) -> SOSResolveResponse:
        """Mark an SOS emergency resolved, recording post-incident feedback and updating reputation scores."""
        stmt = select(SOSEvent).where(SOSEvent.id == sos_id).with_for_update()
        res = await db.execute(stmt)
        event = res.scalars().first()

        if not event:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="SOS emergency event not found.",
            )

        if actor.id != event.broadcaster_id and not actor.is_superuser:
            raise HTTPException(status_code=403, detail="Only the incident owner or an administrator can resolve this SOS.")
        if event.status in cls.TERMINAL_STATUSES:
            raise HTTPException(status_code=409, detail="This incident has already ended.")

        event.status = "RESOLVED"
        event.resolved_at = datetime.now(UTC)

        # Fetch active responders to apply reputation updates
        resp_stmt = select(SOSResponse).where(
            SOSResponse.sos_event_id == sos_id,
            SOSResponse.status.in_(["ACCEPTED", "ARRIVED", "EN_ROUTE"]),
        )
        resp_res = await db.execute(resp_stmt)
        responses = resp_res.scalars().all()

        reputation_updates = []
        for r in responses:
            r.feedback_score = req.feedback_score or 5.0
            r.feedback_notes = req.resolution_notes

            # Reward responding volunteer: +3 for successful response, +2 for high feedback
            user_stmt = select(User).where(User.id == r.responder_id)
            user_res = await db.execute(user_stmt)
            responder_user = user_res.scalars().first()

            if responder_user:
                score_delta = 3.0
                if (req.feedback_score or 5.0) >= 4.0:
                    score_delta += 2.0
                old_score = responder_user.trust_score
                responder_user.trust_score = min(100.0, old_score + score_delta)
                reputation_updates.append({
                    "responder_id": str(responder_user.id),
                    "responder_name": responder_user.name,
                    "old_trust_score": old_score,
                    "new_trust_score": responder_user.trust_score,
                    "delta": score_delta,
                })

        # Insert Timeline Event: "sos_resolved"
        timeline_res = TimelineEvent(
            id=uuid.uuid4(),
            sos_event_id=sos_id,
            actor_id=actor.id,
            event_type="sos_resolved",
            details={
                "resolved_by": req.resolved_by,
                "notes": req.resolution_notes,
                "feedback_score": req.feedback_score,
            },
        )
        db.add(timeline_res)

        await db.commit()
        await db.refresh(event)

        await cls._broadcast_incident_update(
            db=db,
            sos_id=sos_id,
            timeline_entry=timeline_res,
            actor_name=actor.name,
        )

        return SOSResolveResponse(
            id=event.id,
            status="RESOLVED",
            resolved_at=event.resolved_at,
            message="Emergency successfully resolved. Responder trust scores updated.",
            reputation_updates=reputation_updates,
        )

    @classmethod
    async def cancel_sos(
        cls,
        db: AsyncSession,
        actor: User | None,
        sos_id: uuid.UUID,
        cancel_token: str | None = None,
    ) -> dict:
        event = (await db.execute(select(SOSEvent).where(SOSEvent.id == sos_id).with_for_update())).scalars().first()
        if not event:
            raise HTTPException(status_code=404, detail="Incident not found.")

        stored_hash = (event.metadata_info or {}).get("guest_cancel_token_hash")
        token_valid = bool(
            cancel_token
            and stored_hash
            and hmac.compare_digest(stored_hash, hashlib.sha256(cancel_token.encode()).hexdigest())
        )
        if actor is not None:
            if event.broadcaster_id != actor.id and not actor.is_superuser and not token_valid:
                raise HTTPException(status_code=403, detail="Only the incident owner can cancel this SOS.")
        elif not token_valid:
            if not cancel_token:
                raise HTTPException(
                    status_code=status.HTTP_401_UNAUTHORIZED,
                    detail="Authentication credentials were not provided.",
                    headers={"WWW-Authenticate": "Bearer"},
                )
            raise HTTPException(status_code=403, detail="Invalid cancel token for this SOS.")

        if event.status not in cls.TERMINAL_STATUSES:
            event.status = "CANCELLED"
            event.resolved_at = datetime.now(UTC)
            timeline_cancel = TimelineEvent(
                id=uuid.uuid4(),
                sos_event_id=sos_id,
                actor_id=actor.id if actor else None,
                event_type="sos_cancelled",
                details={"cancelled_by": "guest"} if actor is None else {},
            )
            db.add(timeline_cancel)
            await db.commit()
            await cls._broadcast_incident_update(
                db=db,
                sos_id=sos_id,
                timeline_entry=timeline_cancel,
                actor_name=actor.name if actor else None,
            )
        return {"id": str(event.id), "status": event.status}

    @classmethod
    async def get_active_events(
        cls,
        db: AsyncSession,
        user: User | None = None,
        latitude: float | None = None,
        longitude: float | None = None,
        radius_meters: float | None = None,
        limit: int = 50,
    ) -> SOSActiveListResponse:
        """Fetch recent active SOS broadcasts, expiring unaccepted ones older than 5 minutes."""
        now_utc = datetime.now(UTC)
        unaccepted_cutoff = now_utc - timedelta(seconds=settings.SOS_RESPONSE_WINDOW_SECONDS)
        accepted_cutoff = now_utc - timedelta(seconds=settings.SOS_ACTIVE_ACCEPTED_TTL_SECONDS)

        # Auto-expire any unaccepted SOS events older than the 5-minute response window.
        stale_stmt = select(SOSEvent).where(
            SOSEvent.status.in_(cls.UNACCEPTED_STATUSES),
            SOSEvent.created_at < unaccepted_cutoff,
        )
        stale_events = (await db.execute(stale_stmt)).scalars().all()
        expired_any = False
        for stale_ev in stale_events:
            if cls._expire_event_in_session(db, stale_ev, now_utc):
                expired_any = True
        if expired_any:
            await db.commit()

        stmt = (
            select(SOSEvent)
            .where(
                SOSEvent.status.not_in(cls.TERMINAL_STATUSES),
                SOSEvent.created_at >= accepted_cutoff,
            )
            .order_by(desc(SOSEvent.created_at))
            .limit(limit)
        )
        res = await db.execute(stmt)
        events = res.scalars().all()

        filtered_events: list[tuple[SOSEvent, float | None]] = []
        for ev in events:
            # Skip unaccepted events whose 5-minute response window elapsed (handles naive SQLite timestamps cleanly).
            if ev.status in cls.UNACCEPTED_STATUSES and cls._is_response_window_expired(ev, now_utc):
                continue
            if ev.created_at is not None and (now_utc - cls._normalize_utc(ev.created_at)).total_seconds() > settings.SOS_ACTIVE_ACCEPTED_TTL_SECONDS:
                continue

            dist = None
            if latitude is not None and longitude is not None:
                dist = round(geo_service.calculate_distance(latitude, longitude, ev.latitude, ev.longitude), 1)
                if radius_meters is not None and dist > radius_meters:
                    continue
            filtered_events.append((ev, dist))

        # Batch-load response counts and non-anonymous broadcaster names in 2 queries instead of 2*N queries.
        response_counts: dict[uuid.UUID, int] = {}
        broadcaster_names: dict[uuid.UUID, str | None] = {}
        if filtered_events:
            ev_ids = [ev.id for ev, _ in filtered_events]
            cnt_stmt = (
                select(SOSResponse.sos_event_id, func.count(SOSResponse.id))
                .where(SOSResponse.sos_event_id.in_(ev_ids))
                .group_by(SOSResponse.sos_event_id)
            )
            for eid, cnt in (await db.execute(cnt_stmt)).all():
                response_counts[eid] = int(cnt)

            b_ids = {ev.broadcaster_id for ev, _ in filtered_events if ev.broadcaster_id and not ev.is_anonymous}
            if b_ids:
                b_stmt = select(User.id, User.name).where(User.id.in_(b_ids))
                for uid, uname in (await db.execute(b_stmt)).all():
                    broadcaster_names[uid] = uname

        active_items: list[SOSActiveListItem] = []
        for ev, dist in filtered_events:
            broadcaster_name = broadcaster_names.get(ev.broadcaster_id) if (ev.broadcaster_id and not ev.is_anonymous) else None
            active_items.append(
                SOSActiveListItem(
                    id=ev.id,
                    broadcaster_id=ev.broadcaster_id,
                    broadcaster_name=broadcaster_name,
                    crisis_type=ev.crisis_type,
                    sub_type=ev.sub_type,
                    severity_score=ev.severity_score,
                    severity_level=ev.severity_level,
                    priority=ev.priority,
                    status=ev.status,
                    latitude=ev.latitude,
                    longitude=ev.longitude,
                    address=ev.address,
                    distance_meters=dist,
                    responders_count=response_counts.get(ev.id, 0),
                    is_anonymous=ev.is_anonymous,
                    created_at=ev.created_at,
                )
            )

        return SOSActiveListResponse(active_events=active_items, total_count=len(active_items))


sos_service = SOSService()
