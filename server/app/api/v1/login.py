import time

from fastapi import APIRouter, Depends, HTTPException, status
from pydantic import BaseModel, Field, field_validator

from app.core.database import create_scratch_user, find_user
from app.core.auth import require_access_token
from app.core.config import settings
from app.core.exceptions import UserAlreadyExists, UserCreationError, InvalidOrExpiredToken
from app.core.security import (
    create_access_token,
    create_session,
    validate_session_token,
    verify_password,
)
from app.schemas.models import Session


class RegistrationCredentials(BaseModel):
    username: str = Field(min_length=1, max_length=64)
    password: str = Field(min_length=8, max_length=128)

    @field_validator("username")
    @classmethod
    def normalize_username(cls, value: str) -> str:
        return value.strip()


class LoginCredentials(BaseModel):
    username: str = Field(min_length=1, max_length=64)
    password: str = Field(min_length=1, max_length=128)

    @field_validator("username")
    @classmethod
    def normalize_username(cls, value: str) -> str:
        return value.strip()


class RefreshRequest(BaseModel):
    refresh_token: str = Field(min_length=1)


router = APIRouter(prefix="/api/v1", tags=["Authentication"])


@router.post("/registration", status_code=status.HTTP_201_CREATED)
async def registration(credentials: RegistrationCredentials):
    try:
        user = await create_scratch_user(
            username=credentials.username,
            password=credentials.password,
        )
    except UserAlreadyExists as exc:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Username already exists") from exc
    except UserCreationError as exc:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR) from exc
    session = await create_session(str(user.id))
    return {"user_id": str(user.id), **session}


@router.post("/login", status_code=status.HTTP_200_OK)
async def login(credentials: LoginCredentials):
    user = await find_user(credentials.username)
    if user is None or not verify_password(credentials.password, user.password):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid username or password",
            headers={"WWW-Authenticate": "Bearer"},
        )
    session = await create_session(str(user.id))
    return {"user_id": str(user.id), **session}


@router.post(
    "/refreshkey",
    status_code=status.HTTP_200_OK,
    description="Exchange a refresh_token for a new access_token. Do not use it to authorize API requests.",
)
async def refresh_key(request: RefreshRequest):
    try:
        payload, session = await validate_session_token(request.refresh_token, "refresh")
    except InvalidOrExpiredToken as exc:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired refresh token",
            headers={"WWW-Authenticate": "Bearer"},
        ) from exc
    access_token = create_access_token(
        uid=payload["sub"],
        sid=session.id,
        now=int(time.time()),
    )
    return {
        "access_token": access_token,
        "token_type": "bearer",
        "expires_in": settings.token_eol_minutes * 60,
    }


@router.post("/accesskey", status_code=status.HTTP_200_OK)
async def access_key(session: Session = Depends(require_access_token)):
    return {"user_id": session.user_id, "sid": session.id}


@router.post("/logout", status_code=status.HTTP_204_NO_CONTENT)
async def logout(session: Session = Depends(require_access_token)):
    session.is_revoked = True
    await session.save()