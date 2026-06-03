
let recorder = null;
let stream = null;
let chunks = [];

export async function startRecording() {
    stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    chunks = [];
    recorder = new MediaRecorder(stream, { mimeType: "audio/webm;codecs=opus" });
    recorder.ondataavailable = (event) => {
        if (event.data && event.data.size > 0) {
            chunks.push(event.data);
        }
    };
    recorder.start();
    return stream;
}

export async function stopRecordingAndTranscribe() {
    return new Promise((resolve, reject) => {
        if (!recorder) {
            reject(new Error("Запись не запущена"));
            return;
        }

        recorder.onstop = async () => {

            if (stream) {
                stream.getTracks().forEach((track) => track.stop());
            }
            try {
                const blob = new Blob(chunks, { type: "audio/webm" });
                const form = new FormData();
                form.append("file", blob, "recording.webm");

                const res = await fetch("/api/audio/transcribe", {
                    method: "POST",
                    body: form,
                });
                if (!res.ok) {
                    const body = await res.text();
                    throw new Error(`HTTP ${res.status}: ${body || res.statusText}`);
                }
                const result = await res.json();
                resolve(result.text);
            } catch (ex) {
                reject(ex);
            } finally {
                recorder = null;
                stream = null;
                chunks = [];
            }
        };

        recorder.stop();
    });
}


export async function playAudio(text) {
    const res = await fetch("/api/audio/synthesize", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ text }),
    });
    if (!res.ok) {
        const body = await res.text();
        throw new Error(`HTTP ${res.status}: ${body || res.statusText}`);
    }
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    const audio = new Audio(url);
    audio.onended = () => URL.revokeObjectURL(url);
    await audio.play();
}
