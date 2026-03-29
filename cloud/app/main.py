from fastapi import FastAPI
from app.api.router import api_router
from app.core.config import settings
from app.db.neo4j import neo4j_client

app = FastAPI(title=settings.app_name)
app.include_router(api_router, prefix=settings.api_prefix)


@app.on_event("shutdown")
async def shutdown_event() -> None:
    await neo4j_client.close()
