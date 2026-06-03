

import time

from langchain_core.tools import tool

from app.observability.context import get_logger
from app.rag.bm25_retriever import detect_airline_filter
from app.rag.prebuilt import get_retriever


@tool
def search_rules(query: str, airline: str | None = None) -> str:
    start = time.perf_counter()
    retriever = get_retriever()

    if airline is None:
        airline = detect_airline_filter(query)
    results = retriever.retrieve(query, top_k=5, airline_filter=airline)
    elapsed_ms = int((time.perf_counter() - start) * 1000)

    logger = get_logger()
    if logger:
        logger.tool_call(
            "search_rules",
            {"query": query, "airline": airline},
            elapsed_ms,
            f"{len(results)} результатов",
        )
        logger.add_rag_sources(results)

    if not results:
        return "В базе знаний ничего не найдено по этому запросу."
    return "\n---\n".join(
        f"[Источник: {r.chunk.source_file}]\n{r.chunk.text}" for r in results
    )


@tool
def search_airport_info(query: str, airport_code: str | None = None) -> str:

    start = time.perf_counter()
    retriever = get_retriever()

    results = retriever.retrieve(query, top_k=5, airline_filter="airports")


    if airport_code:
        prefix = f"airports/{airport_code.lower()}"
        results = [r for r in results if r.chunk.source_file.startswith(prefix)]
    elapsed_ms = int((time.perf_counter() - start) * 1000)

    logger = get_logger()
    if logger:
        logger.tool_call(
            "search_airport_info",
            {"query": query, "airport_code": airport_code},
            elapsed_ms,
            f"{len(results)} результатов",
        )
        logger.add_rag_sources(results)

    if not results:
        return "В базе знаний нет информации по этому аэропорту."
    return "\n---\n".join(
        f"[Источник: {r.chunk.source_file}]\n{r.chunk.text}" for r in results
    )


@tool
def compare_airlines(query: str, airlines: list[str]) -> str:

    start = time.perf_counter()
    retriever = get_retriever()

    blocks: list[str] = []
    all_results = []
    for airline in airlines:
        code = airline.lower()
        results = retriever.retrieve(query, top_k=3, airline_filter=code)
        all_results.extend(results)
        if results:
            body = "\n---\n".join(
                f"[Источник: {r.chunk.source_file}]\n{r.chunk.text}"
                for r in results
            )
        else:
            body = "Информация по этой теме не найдена."
        blocks.append(f"=== Авиакомпания: {code} ===\n{body}")
    elapsed_ms = int((time.perf_counter() - start) * 1000)

    logger = get_logger()
    if logger:
        logger.tool_call(
            "compare_airlines",
            {"query": query, "airlines": airlines},
            elapsed_ms,
            f"{len(all_results)} результатов",
        )
        logger.add_rag_sources(all_results)

    return "\n\n".join(blocks)


@tool
def check_passenger_rights(query: str) -> str:

    start = time.perf_counter()
    retriever = get_retriever()

    results = retriever.retrieve(query, top_k=5, airline_filter="rights")
    elapsed_ms = int((time.perf_counter() - start) * 1000)

    logger = get_logger()
    if logger:
        logger.tool_call(
            "check_passenger_rights",
            {"query": query},
            elapsed_ms,
            f"{len(results)} результатов",
        )
        logger.add_rag_sources(results)

    if not results:
        return "В нормативной базе по этому вопросу ничего не найдено."
    return "\n---\n".join(
        f"[Источник: {r.chunk.source_file}]\n{r.chunk.text}" for r in results
    )
