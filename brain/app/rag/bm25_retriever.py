import logging

from rank_bm25 import BM25Okapi

from app.rag.lemmatizer import lemmatize_text
from app.rag.models import Chunk, RetrievalResult

log = logging.getLogger(__name__)


_TOP_N = 20


_AIRLINE_SYNONYMS = {
    "s7": ["s7", "с7", "сибирь", "s 7"],
    "aeroflot": ["аэрофлот", "aeroflot"],
    "pobeda": ["победа", "pobeda"],
}


def detect_airline_filter(query: str) -> str | None:
    lowered = query.lower()
    query_lemmas = set(lemmatize_text(query).split())

    matched: set[str] = set()
    for code, synonyms in _AIRLINE_SYNONYMS.items():
        for syn in synonyms:
            syn_l = syn.lower()
            if " " in syn_l:
                if syn_l in lowered:
                    matched.add(code)
                    break
            else:
                syn_lemma = lemmatize_text(syn_l)
                if (syn_lemma and syn_lemma in query_lemmas) or syn_l in query_lemmas:
                    matched.add(code)
                    break

    if len(matched) == 1:
        return next(iter(matched))
    return None


class BM25Retriever:
    def __init__(self, chunks: list[Chunk]):
        self._chunks = chunks
        self._corpus_tokens = [chunk.lemmatized.split() for chunk in chunks]

        self._bm25 = BM25Okapi(self._corpus_tokens) if self._corpus_tokens else None

    def retrieve(
        self,
        query: str,
        top_k: int = 5,
        airline_filter: str | None = None,
    ) -> list[RetrievalResult]:

        if self._bm25 is None:
            return []

        query_tokens = lemmatize_text(query).split()
        scores = self._bm25.get_scores(query_tokens)


        ranked = sorted(range(len(self._chunks)), key=lambda i: -scores[i])[:_TOP_N]

        results: list[RetrievalResult] = []
        for idx in ranked:
            chunk = self._chunks[idx]
            if airline_filter is not None and chunk.airline != airline_filter:
                continue
            results.append(RetrievalResult(chunk=chunk, score=float(scores[idx])))
            if len(results) >= top_k:
                break
        return results
