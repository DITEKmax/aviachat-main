from contextvars import ContextVar

from app.observability.pipeline_logger import PipelineLogger

_logger_var: ContextVar[PipelineLogger | None] = ContextVar(
    "pipeline_logger", default=None
)


def set_logger(logger: PipelineLogger | None) -> None:
    _logger_var.set(logger)


def get_logger() -> PipelineLogger | None:
    return _logger_var.get()
