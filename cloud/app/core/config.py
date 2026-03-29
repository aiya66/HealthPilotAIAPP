from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    app_name: str = "HealthPilot Cloud API"
    api_prefix: str = "/api/v1"
    database_url: str = "postgresql+asyncpg://postgres:postgres@localhost:5432/healthpilot"
    neo4j_uri: str = "bolt://localhost:7687"
    neo4j_user: str = "neo4j"
    neo4j_password: str = "neo4j_password"
    token_ttl_seconds: int = 86400
    doubao_api_key: str = ""
    doubao_model: str = "doubao-1.5-vision-pro-32k"
    doubao_base_url: str = "https://ark.cn-beijing.volces.com/api/v3/chat/completions"

    class Config:
        env_file = ".env"
settings = Settings()
    
