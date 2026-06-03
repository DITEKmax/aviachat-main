
import logging

from app.agents.analytics_agent import get_analytics_agent
from app.agents.knowledge_agent import get_knowledge_agent
from app.chains.answer import answer_direct, answer_small_talk, polish_answer
from app.chains.classify import classify_intent
from app.observability.pipeline_logger import PipelineLogger
from app.providers import get_provider

log = logging.getLogger(__name__)


def route_and_answer(
    user_message: str,
    chat_history: list,
    provider: str,
    logger: PipelineLogger,
) -> str:

    llm = get_provider(provider)

    intent = classify_intent(llm, user_message)
    logger.set_intent(intent)

    logger.step(f"Классификация интента → {intent}")

    if intent == "small_talk":
        logger.set_agent("none")
        logger.step("Small-talk: прямой вызов LLM")
        answer = answer_small_talk(llm, user_message, chat_history)
        logger.step("Ответ сгенерирован")
        return answer

    if intent == "rules_query":
        logger.set_agent("knowledge")
        logger.step("Вызов KnowledgeAgent")
        agent = get_knowledge_agent(llm, provider)
    else:
        logger.set_agent("analytics")
        logger.step("Вызов AnalyticsAgent")
        agent = get_analytics_agent(llm, provider)

    try:
        result = agent.invoke({"input": user_message, "chat_history": chat_history})
    except Exception as ex:

        if provider != "local":
            raise
        log.warning("Qwen не справился с агентом, fallback на прямой ответ: %s", ex)
        logger.step("Qwen не справился с агентом — fallback на прямой ответ")
        answer = answer_direct(llm, user_message, chat_history)
        logger.step("Ответ сгенерирован (прямой, без агента)")
        return answer

    raw = result.get("output", "")
    if not isinstance(raw, str):
        raw = str(raw)

    logger.step("Шлифовка ответа")
    answer = polish_answer(llm, raw, user_message)
    logger.step("Ответ сгенерирован")
    return answer
