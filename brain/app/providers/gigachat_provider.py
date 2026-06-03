from langchain_gigachat.chat_models import GigaChat

from app.config import get_settings

_llm: GigaChat | None = None


def build_gigachat_provider() -> GigaChat:
    settings = get_settings()
    return GigaChat(
        credentials=settings.gigachat_key,
        model=settings.gigachat_model_name,
        verify_ssl_certs=settings.gigachat_verify_ssl,
        temperature=0.2,
    )


def get_gigachat() -> GigaChat:
    global _llm
    if _llm is None:
        _llm = build_gigachat_provider()
    return _llm
