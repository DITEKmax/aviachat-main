import re

import pymorphy3


_morph = pymorphy3.MorphAnalyzer()



_TOKEN_RE = re.compile(r"\w+", re.UNICODE)



_STOPWORDS = frozenset(
    {

        "в", "во", "на", "с", "со", "к", "ко", "о", "об", "обо", "от", "ото",
        "до", "за", "по", "из", "изо", "у", "для", "при", "про", "над", "под",
        "перед", "без", "через", "между", "около", "после", "кроме", "ради",

        "и", "а", "но", "или", "да", "что", "чтобы", "как", "если", "также",
        "либо", "чем", "потому", "поэтому", "хотя", "зато", "однако", "ибо",

        "не", "ни", "ли", "бы", "же", "вот", "вон", "лишь", "только", "уже",
        "ещё", "еще", "разве", "неужели", "именно", "даже", "пусть", "пускай",
    }
)


def lemmatize_text(text: str) -> str:
    lemmas = []
    for token in _TOKEN_RE.findall(text.lower()):
        lemma = _morph.parse(token)[0].normal_form
        if lemma not in _STOPWORDS:
            lemmas.append(lemma)
    return " ".join(lemmas)
