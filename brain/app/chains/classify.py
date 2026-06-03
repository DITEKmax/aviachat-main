import logging

from langchain_core.output_parsers import StrOutputParser
from langchain_core.prompts import ChatPromptTemplate

log = logging.getLogger(__name__)

VALID_INTENTS = {"rules_query", "delay_query", "rights_query", "small_talk"}

FALLBACK_INTENT = "rules_query"

CLASSIFY_PROMPT = ChatPromptTemplate.from_messages(
    [
        (
            "system",
            "Классифицируй запрос пассажира к авиа-ассистенту в один из 4 "
            "интентов. Отвечай ровно одним словом из списка: rules_query, "
            "delay_query, rights_query, small_talk.\n\n"
            "rules_query — вопрос про правила перевозки конкретной "
            "авиакомпании (багаж, ручная кладь, животные, дети, возврат "
            "билета, регистрация).\n"
            "delay_query — вопрос про задержку конкретного рейса или прогноз "
            "вероятности задержки.\n"
            "rights_query — вопрос про права пассажира при "
            "задержке/отмене/компенсации (ВК РФ, ФАП-82).\n"
            "small_talk — приветствие, благодарность, общий разговор без "
            "авиа-темы, мета-вопросы про ассистента.\n\n"
            "Примеры:\n"
            "«Сколько килограммов багажа в эконом-классе у Аэрофлота?» → "
            "rules_query\n"
            "«Можно ли провезти кошку в салоне S7?» → rules_query\n"
            "«Будет ли задержан рейс SVO-AER в субботу?» → delay_query\n"
            "«Часто ли задерживают рейсы из Шереметьево в Сочи?» → "
            "delay_query\n"
            "«Какая компенсация положена при задержке рейса на 5 часов?» → "
            "rights_query\n"
            "«Обязаны ли меня кормить, если рейс задержали?» → rights_query\n"
            "«Привет, как дела?» → small_talk\n"
            "«Спасибо за помощь!» → small_talk",
        ),
        ("human", "{message}"),
    ]
)


def classify_intent(llm, user_message: str) -> str:

    chain = CLASSIFY_PROMPT | llm | StrOutputParser()
    raw = chain.invoke({"message": user_message})

    cleaned = raw.strip().lower().strip(".,!?;:\"'«»()[] \t\n")
    if cleaned in VALID_INTENTS:
        return cleaned


    for intent in VALID_INTENTS:
        if intent in cleaned:
            return intent

    log.warning(
        "Невалидный интент от классификатора: '%s' → fallback на %s",
        raw,
        FALLBACK_INTENT,
    )
    return FALLBACK_INTENT
