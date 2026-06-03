from pydantic import BaseModel, Field


class TranscribeResponse(BaseModel):
    text: str
    language: str = "ru"
    duration_ms: int | None = None


class SynthesizeRequest(BaseModel):
    text: str = Field(..., min_length=1)
