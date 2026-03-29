from fastapi import APIRouter
from app.api.routes import auth, backup, kg, sync, vision

api_router = APIRouter()
api_router.include_router(auth.router)
api_router.include_router(sync.router)
api_router.include_router(backup.router)
api_router.include_router(kg.router)
api_router.include_router(vision.router)
