
import { getOrCreateSession, loadHistory, clearSession } from "./session.js";
import { startRecording, stopRecordingAndTranscribe, playAudio } from "./audio.js";
import { renderMarkdown } from "./markdown.js";
import { startProgress, stopProgressWithRealSteps, typewriter } from "./streaming.js";

const messagesEl = document.getElementById("messages");
const formEl = document.getElementById("chat-form");
const inputEl = document.getElementById("message-input");
const sendBtn = document.getElementById("send-btn");
const micBtn = document.getElementById("mic-btn");
const providerSelect = document.getElementById("provider-select");
const newChatBtn = document.getElementById("new-chat-btn");
const providerBtn = document.getElementById("provider-btn");
const providerMenu = document.getElementById("provider-menu");
const providerOptions = document.querySelectorAll(".provider-option");

let sessionId = null;
let recording = false;

newChatBtn.addEventListener("click", async () => {
    if (confirm("Начать новый чат? Текущий будет удалён.")) {
        await clearSession();
    }
});

function openProviderMenu() {
    providerMenu.hidden = false;
    providerBtn.setAttribute("aria-expanded", "true");
}

function closeProviderMenu() {
    providerMenu.hidden = true;
    providerBtn.setAttribute("aria-expanded", "false");
}

function syncProviderMenu() {
    for (const opt of providerOptions) {
        const active = opt.dataset.provider === providerSelect.value;
        opt.classList.toggle("is-active", active);
        opt.setAttribute("aria-checked", active ? "true" : "false");
    }
}

providerBtn.addEventListener("click", (event) => {
    event.stopPropagation();
    if (providerMenu.hidden) {
        openProviderMenu();
    } else {
        closeProviderMenu();
    }
});

for (const opt of providerOptions) {
    opt.addEventListener("click", () => {
        providerSelect.value = opt.dataset.provider;

        providerSelect.dispatchEvent(new Event("change"));
        syncProviderMenu();
        closeProviderMenu();
    });
}


document.addEventListener("click", (event) => {
    if (!providerMenu.hidden && !event.target.closest("#provider-wrap")) {
        closeProviderMenu();
    }
});


syncProviderMenu();

function renderMetaBlock(meta) {
    if (!meta) return null;

    const tools = meta.tools_called || [];
    const sources = meta.rag_sources || [];
    const ml = meta.ml_prediction;
    const hasIntent = meta.intent || (meta.agent_used && meta.agent_used !== "none");
    if (!hasIntent && tools.length === 0 && sources.length === 0 && !ml) {
        return null;
    }

    const block = document.createElement("div");
    block.className = "msg-meta";


    if (hasIntent) {
        const head = document.createElement("div");
        const parts = [];
        if (meta.intent) parts.push(`интент: ${meta.intent}`);
        if (meta.agent_used && meta.agent_used !== "none") {
            parts.push(`агент: ${meta.agent_used}`);
        }
        head.textContent = parts.join(" · ");
        block.appendChild(head);
    }


    if (tools.length > 0 || sources.length > 0) {
        const tagLine = document.createElement("div");
        for (const t of tools) {
            const tag = document.createElement("span");
            tag.className = "meta-tool";
            tag.textContent =
                t.elapsed_ms != null ? `${t.name} (${t.elapsed_ms} мс)` : `${t.name}`;
            tagLine.appendChild(tag);
        }
        for (const s of sources) {
            const tag = document.createElement("span");
            tag.className = "meta-source";
            const label = s.file || s.title || "";
            tag.textContent = [s.airline, label].filter(Boolean).join(" / ");
            tagLine.appendChild(tag);
        }
        block.appendChild(tagLine);
    }


    if (ml) {
        const mlEl = document.createElement("div");
        mlEl.className = "meta-ml";
        const pct = Math.round((ml.probability || 0) * 100);
        mlEl.textContent = `ML-прогноз: ${pct}% (${ml.interpretation || ""})`;
        block.appendChild(mlEl);
    }

    return block;
}







function appendMessage(role, text, meta = null, animate = false) {
    const div = document.createElement("div");
    div.className = `msg msg-${role}`;

    if (role === "assistant") {
        const content = document.createElement("div");
        content.className = "msg-content";
        if (animate) {

            typewriter(content, text);
        } else {
            content.innerHTML = renderMarkdown(text);
        }
        div.appendChild(content);



        const ttsBtn = document.createElement("button");
        ttsBtn.type = "button";
        ttsBtn.className = "tts-btn";
        ttsBtn.textContent = "Озвучить";
        ttsBtn.addEventListener("click", async () => {
            ttsBtn.disabled = true;
            ttsBtn.textContent = "Воспроизведение…";
            try {
                await playAudio(text);
            } catch (ex) {
                appendMessage("error", `Ошибка озвучки: ${ex.message}`);
            } finally {
                ttsBtn.disabled = false;
                ttsBtn.textContent = "Озвучить";
            }
        });
        div.appendChild(ttsBtn);


        const metaBlock = renderMetaBlock(meta);
        if (metaBlock) div.appendChild(metaBlock);
    } else {
        div.textContent = text;
    }

    messagesEl.appendChild(div);
    messagesEl.scrollTop = messagesEl.scrollHeight;
    return div;
}

function setFormEnabled(enabled) {
    inputEl.disabled = !enabled;
    sendBtn.disabled = !enabled;
    if (micBtn) micBtn.disabled = !enabled;
    if (providerSelect) providerSelect.disabled = !enabled;

    if (providerBtn) providerBtn.disabled = !enabled;
}

async function sendMessage(userMessage) {


    const provider = providerSelect ? providerSelect.value : undefined;
    const response = await fetch("/api/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionId, userMessage, provider }),
    });

    if (!response.ok) {
        const body = await response.text();
        throw new Error(`HTTP ${response.status}: ${body || response.statusText}`);
    }
    return response.json();
}

formEl.addEventListener("submit", async (event) => {
    event.preventDefault();
    const text = inputEl.value.trim();
    if (!text) return;


    appendMessage("user", text);
    inputEl.value = "";
    setFormEnabled(false);


    const progressNode = startProgress(messagesEl);

    try {
        const data = await sendMessage(text);

        await stopProgressWithRealSteps(progressNode, data.meta);

        appendMessage("assistant", data.answer, data.meta, true);
    } catch (ex) {

        progressNode.remove();
        appendMessage("error", `Ошибка: ${ex.message}`);
    } finally {
        setFormEnabled(true);
        inputEl.focus();
    }
});



micBtn.addEventListener("click", async () => {
    if (!recording) {
        try {
            await startRecording();
            recording = true;
            micBtn.classList.add("recording");
        } catch (ex) {

            appendMessage("error", `Нет доступа к микрофону: ${ex.message}`);
        }
        return;
    }


    recording = false;
    micBtn.classList.remove("recording");
    micBtn.disabled = true;
    try {
        const text = await stopRecordingAndTranscribe();
        inputEl.value = text;
        inputEl.focus();
    } catch (ex) {
        appendMessage("error", `Ошибка распознавания: ${ex.message}`);
    } finally {
        micBtn.disabled = false;
    }
});

async function init() {

    setFormEnabled(false);
    try {
        sessionId = await getOrCreateSession();
        const history = await loadHistory(sessionId);
        for (const msg of history) {

            appendMessage(msg.role, msg.content, msg.meta);
        }
        messagesEl.scrollTop = messagesEl.scrollHeight;
        setFormEnabled(true);
        inputEl.focus();
    } catch (ex) {
        appendMessage("error", `Не удалось инициализировать сессию: ${ex.message}`);

    }
}

init();
