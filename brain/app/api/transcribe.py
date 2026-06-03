import logging

from fastapi import APIRouter, File, HTTPException, UploadFile
from fastapi.responses import Response

from app.schemas.speech import SynthesizeRequest, TranscribeResponse
from app.speech.recognizer import recognize
from app.speech.synthesizer import synthesize

log = logging.getLogger(__name__)

router = APIRouter()


@router.post("/transcribe", response_model=TranscribeResponse)
def transcribe(file: UploadFile = File(...)) -> TranscribeResponse:
    audio_bytes = file.file.read()
    log.info(
        "transcribe: %d bytes, content_type=%s",
        len(audio_bytes),
        file.content_type,
    )
    try:
        text = recognize(audio_bytes, file.content_type or "audio/webm")
    except Exception as ex:
        log.exception("ASR failed")
        raise HTTPException(status_code=500, detail=f"ASR failed: {ex}")
    return TranscribeResponse(text=text)


@router.post("/synthesize")
def synthesize_endpoint(req: SynthesizeRequest) -> Response:
    log.info("synthesize: %d chars", len(req.text))
    try:
        audio = synthesize(req.text)
    except Exception as ex:
        log.exception("TTS failed")
        raise HTTPException(status_code=500, detail=f"TTS failed: {ex}")
    return Response(content=audio, media_type="audio/wav")
