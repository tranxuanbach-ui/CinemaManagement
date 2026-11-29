// ==========================================================================
// TIỆN ÍCH DÙNG CHUNG CHO MỌI TRANG (nạp trước các file JS khác)
// ==========================================================================

/**
 * Escape chuỗi trước khi chèn vào HTML (nội dung thẻ hoặc giá trị thuộc tính).
 * Dùng cho MỌI dữ liệu lấy từ server/người dùng khi ghép vào innerHTML để tránh XSS.
 */
function escapeHtml(value) {
    if (value === null || value === undefined) return "";
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

/**
 * Escape chuỗi để làm tham số JS trong thuộc tính sự kiện, ví dụ:
 *   onclick="doSomething(1, '${escapeJsArg(name)}')"
 * Escape theo chuỗi JS trước (\, ', xuống dòng), sau đó escape theo thuộc tính HTML.
 */
function escapeJsArg(value) {
    if (value === null || value === undefined) return "";
    const jsSafe = String(value)
        .replace(/\\/g, "\\\\")
        .replace(/'/g, "\\'")
        .replace(/\r/g, "\\r")
        .replace(/\n/g, "\\n");
    return escapeHtml(jsSafe);
}

/**
 * Chỉ cho phép URL an toàn (http/https hoặc đường dẫn nội bộ) khi gán vào src/href.
 * Chặn các URL kiểu "javascript:..." — trả về fallback nếu không hợp lệ.
 */
function safeUrl(url, fallback = "") {
    const s = String(url ?? "").trim();
    if (!s) return fallback;
    if (/^(https?:)?\/\//i.test(s) || /^\/(?!\/)/.test(s) || /^data:image\//i.test(s)) return s;
    if (!/^[a-z][a-z0-9+.-]*:/i.test(s)) return s; // đường dẫn tương đối
    return fallback;
}
