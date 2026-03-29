from fastapi import APIRouter, Depends, Query
from app.api.deps import get_current_user
from app.db.neo4j import neo4j_client
from app.db.models import User
from app.schemas import KGQueryResponse

router = APIRouter(prefix="/kg", tags=["kg"])


@router.get("/query", response_model=KGQueryResponse)
async def query_kg(
    keyword: str = Query(min_length=1, max_length=64),
    user: User = Depends(get_current_user)
) -> KGQueryResponse:
    cypher = """
    MATCH (n)
    WHERE n.name CONTAINS $keyword
    RETURN n.name AS name, labels(n) AS labels, n
    LIMIT 20
    """
    results = await neo4j_client.run_query(cypher, {"keyword": keyword})
    return KGQueryResponse(results=results)
