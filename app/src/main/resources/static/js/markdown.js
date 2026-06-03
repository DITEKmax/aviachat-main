
export function renderMarkdown(text) {

    const escaped = String(text ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;");


    const inline = escaped
        .replace(/\*\*(.+?)\*\*/g, "<strong>$1</strong>")
        .replace(/\*(.+?)\*/g, "<em>$1</em>")
        .replace(/`(.+?)`/g, "<code>$1</code>");

    const lines = inline.split("\n");
    const parts = [];
    let depth = 0;
    let textBuffer = [];

    const flushText = () => {
        if (textBuffer.length) {
            parts.push(textBuffer.join("<br>"));
            textBuffer = [];
        }
    };
    const closeLists = () => {
        while (depth > 0) {
            parts.push("</ul>");
            depth--;
        }
    };

    const listRe = /^(\s*)- (.*)$/;
    for (const line of lines) {
        const m = line.match(listRe);
        if (m) {

            flushText();
            const indent = m[1].replace(/\t/g, "  ").length;
            const target = Math.floor(indent / 2) + 1;
            while (depth < target) {
                parts.push("<ul>");
                depth++;
            }
            while (depth > target) {
                parts.push("</ul>");
                depth--;
            }
            parts.push(`<li>${m[2]}</li>`);
        } else {

            closeLists();
            textBuffer.push(line);
        }
    }
    closeLists();
    flushText();

    return parts.join("");
}
