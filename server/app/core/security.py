import jwt
import uuid
import time
from typing import Any
from datetime import timedelta
from argon2 import PasswordHasher
from argon2.exceptions import InvalidHashError, VerificationError

from app.core.config import settings
from app.core.exceptions import InvalidOrExpiredToken
from app.schemas.models import Session

ph = PasswordHasher()
'''
Security part of the core with JWT handling and password hashing. 
'''

def _load_key(key: str) -> str:
    return key.strip('"').strip("'").replace("\\n", "\n")

def token_encode(
    sub: str,
    sid: str,
    expire_delta: timedelta,
    now: int,
    token_type: str,
    info: dict[str, Any] | None = None,
) -> str:
    payload = {
        "sub": sub,
        "sid": sid,
        "exp": now + int(expire_delta.total_seconds()),
        "iat": now,
        "typ": token_type,
    }
    if info is not None:
        payload["info"] = info

    key = _load_key(settings.private_key)
    return jwt.encode(payload, key, algorithm=settings.algorithm)

def create_access_token(uid: str, sid: str, now: int) -> str:
    expire_delta = timedelta(minutes=settings.token_eol_minutes)
    return token_encode(sub=uid, sid=sid, expire_delta=expire_delta, now=now, token_type="access")

def create_refresh_token(uid: str, sid: str, now: int) -> str:
    expire_delta = timedelta(days=settings.token_eol_days)
    return token_encode(sub=uid, sid=sid, expire_delta=expire_delta, now=now, token_type="refresh")


async def create_session(uid: str) -> dict[str, str | int]:
    now = int(time.time())
    sid = str(uuid.uuid4())
    uid = str(uid)

    access_token = create_access_token(uid=uid, sid=sid, now=now)
    refresh_token = create_refresh_token(uid=uid, sid=sid, now=now)

    expires_at = now + int(timedelta(days=settings.token_eol_days).total_seconds())
    await Session(
        id=sid,
        user_id=uid,
        created_at=now,
        expires_at=expires_at,
    ).insert()

    return {
        "sid": sid,
        "access_token": access_token,
        "refresh_token": refresh_token,
        "token_type": "bearer",
        "expires_in": settings.token_eol_minutes * 60,
    }

def create_device_token(serial_number: str, days: int = 120) -> str:
    now = int(time.time())
    expire = timedelta(days=days)
    return token_encode(sub=serial_number, sid="device", token_type="device", now=now, expire_delta=expire)

def token_decode(token: str) -> dict:
    key = _load_key(settings.public_key)
    try:
        payload = jwt.decode(token, key, algorithms=[settings.algorithm])
    except jwt.InvalidTokenError as exc:
        raise InvalidOrExpiredToken from exc
    if not isinstance(payload, dict):
        raise InvalidOrExpiredToken
    return payload


async def validate_session_token(token: str, expected_type: str) -> tuple[dict, Session]:
    payload = token_decode(token)
    if payload.get("typ") != expected_type:
        raise InvalidOrExpiredToken

    subject = payload.get("sub")
    session_id = payload.get("sid")
    if not isinstance(subject, str) or not isinstance(session_id, str):
        raise InvalidOrExpiredToken

    session = await Session.find_one({"_id": session_id})
    if (
        session is None
        or session.user_id != subject
        or session.is_revoked
        or session.expires_at <= int(time.time())
    ):
        raise InvalidOrExpiredToken
    return payload, session

def hash_password(password: str) -> str:
    return ph.hash(password)

def verify_password(password: str, hashed_password: str) -> bool:
    try:
        ph.verify(hash=hashed_password, password=password)
        return True
    except (VerificationError, InvalidHashError):
        return False
