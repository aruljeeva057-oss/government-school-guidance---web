// Admin dashboard. The login token is kept in sessionStorage (cleared when the tab closes).
(function () {
  const { esc, api, ApiError } = window.Util;
  const KEY = "adminToken";
  const $ = (id) => document.getElementById(id);
  let token = null;
  try { token = sessionStorage.getItem(KEY); } catch (e) { /* storage blocked */ }

  const CATEGORIES = ["ENTRANCE_PDF", "APP", "YOUTUBE", "INSTAGRAM", "OTHER"];
  const TYPES = ["PDF", "APP", "YOUTUBE_CHANNEL", "INSTAGRAM", "LINK"];
  const SUBJECTS = ["MATHEMATICS", "PHYSICS", "CHEMISTRY", "GENERAL"];

  // Each editable table is described here. The same code draws the list, the form and the buttons.
  const ENTITIES = {
    students: {
      title: "Student profiles", icon: "bi-people", list: "/api/students", base: "/api/admin/students",
      columns: [["name", "Name"], ["achievement", "Achievement"], ["college", "College"], ["displayOrder", "Order"]],
      fields: [
        { k: "name", l: "Name", t: "text", req: 1 },
        { k: "college", l: "College", t: "text" },
        { k: "achievement", l: "Achievement", t: "text" },
        { k: "description", l: "Description", t: "textarea", rows: 3 },
        { k: "imageUrl", l: "Image URL (https://...)", t: "url", req: 1 },
        { k: "displayOrder", l: "Display order", t: "number" }
      ]
    },
    resources: {
      title: "Study resources", icon: "bi-collection", list: "/api/admin/resources", base: "/api/admin/resources", hasActive: true,
      columns: [["title", "Title"], ["category", "Category"], ["subjects", "Subjects"], ["resourceUrl", "Link"]],
      fields: [
        { k: "title", l: "Title", t: "text", req: 1 },
        { k: "description", l: "Description", t: "textarea", rows: 2 },
        { k: "category", l: "Category", t: "select", options: CATEGORIES, req: 1, hint: "Use YOUTUBE for channels, ENTRANCE_PDF for entrance exam PDFs, INSTAGRAM for Instagram pages, APP for apps." },
        { k: "resourceType", l: "Resource type", t: "select", options: TYPES, req: 1 },
        { k: "resourceUrl", l: "Link (https://...)", t: "url", req: 1 },
        { k: "subjects", l: "Subjects", t: "checks", options: SUBJECTS, hint: "A YouTube channel shown under several subjects: tick each subject." },
        { k: "active", l: "Active (visible on website)", t: "bool" }
      ]
    },
    studyContent: {
      title: "How I Studied", icon: "bi-journal-text", list: "/api/admin/study-content", base: "/api/admin/study-content", hasActive: true, noDelete: true,
      columns: [["displayOrder", "Order"], ["sectionTitle", "Section"]],
      fields: [
        { k: "sectionTitle", l: "Section title", t: "text", req: 1 },
        { k: "content", l: "Content (blank line = new paragraph)", t: "textarea", rows: 12, req: 1 },
        { k: "displayOrder", l: "Display order", t: "number" },
        { k: "active", l: "Active (visible on website)", t: "bool" }
      ]
    },
    siteLinks: {
      title: "Meet and social links", icon: "bi-link-45deg", list: "/api/admin/site-links", base: "/api/admin/site-links", hasActive: true, noDelete: true,
      columns: [["label", "Label"], ["linkKey", "Key"], ["url", "URL"]],
      fields: [
        { k: "linkKey", l: "Key (GOOGLE_MEET, INSTAGRAM_PERSONAL, WHATSAPP_COMMUNITY)", t: "text", req: 1, hint: "Capital letters, numbers and underscore only. Keep the existing keys so the website buttons keep working." },
        { k: "label", l: "Label", t: "text", req: 1 },
        { k: "url", l: "URL (https://...)", t: "url", req: 1 },
        { k: "active", l: "Active (visible on website)", t: "bool" }
      ]
    }
  };

  const READONLY = {
    feedback: { title: "Feedback", icon: "bi-chat-heart", list: "/api/admin/feedback", base: "/api/admin/feedback",
      columns: [["createdAt", "Date"], ["studentName", "Name"], ["email", "Email"], ["rating", "Rating"], ["message", "Message"]] },
    contact: { title: "Contact enquiries", icon: "bi-envelope", list: "/api/admin/contact", base: "/api/admin/contact",
      columns: [["createdAt", "Date"], ["name", "Name"], ["email", "Email"], ["subject", "Subject"], ["message", "Message"]] }
  };

  // ---------- helpers ----------
  function alertMsg(text, type) {
    $("alertBox").innerHTML = text ? `<div class="alert alert-${type || "success"} alert-dismissible" role="alert">${esc(text)}<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button></div>` : "";
  }
  function logout(message) {
    token = null;
    try { sessionStorage.removeItem(KEY); } catch (e) { /* ignore */ }
    $("appView").classList.add("d-none");
    $("loginView").classList.remove("d-none");
    $("loginError").textContent = message || "";
  }
  async function call(path, opts) {
    try { return await api(path, Object.assign({ token }, opts || {})); }
    catch (e) {
      if (e instanceof ApiError && (e.status === 401 || e.status === 403)) { logout("Your session ended. Please log in again."); }
      throw e;
    }
  }
  const fmtDate = (v) => v ? new Date(v + "Z").toLocaleString() : "";
  function cell(key, value) {
    if (key === "createdAt") return esc(fmtDate(value));
    if (Array.isArray(value)) return esc(value.join(", "));
    if (typeof value === "string" && /^https?:\/\//.test(value)) return `<a href="${esc(value)}" target="_blank" rel="noopener noreferrer">open link</a>`;
    return esc(value == null ? "" : value);
  }

  // ---------- login ----------
  $("loginForm").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    $("loginError").textContent = "";
    try {
      const res = await api("/api/admin/login", { method: "POST", body: { username: $("lUser").value.trim(), password: $("lPass").value } });
      token = res.token;
      try { sessionStorage.setItem(KEY, token); } catch (e) { /* ignore */ }
      $("lPass").value = "";
      start();
    } catch (e) { $("loginError").textContent = e.message; }
  });
  $("logoutBtn").addEventListener("click", () => logout("You have been logged out."));

  // ---------- navigation ----------
  const NAV = [["overview", "Overview", "bi-speedometer2"]]
    .concat(Object.entries(ENTITIES).map(([k, v]) => [k, v.title, v.icon]))
    .concat(Object.entries(READONLY).map(([k, v]) => [k, v.title, v.icon]));

  function start() {
    $("loginView").classList.add("d-none");
    $("appView").classList.remove("d-none");
    $("sideNav").innerHTML = NAV.map(([k, label, icon]) =>
      `<button class="nav-link btn btn-link" data-view="${k}" type="button"><i class="bi ${icon} me-2"></i>${esc(label)}</button>`).join("");
    $("sideNav").querySelectorAll("button").forEach((b) => b.addEventListener("click", () => show(b.dataset.view)));
    show("overview");
  }
  function show(view) {
    alertMsg("");
    $("sideNav").querySelectorAll("button").forEach((b) => b.classList.toggle("active", b.dataset.view === view));
    if (view === "overview") return overview();
    if (ENTITIES[view]) return crud(view);
    return readonly(view);
  }

  // ---------- overview ----------
  async function overview() {
    $("panel").innerHTML = '<div class="spinner-border text-primary"></div>';
    try {
      const s = await call("/api/admin/dashboard");
      const tiles = [["Students", s.students], ["Resources", s.resources], ["Active resources", s.activeResources],
        ["Study sections", s.studySections], ["Links", s.siteLinks], ["Feedback", s.feedback], ["Contact enquiries", s.contactMessages]];
      $("panel").innerHTML = '<h1 class="h3 mb-3">Dashboard</h1><div class="row g-3">' +
        tiles.map(([l, n]) => `<div class="col-6 col-md-4 col-xl-3"><div class="card-soft stat"><b>${n}</b>${esc(l)}</div></div>`).join("") + "</div>";
    } catch (e) { $("panel").innerHTML = ""; alertMsg(e.message, "danger"); }
  }

  // ---------- read-only lists (feedback, contact) ----------
  async function readonly(view) {
    const cfg = READONLY[view];
    $("panel").innerHTML = '<div class="spinner-border text-primary"></div>';
    try {
      const rows = await call(cfg.list);
      $("panel").innerHTML = `<h1 class="h3 mb-3">${esc(cfg.title)}</h1>` + (rows.length ? `
        <div class="table-responsive card-soft"><table class="table align-middle mb-0"><thead><tr>${cfg.columns.map((c) => `<th>${esc(c[1])}</th>`).join("")}<th></th></tr></thead><tbody>
        ${rows.map((r) => `<tr>${cfg.columns.map((c) => `<td class="wrap">${cell(c[0], r[c[0]])}</td>`).join("")}
          <td><button class="btn btn-sm btn-outline-danger" data-del="${r.id}" type="button" aria-label="Delete"><i class="bi bi-trash"></i></button></td></tr>`).join("")}
        </tbody></table></div>` : '<div class="card-soft state-box">Nothing here yet.</div>');
      $("panel").querySelectorAll("[data-del]").forEach((b) => b.addEventListener("click", async () => {
        if (!confirm("Delete this item permanently?")) return;
        try { await call(cfg.base + "/" + b.dataset.del, { method: "DELETE" }); alertMsg("Deleted."); readonly(view); }
        catch (e) { alertMsg(e.message, "danger"); }
      }));
    } catch (e) { $("panel").innerHTML = ""; alertMsg(e.message, "danger"); }
  }

  // ---------- add / edit / delete lists ----------
  let rowsCache = [];
  async function crud(view) {
    const cfg = ENTITIES[view];
    $("panel").innerHTML = '<div class="spinner-border text-primary"></div>';
    try {
      rowsCache = await call(cfg.list);
      $("panel").innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-3"><h1 class="h3 mb-0">${esc(cfg.title)}</h1>
          <button class="btn btn-purple" id="addBtn" type="button"><i class="bi bi-plus-lg me-1"></i>Add new</button></div>` + (rowsCache.length ? `
        <div class="table-responsive card-soft"><table class="table align-middle mb-0"><thead><tr>${cfg.columns.map((c) => `<th>${esc(c[1])}</th>`).join("")}${cfg.hasActive ? "<th>Status</th>" : ""}<th></th></tr></thead><tbody>
        ${rowsCache.map((r) => `<tr>${cfg.columns.map((c) => `<td class="wrap">${cell(c[0], r[c[0]])}</td>`).join("")}
          ${cfg.hasActive ? `<td><button class="btn btn-sm ${r.active ? "btn-success" : "btn-secondary"}" data-toggle="${r.id}" type="button" title="Click to ${r.active ? "deactivate" : "activate"}">${r.active ? "Active" : "Hidden"}</button></td>` : ""}
          <td class="text-nowrap"><button class="btn btn-sm btn-outline-navy" data-edit="${r.id}" type="button"><i class="bi bi-pencil"></i> Edit</button>
          ${cfg.noDelete ? "" : ` <button class="btn btn-sm btn-outline-danger" data-del="${r.id}" type="button" aria-label="Delete"><i class="bi bi-trash"></i></button>`}</td></tr>`).join("")}
        </tbody></table></div>` : '<div class="card-soft state-box">Nothing here yet. Click "Add new".</div>');

      $("addBtn").addEventListener("click", () => openForm(view, null));
      $("panel").querySelectorAll("[data-edit]").forEach((b) => b.addEventListener("click", () =>
        openForm(view, rowsCache.find((r) => String(r.id) === b.dataset.edit))));
      $("panel").querySelectorAll("[data-del]").forEach((b) => b.addEventListener("click", async () => {
        if (!confirm("Delete this item permanently?")) return;
        try { await call(cfg.base + "/" + b.dataset.del, { method: "DELETE" }); alertMsg("Deleted."); crud(view); }
        catch (e) { alertMsg(e.message, "danger"); }
      }));
      $("panel").querySelectorAll("[data-toggle]").forEach((b) => b.addEventListener("click", async () => {
        const item = rowsCache.find((r) => String(r.id) === b.dataset.toggle);
        const body = payloadFrom(cfg, item); body.active = !item.active;
        try { await call(cfg.base + "/" + item.id, { method: "PUT", body }); alertMsg(body.active ? "Activated." : "Deactivated."); crud(view); }
        catch (e) { alertMsg(e.message, "danger"); }
      }));
    } catch (e) { $("panel").innerHTML = ""; alertMsg(e.message, "danger"); }
  }

  function payloadFrom(cfg, item) {
    const o = {};
    cfg.fields.forEach((f) => { o[f.k] = item[f.k]; });
    return o;
  }

  // ---------- the add/edit form ----------
  const modal = new bootstrap.Modal($("editModal"));
  let editing = null;

  function fieldHtml(f, value) {
    const id = "f_" + f.k;
    const label = `<label class="form-label" for="${id}">${esc(f.l)}${f.req ? " *" : ""}</label>`;
    const hint = f.hint ? `<div class="form-text">${esc(f.hint)}</div>` : "";
    const v = value == null ? "" : value;
    if (f.t === "textarea") return `<div class="mb-3">${label}<textarea class="form-control" id="${id}" rows="${f.rows || 3}" ${f.req ? "required" : ""}>${esc(v)}</textarea>${hint}</div>`;
    if (f.t === "select") return `<div class="mb-3">${label}<select class="form-select" id="${id}" ${f.req ? "required" : ""}><option value="">Choose...</option>${f.options.map((o) => `<option ${o === v ? "selected" : ""}>${esc(o)}</option>`).join("")}</select>${hint}</div>`;
    if (f.t === "bool") return `<div class="form-check form-switch mb-3"><input class="form-check-input" type="checkbox" id="${id}" ${value === false ? "" : "checked"}><label class="form-check-label" for="${id}">${esc(f.l)}</label></div>`;
    if (f.t === "checks") return `<div class="mb-3"><div class="form-label">${esc(f.l)}</div>${f.options.map((o) =>
      `<div class="form-check form-check-inline"><input class="form-check-input" type="checkbox" id="${id}_${o}" value="${o}" ${(value || []).includes(o) ? "checked" : ""}><label class="form-check-label" for="${id}_${o}">${esc(o)}</label></div>`).join("")}${hint}</div>`;
    return `<div class="mb-3">${label}<input class="form-control" id="${id}" type="${f.t === "number" ? "number" : f.t === "url" ? "url" : "text"}" value="${esc(v)}" ${f.req ? "required" : ""}>${hint}</div>`;
  }

  function openForm(view, item) {
    const cfg = ENTITIES[view];
    editing = { view, id: item ? item.id : null };
    $("editTitle").textContent = (item ? "Edit: " : "Add: ") + cfg.title;
    $("editError").textContent = "";
    $("editBody").innerHTML = cfg.fields.map((f) => fieldHtml(f, item ? item[f.k] : (f.t === "bool" ? true : ""))).join("");
    modal.show();
  }

  $("editForm").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    if (!$("editForm").reportValidity()) return;
    const cfg = ENTITIES[editing.view];
    const body = {};
    cfg.fields.forEach((f) => {
      const el = $("f_" + f.k);
      if (f.t === "bool") body[f.k] = el.checked;
      else if (f.t === "checks") body[f.k] = f.options.filter((o) => $("f_" + f.k + "_" + o).checked);
      else if (f.t === "number") body[f.k] = el.value === "" ? null : Number(el.value);
      else body[f.k] = el.value.trim();
    });
    try {
      const path = editing.id ? cfg.base + "/" + editing.id : cfg.base;
      await call(path, { method: editing.id ? "PUT" : "POST", body });
      modal.hide();
      alertMsg(editing.id ? "Saved." : "Added.");
      crud(editing.view);
    } catch (e) { $("editError").textContent = e.message; }
  });

  // ---------- boot ----------
  if (token) start();
})();
