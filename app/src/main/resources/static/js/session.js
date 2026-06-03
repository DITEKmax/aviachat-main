const STORAGE_KEY = "aviachat.sessionId";

export async function getOrCreateSession() {
    const storedId = localStorage.getItem(STORAGE_KEY);

    if (storedId) {
        const res = await fetch(`/api/sessions/${storedId}`);
        if (res.ok) {
            return storedId;
        }
        if (res.status !== 404) {

            throw new Error(`GET /api/sessions/${storedId} → HTTP ${res.status}`);
        }

    }

    return await createNewSession();
}

export async function loadHistory(sessionId) {
    const res = await fetch(`/api/sessions/${sessionId}/messages`);
    if (!res.ok) {
        throw new Error(`GET /api/sessions/${sessionId}/messages → HTTP ${res.status}`);
    }
    return await res.json();
}


export async function clearSession() {
    const id = localStorage.getItem(STORAGE_KEY);
    if (id) {
        await fetch(`/api/sessions/${id}`, { method: "DELETE" });
    }
    localStorage.removeItem(STORAGE_KEY);
    location.reload();
}

async function createNewSession() {
    const res = await fetch("/api/sessions", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: "{}",
    });
    if (!res.ok) {
        throw new Error(`POST /api/sessions → HTTP ${res.status}`);
    }
    const data = await res.json();
    localStorage.setItem(STORAGE_KEY, data.sessionId);
    return data.sessionId;
}
