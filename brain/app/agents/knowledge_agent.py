
from langchain.agents import AgentExecutor

from app.agents.base import build_agent
from app.agents.tools.rag_tools import (
    compare_airlines,
    search_airport_info,
    search_rules,
)
from app.core.prompts import KNOWLEDGE_AGENT_PROMPT

_knowledge_agents: dict[str, AgentExecutor] = {}


def build_knowledge_agent(llm) -> AgentExecutor:
    tools = [search_rules, search_airport_info, compare_airlines]
    return build_agent(llm, tools, KNOWLEDGE_AGENT_PROMPT)


def get_knowledge_agent(llm=None, provider: str = "gigachat") -> AgentExecutor:

    agent = _knowledge_agents.get(provider)
    if agent is None:
        if llm is None:
            from app.providers.gigachat_provider import get_gigachat

            llm = get_gigachat()
        agent = build_knowledge_agent(llm)
        _knowledge_agents[provider] = agent
    return agent
