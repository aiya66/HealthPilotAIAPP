from neo4j import AsyncGraphDatabase
from app.core.config import settings


class Neo4jClient:
    def __init__(self) -> None:
        self._driver = AsyncGraphDatabase.driver(
            settings.neo4j_uri,
            auth=(settings.neo4j_user, settings.neo4j_password)
        )

    async def close(self) -> None:
        await self._driver.close()

    async def run_query(self, cypher: str, params: dict) -> list[dict]:
        async with self._driver.session() as session:
            result = await session.run(cypher, params)
            records = []
            async for record in result:
                records.append(record.data())
            return records


neo4j_client = Neo4jClient()
