from langchain.agents import AgentExecutor

from app.agents.base import build_agent
from app.agents.tools.ml_tools import get_route_stats, predict_delay
from app.agents.tools.rag_tools import check_passenger_rights
from app.agents.tools.web_tools import web_search_news
from app.core.prompts import ANALYTICS_AGENT_PROMPT

_analytics_agents: dict[str, AgentExecutor] = {}


def build_analytics_agent(llm) -> AgentExecutor:
    tools = [check_passenger_rights, web_search_news, predict_delay, get_route_stats]
    return build_agent(llm, tools, ANALYTICS_AGENT_PROMPT)


def get_analytics_agent(llm=None, provider: str = "gigachat") -> AgentExecutor:
    agent = _analytics_agents.get(provider)
    if agent is None:
        if llm is None:
            from app.providers.gigachat_provider import get_gigachat

            llm = get_gigachat()
        agent = build_analytics_agent(llm)
        _analytics_agents[provider] = agent
    return agent
