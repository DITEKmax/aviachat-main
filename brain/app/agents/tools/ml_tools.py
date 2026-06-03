
import time

from langchain_core.tools import tool

from app.ml.predictor import predict_delay_proba, route_stats_lookup
from app.observability.context import get_logger


@tool
def predict_delay(
    airline: str,
    origin: str,
    destination: str,
    day_of_week: int,
    month: int,
    hour: int,
) -> dict:

    start = time.perf_counter()
    result = predict_delay_proba(
        airline, origin, destination, day_of_week, month, hour
    )
    elapsed_ms = int((time.perf_counter() - start) * 1000)

    logger = get_logger()
    if logger:
        if result.get("probability") is not None:
            summary = (
                f"вероятность {result['probability']} "
                f"({result['interpretation']})"
            )
        else:
            summary = f"fallback ({result['interpretation']})"
        logger.tool_call(
            "predict_delay",
            {
                "airline": airline,
                "origin": origin,
                "destination": destination,
                "day_of_week": day_of_week,
                "month": month,
                "hour": hour,
            },
            elapsed_ms,
            summary,
        )
        logger.set_ml_prediction(result)

    return result


@tool
def get_route_stats(origin: str, destination: str) -> dict:
    start = time.perf_counter()
    result = route_stats_lookup(origin, destination)
    elapsed_ms = int((time.perf_counter() - start) * 1000)

    logger = get_logger()
    if logger:
        if result.get("found"):
            summary = (
                f"средняя задержка {result['avg_delay_min']} мин, "
                f"{result['total_flights']} рейсов"
            )
        else:
            summary = "статистики по маршруту нет"
        logger.tool_call(
            "get_route_stats",
            {"origin": origin, "destination": destination},
            elapsed_ms,
            summary,
        )

    return result
