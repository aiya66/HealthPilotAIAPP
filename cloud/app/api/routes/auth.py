import datetime
import uuid
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from app.core.config import settings
from app.core.security import generate_token, hash_password, verify_password
from app.db.models import User, UserSession
from app.db.postgres import get_session
from app.schemas import LoginRequest, RegisterRequest, TokenResponse

router = APIRouter(prefix="/auth", tags=["auth"])


@router.post("/register", response_model=TokenResponse)
async def register(payload: RegisterRequest, session: AsyncSession = Depends(get_session)) -> TokenResponse:
    result = await session.execute(select(User).where(User.username == payload.username))
    if result.scalar_one_or_none() is not None:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="用户名已存在")

    user_id = str(uuid.uuid4())
    user = User(
        id=user_id,
        username=payload.username,
        password_hash=hash_password(payload.password)
    )
    token = generate_token()
    expires_at = datetime.datetime.utcnow() + datetime.timedelta(seconds=settings.token_ttl_seconds)
    user_session = UserSession(token=token, user_id=user_id, expires_at=expires_at)

    session.add(user)
    session.add(user_session)
    await session.commit()
    return TokenResponse(token=token, expires_at=int(expires_at.timestamp()))


@router.post("/login", response_model=TokenResponse)
async def login(payload: LoginRequest, session: AsyncSession = Depends(get_session)) -> TokenResponse:
    result = await session.execute(select(User).where(User.username == payload.username))
    user = result.scalar_one_or_none()
    if user is None or not verify_password(payload.password, user.password_hash):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="账号或密码错误")

    token = generate_token()
    expires_at = datetime.datetime.utcnow() + datetime.timedelta(seconds=settings.token_ttl_seconds)
    user_session = UserSession(token=token, user_id=user.id, expires_at=expires_at)
    session.add(user_session)
    await session.commit()
    return TokenResponse(token=token, expires_at=int(expires_at.timestamp()))
