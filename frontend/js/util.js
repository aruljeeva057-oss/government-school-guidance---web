// Shared helpers used by the public site and the admin dashboard.
(function () {
  const BASE = ((window.APP_CONFIG && window.APP_CONFIG.API_BASE_URL) || "").replace(/\/+$/, "");

  class ApiError extends Error {
    constructor(message, status, details) { super(message); this.status = status; this.details = details; }
  }

  // Escape text before putting it into HTML (stops XSS from database content).
  function esc(value) {
    return String(value == null ? "" : value).replace(/[&<>"']/g, (c) => (
      { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]
    ));
  }

  // Only allow http(s) links.
  function safeUrl(url) {
    try {
      const u = new URL(url);
      return (u.protocol === "https:" || u.protocol === "http:") ? url : "#";
    } catch (e) { return "#"; }
  }

  // Plain text with blank lines -> paragraphs.
  function paragraphs(text) {
    return String(text == null ? "" : text).split(/\n{2,}/)
      .map((p) => "<p>" + esc(p.trim()).replace(/\n/g, "<br>") + "</p>").join("");
  }

  async function api(path, opts) {
    const { method = "GET", body, token } = opts || {};
    const headers = { Accept: "application/json" };
    if (body !== undefined) headers["Content-Type"] = "application/json";
    if (token) headers.Authorization = "Bearer " + token;
    let res;
    try {
      res = await fetch(BASE + path, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined });
    } catch (e) {
      throw new ApiError("Cannot reach the server. Check your internet connection and try again.", 0);
    }
    let json = null;
    try { json = await res.json(); } catch (e) { /* empty body */ }
    if (!res.ok || (json && json.success === false)) {
      const first = json && json.data && typeof json.data === "object" ? Object.values(json.data)[0] : null;
      const msg = (json && json.message) ? json.message + (first ? ": " + first : "") : "Request failed (" + res.status + ")";
      throw new ApiError(msg, res.status, json && json.data);
    }
    return json ? json.data : null;
  }

  window.Util = { esc, safeUrl, paragraphs, api, ApiError };
})();
