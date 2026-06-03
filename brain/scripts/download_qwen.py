
from pathlib import Path

from huggingface_hub import hf_hub_download

from app.config import get_settings

REPO_ID = "Qwen/Qwen2.5-3B-Instruct-GGUF"
FILENAME = "qwen2.5-3b-instruct-q4_k_m.gguf"


def main() -> None:
    settings = get_settings()
    target: Path = settings.qwen_model_path
    local_dir: Path = target.parent


    if target.exists() and target.stat().st_size > 0:
        size_mb = target.stat().st_size / (1024 * 1024)
        print(f"Модель уже на месте: {target} ({size_mb:.0f} МБ). Пропускаю.")
        return

    local_dir.mkdir(parents=True, exist_ok=True)

    print(f"Качаю {FILENAME} из {REPO_ID} → {local_dir}/ (~2 ГБ, это надолго)…")
    downloaded = Path(
        hf_hub_download(
            repo_id=REPO_ID,
            filename=FILENAME,
            local_dir=str(local_dir),
        )
    )

    if downloaded.resolve() != target.resolve():
        print(f"Переименовываю {downloaded.name} → {target.name}")
        downloaded.replace(target)

    size_mb = target.stat().st_size / (1024 * 1024)
    print(f"Готово: {target} ({size_mb:.0f} МБ).")


if __name__ == "__main__":
    main()
