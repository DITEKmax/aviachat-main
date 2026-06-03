FROM python:3.12-slim

WORKDIR /app
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
        ffmpeg build-essential cmake g++ libgomp1 && \
    rm -rf /var/lib/apt/lists/*

COPY requirements.txt .
RUN pip install --no-cache-dir --upgrade pip && \
    grep -v 'llama-cpp-python' requirements.txt | grep -v 'abetlen.github.io' > /tmp/req-nollama.txt && \
    pip install --no-cache-dir -r /tmp/req-nollama.txt && \
    pip install --no-cache-dir llama-cpp-python==0.3.1

COPY app/ ./app/

EXPOSE 8001

CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8001", "--log-level", "info"]
