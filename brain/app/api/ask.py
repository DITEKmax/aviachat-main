import logging

from fastapi import APIRouter, HTTPException

from app.agents.router import route_and_answer
from app.config import get_settings
from app.core.memory import to_langchain_messages
from app.observability.context import set_logger
from app.observability.pipeline_logger import PipelineLogger
from app.schemas.ask import AskRequest, AskResponse

router = APIRouter()
log = logging.getLogger(__name__)


@router.post("/ask", response_model=AskResponse)
def ask_endpoint(request: AskRequest) -> AskResponse:
    settings = get_settings()
    provider = (request.provider or settings.llm_provider_default).lower()

    if provider not in ("gigachat", "local"):
        raise HTTPException(
            status_code=400,
            detail=f"Провайдер '{provider}' не поддержан. Доступны: gigachat, local.",
        )

    logger = PipelineLogger(request.session_id, request.user_message)
    set_logger(logger)
    try:
        chat_history = to_langchain_messages(request.history)
        answer = route_and_answer(
            request.user_message, chat_history, provider, logger
        )
        return AskResponse(answer=answer, meta=logger.to_meta(provider_used=provider))
    except RuntimeError as ex:


        raise HTTPException(status_code=503, detail=str(ex)) from ex
    finally:
        set_logger(None)
