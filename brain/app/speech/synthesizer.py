import requests

from app.speech.auth import get_salute_token

SALUTE_TTS_URL = "https://smartspeech.sber.ru/rest/v1/text:synthesize"


def synthesize(text: str, voice: str = "May_24000") -> bytes:
    headers = {
        "Authorization": f"Bearer {get_salute_token()}",
        "Content-Type": "application/text",
    }
    params = {"format": "wav16", "voice": voice}
    resp = requests.post(
        SALUTE_TTS_URL,
        headers=headers,
        params=params,
        data=text.encode("utf-8"),
        verify=False,
        timeout=30,
    )
    resp.raise_for_status()
    return resp.content
