from pathlib import Path

from app.config import get_settings
from app.rag.bm25_retriever import BM25Retriever
from app.rag.loader import load_knowledge_base

_retriever: BM25Retriever | None = None


def build_index(kb_path: Path) -> BM25Retriever:
    chunks = load_knowledge_base(kb_path)
    return BM25Retriever(chunks)


def get_retriever() -> BM25Retriever:
    global _retriever
    if _retriever is None:
        _retriever = build_index(get_settings().kb_path)
    return _retriever
