from fastapi import APIRouter

from app.config import get_settings

router = APIRouter()


@router.get("/health")
def health() -> dict:
    settings = get_settings()
    return {
        "status": "ok",
        "components": {
            "qwen_local_available": settings.qwen_model_path.exists(),
        },
    }
