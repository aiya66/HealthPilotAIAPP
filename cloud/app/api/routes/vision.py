import asyncio
from fastapi import APIRouter, Depends
from app.api.deps import get_current_user
from app.core.doubao import analyze_image
from app.db.models import User
from app.schemas import VisionAnalyzeRequest, VisionAnalyzeResponse

router = APIRouter(prefix="/vision", tags=["vision"])


@router.post("/analyze", response_model=VisionAnalyzeResponse)
async def analyze_vision(
    payload: VisionAnalyzeRequest,
    user: User = Depends(get_current_user)
) -> VisionAnalyzeResponse:
    summary, confidence, provider = await asyncio.to_thread(
        analyze_image,
        payload.module,
        payload.image_url,
        payload.question
    )
    return VisionAnalyzeResponse(
        summary=summary,
        confidence=confidence,
        provider=provider
    )
