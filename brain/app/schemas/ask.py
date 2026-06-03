from typing import Literal

from pydantic import BaseModel, Field


class Message(BaseModel):
    role: Literal["user", "assistant"]
    content: str


class FileRef(BaseModel):
    id: str
    filename: str
    extracted_text: str | None = None


class AskRequest(BaseModel):
    session_id: str
    user_message: str = Field(..., min_length=1, max_length=2000)
    history: list[Message] = []
    provider: Literal["gigachat", "local"] = "gigachat"
    user_files: list[FileRef] = []


class ToolCallInfo(BaseModel):
    name: str
    args: dict
    elapsed_ms: int
    result_preview: str = ""


class RagSource(BaseModel):
    airline: str
    title: str
    snippet: str
    score: float


class MlPrediction(BaseModel):
    probability: float | None
    interpretation: str
    fallback: bool = False


    reason: str | None = None


class MetaInfo(BaseModel):
    intent: str
    agent_used: str
    provider_used: str
    tools_called: list[ToolCallInfo] = []
    rag_sources: list[RagSource] = []
    ml_prediction: MlPrediction | None = None
    pipeline_steps: list[str] = []
    elapsed_ms: int


class AskResponse(BaseModel):
    answer: str
    meta: dict
