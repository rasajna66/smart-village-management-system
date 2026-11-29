const SVMS = {
    getToken() {
        return localStorage.getItem("svms_token");
    },
    getUser() {
        try {
            const raw = localStorage.getItem("svms_user");
            return raw ? JSON.parse(raw) : null;
        } catch {
            return null;
        }
    },
    setAuth(token, user) {
        localStorage.setItem("svms_token", token);
        localStorage.setItem("svms_user", JSON.stringify(user));
    },
    logout() {
        localStorage.removeItem("svms_token");
        localStorage.removeItem("svms_user");
        window.location.href = "/login.html";
    },
    getLang() {
        return localStorage.getItem("svms_lang") || "en";
    },
    setLang(lang) {
        localStorage.setItem("svms_lang", lang);
        this.applyTranslations();
        this.renderNavbar();
    },
    t(key) {
        const lang = this.getLang();
        return (I18N[lang] && I18N[lang][key]) || (I18N.en && I18N.en[key]) || key;
    },
    applyTranslations() {
        document.querySelectorAll("[data-i18n]").forEach(el => {
            const key = el.getAttribute("data-i18n");
            const val = this.t(key);
            if (el.tagName === "INPUT" || el.tagName === "TEXTAREA") {
                el.placeholder = val;
            } else {
                el.textContent = val;
            }
        });
    },
    async api(path, options = {}) {
        const headers = options.headers ? { ...options.headers } : {};
        const token = this.getToken();
        if (token) {
            headers["Authorization"] = `Bearer ${token}`;
        }
        if (!(options.body instanceof FormData) && !headers["Content-Type"]) {
            headers["Content-Type"] = "application/json";
        }
        const res = await fetch(path, { ...options, headers });
        if (res.status === 401) {
            if (!path.startsWith("/api/auth/")) {
                localStorage.removeItem("svms_token");
                localStorage.removeItem("svms_user");
            }
        }
        if (res.status === 204) return null;
        const text = await res.text();
        let data = null;
        try {
            data = text ? JSON.parse(text) : null;
        } catch {
            data = { message: text };
        }
        if (!res.ok) {
            const msg = (data && (data.error || data.message)) || `Request failed (${res.status})`;
            const err = new Error(msg);
            err.status = res.status;
            err.details = data && data.details;
            throw err;
        }
        return data;
    },
    requireAuth(requiredRole = null) {
        const token = this.getToken();
        const user = this.getUser();
        if (!token || !user) {
            window.location.href = "/login.html";
            return null;
        }
        if (requiredRole && user.role !== requiredRole) {
            window.location.href = user.role === "ADMIN" ? "/admin-dashboard.html" : "/citizen-dashboard.html";
            return null;
        }
        return user;
    },
    esc(str) {
        if (str === null || str === undefined) return "";
        return String(str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    },
    statusBadge(status) {
        const map = {
            PENDING: this.t("pending"),
            IN_PROGRESS: this.t("in_progress"),
            RESOLVED: this.t("resolved"),
            REJECTED: this.t("rejected")
        };
        const label = map[status] || status;
        return `<span class="badge-status status-${this.esc(status)}">${this.esc(label)}</span>`;
    },
    formatDate(iso) {
        if (!iso) return "-";
        const d = new Date(iso);
        if (Number.isNaN(d.getTime())) return iso;
        return d.toLocaleDateString(this.getLang() === "te" ? "te-IN" : "en-IN", {
            year: "numeric",
            month: "short",
            day: "numeric"
        });
    },
    formatDateTime(iso) {
        if (!iso) return "-";
        const d = new Date(iso);
        if (Number.isNaN(d.getTime())) return iso;
        return d.toLocaleString(this.getLang() === "te" ? "te-IN" : "en-IN", {
            year: "numeric",
            month: "short",
            day: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });
    },
    showToast(message, type = "success") {
        let container = document.getElementById("svms-toast-container");
        if (!container) {
            container = document.createElement("div");
            container.id = "svms-toast-container";
            container.className = "toast-container position-fixed bottom-0 end-0 p-3";
            container.style.zIndex = "1080";
            document.body.appendChild(container);
        }
        const bg = type === "danger" ? "bg-danger" : type === "warning" ? "bg-warning text-dark" : "bg-success";
        const toastEl = document.createElement("div");
        toastEl.className = `toast align-items-center text-white ${bg} border-0`;
        toastEl.role = "alert";
        toastEl.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${this.esc(message)}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>`;
        container.appendChild(toastEl);
        if (window.bootstrap && window.bootstrap.Toast) {
            const t = new bootstrap.Toast(toastEl, { delay: 3500 });
            t.show();
            toastEl.addEventListener("hidden.bs.toast", () => toastEl.remove());
        } else {
            setTimeout(() => toastEl.remove(), 3500);
        }
    },
    renderNavbar() {
        const navHost = document.getElementById("svms-navbar");
        if (!navHost) return;
        const user = this.getUser();
        const lang = this.getLang();
        const path = window.location.pathname;
        const dashHref = user && user.role === "ADMIN" ? "/admin-dashboard.html" : "/citizen-dashboard.html";
        const isActive = (p) => (path === p || (p === "/index.html" && path === "/")) ? "active fw-semibold" : "";

        navHost.innerHTML = `
        <nav class="navbar navbar-expand-lg navbar-dark navbar-svms sticky-top">
            <div class="container">
                <a class="navbar-brand d-flex align-items-center gap-2" href="/index.html">
                    <i class="bi bi-tree-fill text-warning"></i>
                    <span>${this.esc(this.t("brand"))}</span>
                </a>
                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#svmsNav">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="collapse navbar-collapse" id="svmsNav">
                    <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                        <li class="nav-item"><a class="nav-link ${isActive("/index.html")}" href="/index.html">${this.esc(this.t("nav_home"))}</a></li>
                        <li class="nav-item"><a class="nav-link ${isActive("/complaints.html")}" href="/complaints.html">${this.esc(this.t("nav_complaints"))}</a></li>
                        <li class="nav-item"><a class="nav-link ${isActive("/schemes.html")}" href="/schemes.html">${this.esc(this.t("nav_schemes"))}</a></li>
                        <li class="nav-item"><a class="nav-link ${isActive("/announcements.html")}" href="/announcements.html">${this.esc(this.t("nav_announcements"))}</a></li>
                        ${user ? `<li class="nav-item"><a class="nav-link ${isActive(dashHref)}" href="${dashHref}">${this.esc(this.t("nav_dashboard"))}</a></li>` : ""}
                    </ul>
                    <div class="d-flex align-items-center gap-2 flex-wrap">
                        <button type="button" class="btn btn-sm lang-toggle" id="svms-lang-btn" title="Switch Language">
                            <i class="bi bi-translate me-1"></i>${lang === "en" ? "తెలుగు" : "English"}
                        </button>
                        ${user ? `
                            <span class="text-white-50 small d-none d-md-inline">
                                <i class="bi bi-person-circle me-1"></i>${this.esc(user.name)} (${this.esc(user.role)})
                            </span>
                            <button type="button" class="btn btn-sm btn-outline-light" id="svms-logout-btn">
                                <i class="bi bi-box-arrow-right me-1"></i>${this.esc(this.t("nav_logout"))}
                            </button>
                        ` : `
                            <a class="btn btn-sm btn-outline-light" href="/login.html">${this.esc(this.t("nav_login"))}</a>
                            <a class="btn btn-sm btn-warning fw-semibold text-dark" href="/register.html">${this.esc(this.t("nav_register"))}</a>
                        `}
                    </div>
                </div>
            </div>
        </nav>`;

        document.getElementById("svms-lang-btn")?.addEventListener("click", () => {
            this.setLang(lang === "en" ? "te" : "en");
            window.dispatchEvent(new Event("svms:langchange"));
        });
        document.getElementById("svms-logout-btn")?.addEventListener("click", () => this.logout());
    },
    renderFooter() {
        const footerHost = document.getElementById("svms-footer");
        if (!footerHost) return;
        footerHost.innerHTML = `
        <footer class="footer-svms py-4 mt-5">
            <div class="container d-flex flex-column flex-md-row justify-content-between align-items-center gap-2">
                <div>
                    <strong class="text-white"><i class="bi bi-tree-fill text-warning me-1"></i>Smart Village Management System (SVMS)</strong>
                    <div class="small text-white-50">Digital Gram Panchayat Portal — Community Service Project (CSP)</div>
                </div>
                <div class="small text-white-50">
                    Spring Boot &bull; MySQL &bull; Bootstrap 5 &bull; English / తెలుగు
                </div>
            </div>
        </footer>`;
    }
};

document.addEventListener("DOMContentLoaded", () => {
    SVMS.renderNavbar();
    SVMS.renderFooter();
    SVMS.applyTranslations();
});
