import datetime
from fastapi import APIRouter, Depends
from sqlalchemy.ext.asyncio import AsyncSession
from app.api.deps import get_current_user
from app.db.models import HealthRecord, User
from app.db.postgres import get_session
from app.schemas import SyncRequest, SyncResponse

router = APIRouter(prefix="/sync", tags=["sync"])


def sanitize_payload(payload: dict) -> dict:
    redacted_keys = {"name", "phone", "id_card", "email"}
    return {key: value for key, value in payload.items() if key not in redacted_keys}


@router.post("/data", response_model=SyncResponse)
async def sync_data(
    payload: SyncRequest,
    user: User = Depends(get_current_user),
    session: AsyncSession = Depends(get_session)
) -> SyncResponse:
    record = HealthRecord(
        user_id=user.id,
        module=payload.module,
        payload=sanitize_payload(payload.payload),
        created_at=datetime.datetime.utcnow()
    )
    session.add(record)
    await session.commit()
    await session.refresh(record)
    return SyncResponse(record_id=record.id, created_at=int(record.created_at.timestamp()))
