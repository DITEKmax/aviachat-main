"""Реестр LLM-провайдеров (ARCHITECTURE.md §4.2, §4.10).

``get_provider`` по lowercase-имени из контракта /ask (``gigachat``/``local``)
возвращает закэшированный LLM-синглтон. Кэширование — внутри
``get_gigachat``/``get_qwen`` (модульные синглтоны), здесь только маршрутизация.

Локальная Qwen (``local``) грузится лениво и может быть недоступна (нет файла
модели / не загрузилась) — тогда отдаём понятный RuntimeError, не роняя сервис:
GigaChat при этом продолжает работать (graceful fallback из канона §4.10).
"""


def get_provider(name: str):
    """Возвращает LLM-провайдер по lowercase-имени из контракта /ask."""
    name = (name or "gigachat").lower()
    if name == "gigachat":
        from app.providers.gigachat_provider import get_gigachat

        return get_gigachat()
    if name == "local":
        from app.providers.qwen_provider import get_qwen

        try:
            return get_qwen()
        except Exception as ex:


            raise RuntimeError(
                "Локальная LLM (Qwen) недоступна: модель не загружена. "
                "Используйте provider=gigachat."
            ) from ex
    raise ValueError(f"Провайдер '{name}' не поддержан. Доступны: gigachat, local.")
