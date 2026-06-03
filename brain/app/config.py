from pathlib import Path

import urllib3
from pydantic import field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8")

    gigachat_key: str
    gigachat_model_name: str = "GigaChat-2"
    gigachat_verify_ssl: bool = False

    salute_speech_key: str = ""

    searxng_url: str = "http://localhost:8888"

    llm_provider_default: str = "gigachat"

    kb_path: Path = Path("data/knowledge_base")

    ml_model_path: Path = Path("data/ml/flight_delay_model.joblib")
    ml_encoders_path: Path = Path("data/ml/label_encoders.joblib")
    ml_scaler_path: Path = Path("data/ml/scaler.joblib")
    ml_route_stats_path: Path = Path("data/ml/route_stats.csv")

    qwen_model_path: Path = Path("data/models/qwen2.5-3b-instruct-q4_k_m.gguf")
    qwen_n_ctx: int = 8192
    qwen_n_gpu_layers: int = 0
    qwen_temperature: float = 0.1

    host: str = "127.0.0.1"
    port: int = 8001
    log_level: str = "INFO"

    @field_validator("gigachat_key")
    @classmethod
    def _gigachat_key_not_empty(cls, value: str) -> str:
        if value is None or not value.strip():
            raise ValueError(
                "GIGACHAT_KEY не задан. Положите ключ в корневой .env "
                "(для docker compose) или в brain/.env (для нативного запуска). "
                "Ключ берётся в личном кабинете GigaChat."
            )
        return value


def get_settings() -> Settings:
    return Settings()
