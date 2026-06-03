from langchain_community.chat_models import ChatLlamaCpp

from app.config import get_settings

_llm: ChatLlamaCpp | None = None


def build_qwen_provider() -> ChatLlamaCpp:
    settings = get_settings()


    return ChatLlamaCpp(
        model_path=str(settings.qwen_model_path),
        n_ctx=settings.qwen_n_ctx,
        n_gpu_layers=settings.qwen_n_gpu_layers,
        temperature=settings.qwen_temperature,
        verbose=False,
    )


def get_qwen() -> ChatLlamaCpp:
    global _llm
    if _llm is None:
        _llm = build_qwen_provider()
    return _llm
