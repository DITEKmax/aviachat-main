from dataclasses import dataclass


@dataclass
class Chunk:
    text: str
    lemmatized: str
    airline: str
    source_file: str
    chunk_index: int


@dataclass
class RetrievalResult:
    chunk: Chunk
    score: float
