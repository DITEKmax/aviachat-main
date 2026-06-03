import { renderMarkdown } from "./markdown.js";

const FAKE_STATUSES = [
    "Анализирую запрос…",
    "Ищу в базе знаний…",
    "Подключаю агента…",
    "Формирую ответ…",
];

function sleep(ms) {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

export function startProgress(messagesEl) {
    const node = document.createElement("div");
    node.className = "msg msg-progress";
    node.textContent = FAKE_STATUSES[0];
    messagesEl.appendChild(node);
    messagesEl.scrollTop = messagesEl.scrollHeight;

    let idx = 0;
    node._progressTimer = setInterval(() => {
        idx = (idx + 1) % FAKE_STATUSES.length;
        node.textContent = FAKE_STATUSES[idx];
    }, 1500);

    return node;
}

export async function stopProgressWithRealSteps(node, meta) {
    clearInterval(node._progressTimer);
    node._progressTimer = null;

    const steps = buildSteps(meta);
    for (const step of steps) {
        node.textContent = step;
        node.scrollIntoView?.({ block: "nearest" });
        await sleep(400);
    }
    node.remove();
}

export function buildSteps(meta) {
    if (!meta) return ["Готово"];

    if (Array.isArray(meta.pipeline_steps) && meta.pipeline_steps.length > 0) {
        return meta.pipeline_steps;
    }

    const steps = [];
    if (meta.intent) steps.push(`Классификация интента → ${meta.intent}`);
    if (meta.agent_used && meta.agent_used !== "none") {
        steps.push(`Вызов ${meta.agent_used}`);
    }
    for (const t of meta.tools_called || []) {
        steps.push(`Инструмент ${t.name}`);
    }
    if (Array.isArray(meta.rag_sources) && meta.rag_sources.length > 0) {
        steps.push(`Найдено документов: ${meta.rag_sources.length}`);
    }
    if (meta.ml_prediction) {
        steps.push("ML-прогноз получен");
    }
    steps.push(`Готово (${meta.elapsed_ms} мс)`);
    return steps;
}

export async function typewriter(element, text, speedMs = 8) {
    const full = String(text ?? "");
    element.textContent = "";
    for (let i = 0; i < full.length; i++) {
        element.textContent += full[i];
        if (i % 3 === 0) await sleep(speedMs);
    }
    element.innerHTML = renderMarkdown(full);
}
