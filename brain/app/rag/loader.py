import logging
import time
from pathlib import Path

from app.rag.chunker import chunk_text
from app.rag.lemmatizer import lemmatize_text
from app.rag.models import Chunk

log = logging.getLogger(__name__)


def load_knowledge_base(root: Path) -> list[Chunk]:

    started = time.time()
    root = Path(root)

    txt_files = sorted(root.rglob("*.txt"))
    if not txt_files:
        log.warning("Knowledge base пуста: %s", root)
        return []

    chunks: list[Chunk] = []
    for txt_path in txt_files:
        rel = txt_path.relative_to(root)
        airline = rel.parts[0]


        source_file = rel.as_posix()
        text = txt_path.read_text(encoding="utf-8")
        for i, piece in enumerate(chunk_text(text)):
            chunks.append(
                Chunk(
                    text=piece,
                    lemmatized=lemmatize_text(piece),
                    airline=airline,
                    source_file=source_file,
                    chunk_index=i,
                )
            )

    elapsed_ms = int((time.time() - started) * 1000)
    log.info(
        "Knowledge base загружена: файлов=%d, чанков=%d, время=%dмс",
        len(txt_files),
        len(chunks),
        elapsed_ms,
    )
    return chunks
