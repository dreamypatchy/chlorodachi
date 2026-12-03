from fastapi import FastAPI, status, APIRouter
from app.core.database import find_events

router = APIRouter(prefix="/api/v1/event", tags=["Events"])

@router.get("/get", status_code=status.HTTP_200_OK)
async def get_events():
    return await find_events()