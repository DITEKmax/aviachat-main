import requests

from app.speech.auth import get_salute_token
from app.speech.converter import webm_opus_to_pcm16

SALUTE_ASR_URL = "https://smartspeech.sber.ru/rest/v1/speech:recognize"


def recognize(audio_bytes: bytes, content_type: str = "audio/webm") -> str:
    if "webm" in content_type or "opus" in content_type:
        pcm = webm_opus_to_pcm16(audio_bytes)
    else:
        pcm = audio_bytes

    headers = {
        "Authorization": f"Bearer {get_salute_token()}",
        "Content-Type": "audio/x-pcm;bit=16;rate=16000",
    }
    resp = requests.post(
        SALUTE_ASR_URL, headers=headers, data=pcm, verify=False, timeout=30
    )
    resp.raise_for_status()
    result = resp.json()
    chunks = result.get("result", [])
    return " ".join(chunks)
