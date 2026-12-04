// Study Resources page: loads resources from the API and draws the cards.
(function () {
  const { esc, safeUrl, api } = window.Util;
  const SUBJECTS = [
    { key: "MATHEMATICS", label: "Mathematics", icon: "bi-calculator" },
    { key: "PHYSICS", label: "Physics", icon: "bi-lightning-charge" },
    { key: "CHEMISTRY", label: "Chemistry", icon: "bi-droplet-half" }
  ];
  const BUTTON_TEXT = { PDF: "Open PDF", APP: "Open App", YOUTUBE_CHANNEL: "Visit Channel", INSTAGRAM: "Open Instagram", LINK: "Open Resource" };
  const ICON = {
    PDF: ["bi-file-earmark-pdf", "pdf"], APP: ["bi-phone", "app"], YOUTUBE_CHANNEL: ["bi-youtube", "yt"],
    INSTAGRAM: ["bi-instagram", "ig"], LINK: ["bi-link-45deg", ""]
  };

  function linkButton(r, extra) {
    return `<a class="btn btn-purple ${extra || ""}" href="${esc(safeUrl(r.resourceUrl))}" target="_blank" rel="noopener noreferrer">${BUTTON_TEXT[r.resourceType] || "Open Resource"}</a>`;
  }

  function card(r) {
    const [icon, cls] = ICON[r.resourceType] || ICON.LINK;
    return `<div class="col-md-6 col-lg-4"><article class="card-soft res-card">
        <div class="res-icon ${cls}"><i class="bi ${icon}"></i></div>
        <h3>${esc(r.title)}</h3>
        <p>${esc(r.description || "")}</p>
        <div>${linkButton(r)}</div>
      </article></div>`;
  }

  function subjectCard(subject, channels) {
    const rows = channels.length ? channels.map((c) => `
        <div class="channel-row">
          <i class="bi bi-youtube" aria-hidden="true"></i>
          <span class="name">${esc(c.title)}</span>
          ${linkButton(c, "btn-sm")}
        </div>`).join("") : '<div class="channel-row text-muted">No channels added yet.</div>';
    return `<div class="col-lg-4"><div class="card-soft subject-card">
        <div class="subject-head"><i class="bi ${subject.icon}"></i>${subject.label}</div>${rows}</div></div>`;
  }

  function fill(id, html, emptyText) {
    document.getElementById(id).innerHTML = html || (emptyText ? `<div class="col-12"><div class="state-box">${emptyText}</div></div>` : "");
  }

  async function load() {
    const err = document.getElementById("resourcesError");
    err.classList.add("d-none");
    try {
      const all = await api("/api/resources");
      const by = (cat) => all.filter((r) => r.category === cat);

      fill("res-pdf", by("ENTRANCE_PDF").map(card).join(""), "No PDFs available right now.");
      fill("res-app", by("APP").map(card).join(""), "No apps available right now.");
      fill("res-instagram", by("INSTAGRAM").map(card).join(""), "No Instagram pages available right now.");

      // YouTube: one card per subject. A channel that teaches several subjects appears in each card.
      const yt = by("YOUTUBE");
      fill("res-youtube", SUBJECTS.map((s) => subjectCard(s, yt.filter((r) => (r.subjects || []).includes(s.key)))).join(""));

      const other = by("OTHER");
      document.getElementById("res-other-wrap").classList.toggle("d-none", other.length === 0);
      fill("res-other", other.map(card).join(""));
    } catch (e) {
      err.classList.remove("d-none");
      err.innerHTML = esc(e.message) + ' <button type="button" class="btn btn-sm btn-outline-navy ms-2" id="resRetry">Try again</button>';
      document.getElementById("resRetry").addEventListener("click", load);
      ["res-pdf", "res-app", "res-instagram", "res-youtube"].forEach((id) => fill(id, ""));
    }
  }
  load();
})();
