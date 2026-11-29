// ==========================================================================
// NÚT ẨN/HIỆN MẬT KHẨU (dùng chung cho mọi trang)
// Tự gắn nút 👁 vào tất cả <input type="password">, kể cả input được tạo động
// (ví dụ modal đăng nhập/đăng ký do app.js render).
// ==========================================================================
(function () {
    const EYE_OPEN = `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>`;
    const EYE_OFF = `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><path d="M14.12 14.12a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>`;

    function injectStyles() {
        if (document.getElementById("pw-toggle-styles")) return;
        const style = document.createElement("style");
        style.id = "pw-toggle-styles";
        style.textContent = `
            .pw-toggle-wrap { position: relative; display: block; width: 100%; }
            .pw-toggle-wrap > input { width: 100%; box-sizing: border-box; padding-right: 42px !important; }
            .pw-toggle-btn {
                position: absolute; top: 50%; right: 8px; transform: translateY(-50%);
                width: 30px; height: 30px; padding: 0; border: none; border-radius: 6px;
                background: transparent; color: var(--text-muted, #888);
                display: inline-flex; align-items: center; justify-content: center;
                cursor: pointer; transition: color .2s, background .2s;
            }
            .pw-toggle-btn:hover { color: var(--accent-color, #f1800f); background: rgba(127,127,127,.12); }
            .pw-toggle-btn:focus-visible { outline: 2px solid var(--accent-color, #f1800f); outline-offset: 1px; }
            .pw-toggle-btn.is-visible { color: var(--accent-color, #f1800f); }
        `;
        document.head.appendChild(style);
    }

    function attachToggle(input) {
        if (!input || input.dataset.pwToggle === "1") return;
        input.dataset.pwToggle = "1";

        // Bọc input để đặt nút bên trong; chuyển margin của input ra wrapper để nút luôn canh giữa
        const wrap = document.createElement("span");
        wrap.className = "pw-toggle-wrap";
        const cs = window.getComputedStyle(input);
        wrap.style.margin = cs.margin;
        input.style.margin = "0";
        input.parentNode.insertBefore(wrap, input);
        wrap.appendChild(input);

        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "pw-toggle-btn";
        btn.tabIndex = 0;
        btn.innerHTML = EYE_OPEN;
        btn.title = "Hiện mật khẩu";
        btn.setAttribute("aria-label", "Hiện mật khẩu");
        wrap.appendChild(btn);

        btn.addEventListener("mousedown", e => e.preventDefault()); // giữ focus ở ô nhập
        btn.addEventListener("click", () => {
            const show = input.type === "password";
            input.type = show ? "text" : "password";
            btn.innerHTML = show ? EYE_OFF : EYE_OPEN;
            btn.classList.toggle("is-visible", show);
            const label = show ? "Ẩn mật khẩu" : "Hiện mật khẩu";
            btn.title = label;
            btn.setAttribute("aria-label", label);
        });

        // Khi form reset -> ẩn mật khẩu lại
        if (input.form && !input.form.dataset.pwToggleReset) {
            input.form.dataset.pwToggleReset = "1";
            input.form.addEventListener("reset", () => window.hidePasswords(input.form));
        }
    }

    // Ẩn lại tất cả mật khẩu đang hiện trong vùng root (gọi khi mở modal / reset form)
    window.hidePasswords = function (root) {
        (root || document).querySelectorAll(".pw-toggle-btn.is-visible").forEach(b => b.click());
    };

    function scan(root) {
        if (!root || !root.querySelectorAll) return;
        if (root.matches && root.matches('input[type="password"]')) attachToggle(root);
        root.querySelectorAll('input[type="password"]').forEach(attachToggle);
    }

    function init() {
        injectStyles();
        scan(document.body);
        new MutationObserver(mutations => {
            for (const m of mutations) m.addedNodes.forEach(n => n.nodeType === 1 && scan(n));
        }).observe(document.body, { childList: true, subtree: true });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", init);
    } else {
        init();
    }
})();
