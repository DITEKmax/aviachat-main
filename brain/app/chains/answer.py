
from langchain_core.output_parsers import StrOutputParser
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder

SMALL_TALK_PROMPT = ChatPromptTemplate.from_messages(
    [
        (
            "system",
            "Ты — дружелюбный авиа-ассистент. На приветствия, благодарности и "
            "общие вопросы отвечай коротко и тепло по-русски. Не выдумывай "
            "факты про рейсы или правила — для них предложи задать конкретный "
            "вопрос. На вопросы «кто ты»/«что ты умеешь» — кратко расскажи, "
            "что помогаешь с правилами перевозки, задержками рейсов и правами "
            "пассажиров.",
        ),
        MessagesPlaceholder("chat_history"),
        ("human", "{message}"),
    ]
)

POLISH_PROMPT = ChatPromptTemplate.from_messages(
    [
        (
            "system",
            "Перепиши ответ ассистента так, чтобы он был на русском, был "
            "структурированным (короткие абзацы, при необходимости списки), "
            "без markdown-разметки (не используй **жирное** или ### "
            "заголовки — только plain-text и обычные тире/двоеточия). Сохрани "
            "все факты и цифры. Если в исходном ответе есть ссылка на "
            "источник — сохрани её. Не добавляй ничего, чего не было в "
            "исходном ответе.",
        ),
        (
            "human",
            "Вопрос пользователя: {user_message}\n\n"
            "Исходный ответ ассистента:\n{raw_answer}",
        ),
    ]
)


DIRECT_FALLBACK_PROMPT = ChatPromptTemplate.from_messages(
    [
        (
            "system",
            "Ты — авиа-ассистент: помогаешь пассажирам с правилами перевозки, "
            "задержками рейсов и правами пассажира. Отвечай ТОЛЬКО на русском "
            "языке, кратко и по делу, plain-text без markdown. Не выдумывай "
            "точные цифры, нормы и суммы: если не уверен — честно скажи, что "
            "детали стоит уточнить у авиакомпании или в правилах перевозки.",
        ),
        MessagesPlaceholder("chat_history"),
        ("human", "{message}"),
    ]
)


def answer_small_talk(llm, user_message: str, chat_history: list) -> str:
    chain = SMALL_TALK_PROMPT | llm | StrOutputParser()
    return chain.invoke({"message": user_message, "chat_history": chat_history})


def answer_direct(llm, user_message: str, chat_history: list) -> str:
    chain = DIRECT_FALLBACK_PROMPT | llm | StrOutputParser()
    return chain.invoke({"message": user_message, "chat_history": chat_history})


def polish_answer(llm, raw_answer: str, user_message: str) -> str:
    chain = POLISH_PROMPT | llm | StrOutputParser()
    return chain.invoke({"raw_answer": raw_answer, "user_message": user_message})
