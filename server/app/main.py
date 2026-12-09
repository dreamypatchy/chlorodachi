from fastapi import Depends, FastAPI
from contextlib import asynccontextmanager

from app.core.auth import require_access_token
from app.core.config import settings
from app.core.database import init_db, close_db
from app.api.v1.login import router as login_router
from app.api.v1.imageio import router as image_router
from app.api.v1.test_router import router as test_router
from app.api.v1.greenhouse import router as greenhouse_router
from app.api.v1.event import router as event_router

@asynccontextmanager
async def lifespan(app: FastAPI):
    print(f"Starting: {settings.title}")
    await init_db()
    print("Starting: DB")

    yield
    await close_db()
    print("Shutting down: DB")
    print(f"Shutting down {settings.title}")

app = FastAPI(title=settings.title, debug=settings.title, lifespan=lifespan)

@app.get("/", dependencies=[Depends(require_access_token)])
async def home():
    return {"the root": "the rootest root"}

app.include_router(login_router)
app.include_router(image_router)
app.include_router(greenhouse_router)
app.include_router(event_router)

if settings.debug == True:
    app.include_router(test_router)