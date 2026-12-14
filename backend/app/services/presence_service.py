"""Presence measures recent authenticated HTTP activity, not an open socket."""

import time
from datetime import UTC, datetime, timedelta

from sqlalchemy.dialects.postgresql import insert as pg_insert
from sqlalchemy.dialects.sqlite import insert as sqlite_insert

from app.models.user_presence import UserPresence

ONLINE_WINDOW_SECONDS = 300
_ACTIVITY_THROTTLE_SECONDS = 30.0
# Keyed by (bind_id, user_id) so separate test engines/DBs always record initial activity.
_last_activity_monotonic: dict[tuple[int, object], float] = {}


async def record_activity(db, user_id):
    bind_key = (id(db.bind) if getattr(db, "bind", None) is not None else 0, user_id)
    now_mono = time.monotonic()
    last_recorded = _last_activity_monotonic.get(bind_key)
    if last_recorded is not None and (now_mono - last_recorded) < _ACTIVITY_THROTTLE_SECONDS:
        return

    now = datetime.now(UTC)
    insert = sqlite_insert if db.bind.dialect.name == "sqlite" else pg_insert
    statement = insert(UserPresence).values(user_id=user_id, last_seen_at=now)
    statement = statement.on_conflict_do_update(
        index_elements=[UserPresence.user_id],
        set_={"last_seen_at": now},
        where=UserPresence.last_seen_at < now - timedelta(seconds=30),
    )
    await db.execute(statement)
    await db.commit()
    _last_activity_monotonic[bind_key] = now_mono
