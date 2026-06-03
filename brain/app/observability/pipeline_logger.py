"""Сбор телеметрии одного запроса /ask.

PipelineLogger создаётся на каждый запрос (не синглтон), копит человекочитаемые
шаги, вызовы инструментов и RAG-источники, а затем отдаёт готовый dict для
поля ``meta`` ответа.
"""

import logging
import time

log = logging.getLogger(__name__)


class PipelineLogger:
    def __init__(self, session_id: str, user_message: str) -> None:
        self._session_id = session_id
        self._user_message = user_message
        self._start = time.perf_counter()
        self._steps: list[str] = []
        self._tools: list[dict] = []
        self._sources: list[dict] = []
        self._agent: str = "none"


        self._intent: str = "unknown"


        self._ml_prediction: dict | None = None

    def step(self, text: str) -> None:
        """Человекочитаемый шаг пайплайна (для meta.pipeline_steps и логов)."""
        self._steps.append(text)
        log.info("[%s] %s", self._session_id, text)

    def tool_call(
        self, name: str, args: dict, elapsed_ms: int, result_summary: str
    ) -> None:
        """Фиксирует вызов инструмента агентом.

        Кладёт запись в meta.tools_called и добавляет человекочитаемый шаг в
        meta.pipeline_steps (через step → он же логирует).
        """
        self._tools.append({"name": name, "args": args, "elapsed_ms": elapsed_ms})
        self.step(f"Инструмент {name} вернул {result_summary}")

    def add_rag_sources(self, results: list) -> None:
        """Добавляет RAG-источники из списка RetrievalResult.

        Дедуплицирует по файлу: если из одного файла пришло несколько чанков,
        остаётся запись с максимальным score (в т.ч. между разными вызовами).
        """
        best: dict[str, dict] = {rec["file"]: rec for rec in self._sources}
        for result in results:
            file = result.chunk.source_file
            score = round(result.score, 3)
            existing = best.get(file)
            if existing is None or score > existing["score"]:
                best[file] = {
                    "file": file,
                    "airline": result.chunk.airline,
                    "score": score,
                }
        self._sources = list(best.values())

    def set_agent(self, name: str) -> None:
        self._agent = name

    def set_intent(self, name: str) -> None:
        self._intent = name

    def set_ml_prediction(self, pred: dict) -> None:
        """Сохраняет результат predict_delay для meta.ml_prediction."""
        self._ml_prediction = pred

    def to_meta(self, provider_used: str) -> dict:
        """Финальный dict для поля ``meta`` ответа /ask."""
        return {
            "intent": self._intent,
            "agent_used": self._agent,
            "provider_used": provider_used,
            "tools_called": self._tools,
            "rag_sources": self._sources,
            "ml_prediction": self._ml_prediction,
            "pipeline_steps": self._steps,
            "elapsed_ms": int((time.perf_counter() - self._start) * 1000),
        }
