
import logging
import time

import requests
from langchain_core.tools import tool

from app.config import get_settings
from app.observability.context import get_logger

log = logging.getLogger(__name__)


@tool
def web_search_news(query: str) -> str:

    start = time.perf_counter()
    settings = get_settings()
    try:
        resp = requests.get(
            f"{settings.searxng_url}/search",
            params={"q": query, "format": "json", "language": "ru"},
            timeout=10,
        )
        resp.raise_for_status()
        data = resp.json()
        results = data.get("results", [])[:5]
        elapsed_ms = int((time.perf_counter() - start) * 1000)
        if not results:
            logger = get_logger()
            if logger:
                logger.tool_call(
                    "web_search_news",
                    {"query": query},
                    elapsed_ms,
                    "0 результатов",
                )
            return "По запросу ничего не найдено в интернете."

        formatted = "\n---\n".join(
            f"[{r['title']}]\n{r.get('content', '')}\nURL: {r['url']}"
            for r in results
        )
        logger = get_logger()
        if logger:
            logger.tool_call(
                "web_search_news",
                {"query": query},
                elapsed_ms,
                f"{len(results)} результатов",
            )
        return formatted
    except Exception as e:


        log.warning("Веб-поиск недоступен: %r", e)
        logger = get_logger()
        if logger:
            logger.tool_call("web_search_news", {"query": query}, 0, "ошибка")
        return "Веб-поиск временно недоступен, ответ построен без свежих данных."
