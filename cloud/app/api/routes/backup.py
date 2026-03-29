from fastapi import APIRouter, Depends
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from app.api.deps import get_current_user
from app.db.models import HealthRecord, User
from app.db.postgres import get_session
from app.schemas import BackupItem, BackupResponse

router = APIRouter(prefix="/backup", tags=["backup"])


@router.get("/data", response_model=BackupResponse)
async def backup_data(
    user: User = Depends(get_current_user),
    session: AsyncSession = Depends(get_session)
) -> BackupResponse:
    result = await session.execute(
        select(HealthRecord).where(HealthRecord.user_id == user.id).order_by(HealthRecord.created_at.desc())
    )
    records = result.scalars().all()
    items = [
        BackupItem(
            module=record.module,
            payload=record.payload,
            created_at=int(record.created_at.timestamp())
        )
        for record in records
    ]
    return BackupResponse(items=items)
