from fastapi import APIRouter, Depends, status
from app.core.auth import require_access_token
from app.core.database import find_events

router = APIRouter(
    prefix="/api/v1/event",
    tags=["Events"],
    dependencies=[Depends(require_access_token)],
)

@router.get("/get", status_code=status.HTTP_200_OK)
async def get_events():
    return await find_events()