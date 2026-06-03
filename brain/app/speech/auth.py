import time
import uuid

import requests

from app.config import get_settings

SALUTE_AUTH_URL = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth"

_token: str | None = None
_token_expires_at: float = 0.0


def get_salute_token() -> str:
    global _token, _token_expires_at
    if _token and time.time() < _token_expires_at - 60:
        return _token

    settings = get_settings()
    if not settings.salute_speech_key:
        raise RuntimeError("SALUTE_SPEECH_KEY не задан")

    headers = {
        "Content-Type": "application/x-www-form-urlencoded",
        "RqUID": str(uuid.uuid4()),
        "Authorization": f"Basic {settings.salute_speech_key}",
    }
    data = {"scope": "SALUTE_SPEECH_PERS"}

    resp = requests.post(
        SALUTE_AUTH_URL, headers=headers, data=data, verify=False, timeout=10
    )
    resp.raise_for_status()
    payload = resp.json()

    _token = payload["access_token"]


    expires_at = payload.get("expires_at")
    expires_in = payload.get("expires_in")
    if expires_at:
        _token_expires_at = expires_at / 1000.0
    elif expires_in:
        _token_expires_at = time.time() + float(expires_in)
    else:
        _token_expires_at = time.time() + 1800

    return _token
