import logging

from fastapi import FastAPI

from app.agents.analytics_agent import get_analytics_agent
from app.agents.knowledge_agent import get_knowledge_agent
from app.api import ask, meta, transcribe
from app.config import get_settings
from app.ml.predictor import load_ml_assets
from app.providers.gigachat_provider import get_gigachat
from app.rag.prebuilt import get_retriever


def create_app() -> FastAPI:
    settings = get_settings()
    logging.basicConfig(
        level=settings.log_level,
        format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
    )

    app = FastAPI(title="AviaChat Brain", version="0.1.0")
    app.include_router(ask.router, tags=["ask"])
    app.include_router(meta.router, tags=["meta"])
    app.include_router(transcribe.router, tags=["speech"])

    @app.on_event("startup")
    def on_startup() -> None:
        log = logging.getLogger("startup")
        log.info("Инициализация GigaChat-провайдера...")
        get_gigachat()



        log.info("Построение RAG-индекса...")
        retriever = get_retriever()
        log.info("Индекс загружен: %d чанков", len(retriever._chunks))

        log.info("Инициализация KnowledgeAgent...")
        get_knowledge_agent()
        log.info("Инициализация AnalyticsAgent...")
        get_analytics_agent()



        log.info("Загрузка ML-модели...")
        try:
            load_ml_assets()
            log.info("ML-модель загружена.")
        except Exception as e:
            log.warning(
                "ML-артефакты не найдены, predict_delay в fallback-режиме: %s", e
            )
        log.info("Готово.")

    return app


app = create_app()
