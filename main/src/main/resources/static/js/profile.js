// ==========================================================================
// TRANG QUẢN LÝ HỒ SƠ CÁ NHÂN (USER PROFILE JAVASCRIPT)
// ==========================================================================

let currentUserProfile = null;
let userRatingsData = [];

// Server dùng SNAKE_CASE (created_at, avatar_url...) nên đọc cả 2 kiểu tên trường
function pickField(obj, camel, snake) {
    if (!obj) return undefined;
    return obj[camel] !== undefined && obj[camel] !== null ? obj[camel] : obj[snake];
}

// Chuyển LocalDateTime (chuỗi ISO hoặc mảng [y, m, d, ...]) thành dd/MM/yyyy
function formatProfileDate(value) {
    if (!value) return "";
    let d;
    if (Array.isArray(value)) {
        d = new Date(value[0], (value[1] || 1) - 1, value[2] || 1);
    } else {
        d = new Date(String(value).replace(" ", "T").slice(0, 19));
    }
    if (isNaN(d.getTime())) return "";
    return `${String(d.getDate()).padStart(2, "0")}/${String(d.getMonth() + 1).padStart(2, "0")}/${d.getFullYear()}`;
}


document.addEventListener("DOMContentLoaded", async () => {
    await loadUserProfile();
    setupProfileForms();
});

// Chuyển đổi giữa các tab
window.switchProfileTab = function (tabName) {
    document.querySelectorAll(".profile-tab-btn").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.tab === tabName);
    });

    document.querySelectorAll(".profile-tab-content").forEach(pane => {
        pane.classList.toggle("active", pane.id === `tab-${tabName}`);
    });
};

// 1. Tải thông tin người dùng từ máy chủ
async function loadUserProfile() {
    try {
        const res = await apiFetch("/auth/me");
        if (!res.ok) {
            showNotLoggedInState();
            return;
        }

        const data = await res.json();
        currentUserProfile = data.data || data;

        if (!currentUserProfile || !currentUserProfile.username) {
            showNotLoggedInState();
            return;
        }

        renderUserInfo(currentUserProfile);
        await loadUserRatings();

    } catch (err) {
        console.error("Lỗi tải thông tin hồ sơ:", err);
        showNotLoggedInState();
    }
}

function showNotLoggedInState() {
    const notLoggedIn = document.getElementById("not-logged-in-container");
    const profileWrap = document.getElementById("profile-container");
    if (notLoggedIn) notLoggedIn.style.display = "block";
    if (profileWrap) profileWrap.style.display = "none";

    const triggerBtn = document.getElementById("profile-login-trigger-btn");
    if (triggerBtn) {
        triggerBtn.addEventListener("click", () => {
            const authModal = document.getElementById("auth-modal-backdrop");
            if (authModal) authModal.style.display = "flex";
        });
    }
}

// 2. Hiển thị thông tin người dùng lên banner & form
function renderUserInfo(user) {
    const notLoggedIn = document.getElementById("not-logged-in-container");
    const profileWrap = document.getElementById("profile-container");
    if (notLoggedIn) notLoggedIn.style.display = "none";
    if (profileWrap) profileWrap.style.display = "block";

    // Username & Email
    document.getElementById("profile-username").textContent = user.username;
    document.getElementById("profile-email").textContent = user.email || "Chưa cập nhật email";
    
    // Ngày tham gia
    const joinDateEl = document.getElementById("profile-joined-date");
    if (joinDateEl) {
        joinDateEl.textContent = formatProfileDate(pickField(user, "createdAt", "created_at")) || "Chưa rõ";
    }

    // Role badge
    const roleBadge = document.getElementById("profile-role-badge");
    if (roleBadge) {
        const role = user.role || "USER";
        roleBadge.textContent = role;
        roleBadge.className = "profile-role-badge";
        if (role === "ADMIN") roleBadge.classList.add("role-admin");
        else if (role === "STAFF") roleBadge.classList.add("role-staff");
        else roleBadge.classList.add("role-user");
    }

    // Avatar: Mặc định là logo web (/media/logo.png) nếu chưa có hoặc mới tạo
    const avatarImg = document.getElementById("profile-avatar-img");
    const rawAvatar = (pickField(user, "avatarUrl", "avatar_url") || "").trim();
    const avatar = rawAvatar !== "" ? rawAvatar : "/media/logo.png";
    if (avatarImg) {
        avatarImg.src = avatar;
        avatarImg.onerror = () => {
            avatarImg.src = "/media/logo.png";
        };
    }

    // Điền dữ liệu vào form cập nhật
    const inputUser = document.getElementById("input-username");
    const inputEmail = document.getElementById("input-email");
    const inputAvatar = document.getElementById("input-avatar");
    if (inputUser) inputUser.value = user.username;
    if (inputEmail) inputEmail.value = user.email || "";
    if (inputAvatar) {
        inputAvatar.value = rawAvatar !== "/media/logo.png" ? rawAvatar : "";
    }
}

// 3. Tải lịch sử đánh giá phim
async function loadUserRatings() {
    try {
        const res = await apiFetch("/user/ratings/my");
        const data = await res.json();
        userRatingsData = data.data || [];

        // Cập nhật số lượng
        const count = userRatingsData.length;
        document.getElementById("profile-stat-ratings").textContent = count;
        document.getElementById("tab-ratings-count").textContent = count;

        renderRatingsSummary(userRatingsData);
        renderRatingsList(userRatingsData);
    } catch (err) {
        console.error("Lỗi loadUserRatings:", err);
    }
}

function renderRatingsSummary(items) {
    const box = document.getElementById("profile-ratings-summary");
    if (!box) return;
    if (!items || items.length === 0) {
        box.style.display = "none";
        return;
    }
    const scores = items.map(i => Number(i.rating)).filter(n => !isNaN(n));
    const avg = scores.length ? scores.reduce((a, b) => a + b, 0) / scores.length : 0;
    const max = scores.length ? Math.max(...scores) : 0;

    box.style.display = "grid";
    box.innerHTML = `
        <div class="ratings-summary-item">
            <span class="ratings-summary-value">${items.length}</span>
            <span class="ratings-summary-label">Phim đã đánh giá</span>
        </div>
        <div class="ratings-summary-item">
            <span class="ratings-summary-value">${avg.toFixed(1)}<small>/10</small></span>
            <span class="ratings-summary-label">Điểm trung bình</span>
        </div>
        <div class="ratings-summary-item">
            <span class="ratings-summary-value">${max.toFixed(1)}<small>/10</small></span>
            <span class="ratings-summary-label">Điểm cao nhất</span>
        </div>
    `;
}

function renderRatingsList(items) {
    const list = document.getElementById("profile-ratings-list");
    const empty = document.getElementById("profile-ratings-empty");

    if (!items || items.length === 0) {
        list.style.display = "none";
        empty.style.display = "block";
        return;
    }

    list.style.display = "flex";
    empty.style.display = "none";

    list.innerHTML = items.map(item => {
        const rId = Number(item.id);
        const mId = encodeURIComponent(pickField(item, "movieId", "movie_id") ?? "");
        const title = escapeHtml(pickField(item, "movieTitle", "movie_title") || "Phim");
        const poster = escapeHtml(safeUrl(pickField(item, "moviePosterUrl", "movie_poster_url"), "/media/logo.png"));
        const scoreNum = Number(item.rating);
        const score = isNaN(scoreNum) ? "?" : scoreNum.toFixed(1);
        const pct = isNaN(scoreNum) ? 0 : Math.max(0, Math.min(100, scoreNum * 10));
        const dateStr = formatProfileDate(
            pickField(item, "updatedAt", "updated_at") || pickField(item, "createdAt", "created_at")
        );
        const detailUrl = `/series_detail.html?id=${mId}`;

        return `
            <article class="rating-history-item">
                <a href="${detailUrl}" class="rating-movie-poster-link">
                    <img src="${poster}" alt="${title}" class="rating-movie-poster" loading="lazy" onerror="this.src='/media/logo.png'" />
                </a>
                <div class="rating-movie-info">
                    <h4><a href="${detailUrl}" title="${title}">${title}</a></h4>
                    <div class="rating-meta-row">
                        <span class="rating-stars" aria-hidden="true">
                            <span class="rating-stars-fill" style="width: ${pct}%">★★★★★</span>★★★★★
                        </span>
                        <span class="rating-given-score">${score}<small>/10</small></span>
                    </div>
                    ${dateStr ? `<span class="rating-date">🕒 Đánh giá ngày ${dateStr}</span>` : ""}
                </div>
                <div class="rating-actions">
                    <a href="${detailUrl}" class="btn-view-movie">▶ Xem phim</a>
                    <button type="button" class="btn-remove-rating" onclick="removeRatingItem(${rId})" title="Xóa đánh giá">🗑 Xóa</button>
                </div>
            </article>
        `;
    }).join("");
}

window.removeRatingItem = async function (ratingId) {
    if (!confirm("Bạn có chắc chắn muốn xóa đánh giá cho bộ phim này không?")) return;
    try {
        const res = await apiFetch(`/user/ratings/${ratingId}`, { method: "DELETE" });
        if (res.ok) {
            await loadUserRatings();
        } else {
            alert("Không thể xóa đánh giá!");
        }
    } catch (e) {
        alert("Lỗi kết nối máy chủ!");
    }
};

// 5. Cài đặt các biểu mẫu cập nhật thông tin & đổi mật khẩu
function setupProfileForms() {
    // Form 1: Cập nhật Email & Avatar
    const updateForm = document.getElementById("update-profile-form");
    const updateAlert = document.getElementById("profile-update-alert");

    if (updateForm) {
        updateForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            updateAlert.className = "profile-alert";
            updateAlert.style.display = "none";

            const email = document.getElementById("input-email").value.trim();
            const avatarUrl = document.getElementById("input-avatar").value.trim();

            try {
                const res = await apiFetch("/user/profile", {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ email, avatar_url: avatarUrl })
                });

                const data = await res.json();
                if (res.ok && data.success !== false) {
                    updateAlert.textContent = "✓ Cập nhật thông tin hồ sơ thành công!";
                    updateAlert.classList.add("success");
                    currentUserProfile = data.data || currentUserProfile;
                    currentUserProfile.email = email;
                    currentUserProfile.avatarUrl = avatarUrl;
                    renderUserInfo(currentUserProfile);
                } else {
                    updateAlert.textContent = data.message || "Không thể cập nhật hồ sơ!";
                    updateAlert.classList.add("error");
                }
            } catch (err) {
                updateAlert.textContent = "Lỗi kết nối tới máy chủ!";
                updateAlert.classList.add("error");
            }
        });
    }

    // Form 2: Đổi mật khẩu
    const pwdForm = document.getElementById("change-password-form");
    const pwdAlert = document.getElementById("change-password-alert");

    if (pwdForm) {
        pwdForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            pwdAlert.className = "profile-alert";
            pwdAlert.style.display = "none";

            const oldPassword = document.getElementById("input-old-password").value;
            const newPassword = document.getElementById("input-new-password").value;
            const confirmPassword = document.getElementById("input-confirm-password").value;

            if (newPassword !== confirmPassword) {
                pwdAlert.textContent = "Mật khẩu mới và xác nhận mật khẩu không khớp!";
                pwdAlert.classList.add("error");
                return;
            }

            if (newPassword.length < 6) {
                pwdAlert.textContent = "Mật khẩu mới phải có tối thiểu 6 ký tự!";
                pwdAlert.classList.add("error");
                return;
            }

            try {
                const res = await apiFetch("/user/profile/change-password", {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ old_password: oldPassword, new_password: newPassword, confirm_password: confirmPassword })
                });

                const data = await res.json();
                if (res.ok && data.success !== false) {
                    pwdAlert.textContent = "✓ Đổi mật khẩu thành công!";
                    pwdAlert.classList.add("success");
                    pwdForm.reset();
                } else {
                    pwdAlert.textContent = data.message || "Không thể đổi mật khẩu!";
                    pwdAlert.classList.add("error");
                }
            } catch (err) {
                pwdAlert.textContent = "Lỗi kết nối tới máy chủ!";
                pwdAlert.classList.add("error");
            }
        });
    }
}

