import jwt
import uuid
import time
from typing import Any
from pydantic import BaseModel
from datetime import timedelta
from argon2 import PasswordHasher
from argon2.exceptions import VerifyMismatchError
from json import dumps 

from app.core.config import settings
from app.core.exceptions import InvalidOrExpiredToken, MalformedTokenPayload
from app.schemas.models import Session

ph = PasswordHasher()
'''
Security part of the core with JWT handling and password hashing. 
'''

def _load_key(key: str) -> str:
    return key.strip('"').strip("'").replace("\\n", "\n")

def token_encode(sub: str, sid: str, expire_delta: timedelta, now: int, token_type: str, info: dict[str, Any] | None = None) -> str:
    exp = int(expire_delta.total_seconds())
    try:
        payload = {"sub": sub, "sid": sid, "exp": now + exp, "crt": now, "typ": token_type}
    except:
        raise MalformedTokenPayload("Bad payload")
    if info is not None:
        payload["info"] = info

    key = _load_key(settings.private_key)
    encoded_token = jwt.encode(payload, key, algorithm=settings.algorithm)

    return encoded_token

def create_access_token(uid: str, sid: id, now: int):
    expire_delta = timedelta(minutes=settings.token_eol_minutes)
    return token_encode(sub=uid, sid=sid, expire_delta=expire_delta, now=now, token_type="access")

def create_refresh_token(uid: str, sid: sid, now: int):
    expire_delta = timedelta(days=settings.token_eol_days)
    return token_encode(sub=uid, sid=sid, expire_delta=expire_delta, now=now, token_type="refresh")


async def create_session(uid: str, expire_delta: timedelta) -> dict:
    now = int(time.time())
    sid = str(uuid.uuid4())
    uid = str(uid)

    access_token = create_access_token(uid=uid, sid=sid, now=now)
    refresh_token = create_refresh_token(uid=uid, sid=sid, now=now)

    await Session(id = sid, user_id = uid, created_at = now, expires_at = now + int(timedelta(days=settings.token_eol_days).total_seconds())).insert()

    return {"sid": sid, "access_token": access_token, "refresh_token": refresh_token}

def create_device_token(serial_number: str, days: int = 120) -> str:
    now = int(time.time())
    expire = timedelta(days=days)
    return token_encode(sub=serial_number, sid="device", token_type="device", now=now, expire_delta=expire)

def token_decode(token: str) -> dict:
    key = _load_key(settings.public_key)
    return jwt.decode(token, key, algorithms=[settings.algorithm])

def hash_password(password: str) -> str:
    return ph.hash(password)

def verify_password(password: str, hashed_password: str) -> bool:
    try:
        ph.verify(hash=hashed_password, password=password)
        return True
    except:
        return False
