from pydantic import BaseModel, Field


class RegisterRequest(BaseModel):
    username: str = Field(min_length=3, max_length=64)
    password: str = Field(min_length=6, max_length=128)


class LoginRequest(BaseModel):
    username: str
    password: str


class TokenResponse(BaseModel):
    token: str
    expires_at: int


class SyncRequest(BaseModel):
    module: str
    payload: dict


class SyncResponse(BaseModel):
    record_id: int
    created_at: int


class BackupItem(BaseModel):
    module: str
    payload: dict
    created_at: int


class BackupResponse(BaseModel):
    items: list[BackupItem]


class KGQueryResponse(BaseModel):
    results: list[dict]


class VisionAnalyzeRequest(BaseModel):
    module: str = Field(min_length=1, max_length=32)
    image_url: str = Field(min_length=5, max_length=2048)
    question: str = Field(default="请识别图片中的健康相关信息并简要说明", min_length=1, max_length=500)


class VisionAnalyzeResponse(BaseModel):
    summary: str
    confidence: int
    provider: str
