import time

from app.config import get_settings

PROMPT = "Привет! Ответь одним предложением: что такое самолёт?"


def main() -> None:
    settings = get_settings()
    model_path = settings.qwen_model_path

    if not model_path.exists():
        print(
            f"Файл модели не найден: {model_path}\n"
            "Сначала скачайте модель: python -m scripts.download_qwen"
        )
        return

    from llama_cpp import Llama

    print(f"Гружу модель {model_path} (CPU, n_gpu_layers={settings.qwen_n_gpu_layers})…")
    load_start = time.perf_counter()
    llm = Llama(
        model_path=str(model_path),
        n_ctx=settings.qwen_n_ctx,
        n_gpu_layers=settings.qwen_n_gpu_layers,
        verbose=False,
    )
    print(f"Модель загружена за {time.perf_counter() - load_start:.1f} с.")

    print(f"\nЗапрос: {PROMPT}")
    gen_start = time.perf_counter()
    result = llm.create_chat_completion(
        messages=[{"role": "user", "content": PROMPT}],
        temperature=settings.qwen_temperature,
        max_tokens=256,
    )
    elapsed = time.perf_counter() - gen_start

    answer = result["choices"][0]["message"]["content"].strip()
    print(f"\nОтвет Qwen ({elapsed:.1f} с):\n{answer}")


if __name__ == "__main__":
    main()
