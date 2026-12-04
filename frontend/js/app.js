// Public website behaviour: navigation, student carousel, site links, "How I Studied", forms.
(function () {
  const { esc, safeUrl, paragraphs, api } = window.Util;

  document.getElementById("year").textContent = new Date().getFullYear();

  // ---------- navigation ----------
  const navLinks = Array.from(document.querySelectorAll(".site-nav .nav-link"));
  const navCollapse = document.getElementById("mainNav");
  navLinks.forEach((a) => a.addEventListener("click", () => {
    if (navCollapse.classList.contains("show")) bootstrap.Collapse.getOrCreateInstance(navCollapse).hide();
  }));
  const sections = navLinks.map((a) => document.querySelector(a.getAttribute("href"))).filter(Boolean);
  function markActive() {
    const y = window.scrollY + 120;
    let current = sections[0];
    sections.forEach((s) => { if (s.offsetTop <= y) current = s; });
    navLinks.forEach((a) => a.classList.toggle("active", a.getAttribute("href") === "#" + current.id));
  }
  window.addEventListener("scroll", markActive, { passive: true });
  markActive();

  // ---------- feedback iframe loading message ----------
  const frame = document.getElementById("feedbackFrame");
  const loading = document.getElementById("formLoading");
  frame.addEventListener("load", () => { loading.style.display = "none"; });
  setTimeout(() => { loading.querySelector("p").innerHTML =
    'Still loading... If the form does not appear, use the <strong>Open Form Separately</strong> button below.'; }, 8000);

  // ---------- helper for error + retry boxes ----------
  function errorBox(target, message, retry) {
    target.innerHTML = '<div class="state-box card-soft"><i class="bi bi-wifi-off fs-2"></i><p class="mt-2">' +
      esc(message) + '</p><button class="btn btn-outline-navy btn-sm" type="button">Try again</button></div>';
    target.querySelector("button").addEventListener("click", retry);
  }

  // ---------- site links (Meet, Instagram, WhatsApp) from the database ----------
  async function loadSiteLinks() {
    try {
      const links = await api("/api/site-links");
      const map = {};
      links.forEach((l) => { map[l.linkKey] = l.url; });
      document.querySelectorAll("[data-link]").forEach((el) => {
        const url = map[el.dataset.link];
        if (url) { el.href = safeUrl(url); el.classList.remove("d-none"); }
        else { el.classList.add("d-none"); }   // admin deactivated or removed this link
      });
    } catch (e) { /* keep the original links already written in the HTML */ }
  }

  // ---------- student carousel ----------
  async function loadStudents() {
    const wrap = document.getElementById("studentCarouselWrap");
    try {
      const students = await api("/api/students");
      if (!students.length) { wrap.innerHTML = '<div class="state-box card-soft">No student profiles yet.</div>'; return; }
      const many = students.length > 1;
      const slides = students.map((s, i) => `
        <div class="carousel-item ${i === 0 ? "active" : ""}">
          <article class="student-slide card-soft">
            <img src="${esc(safeUrl(s.imageUrl))}" alt="${esc(s.name)}" ${i ? 'loading="lazy"' : ""} referrerpolicy="no-referrer">
            <div class="body">
              <h3>${esc(s.name)}</h3>
              ${s.achievement ? `<p class="meta">${esc(s.achievement)}</p>` : ""}
              ${s.college ? `<p class="mb-2"><i class="bi bi-mortarboard me-2"></i>${esc(s.college)}</p>` : ""}
              ${s.description ? `<p class="text-muted mb-0">${esc(s.description)}</p>` : ""}
            </div>
          </article>
        </div>`).join("");
      const dots = students.map((s, i) => `<button type="button" data-bs-target="#studentCarousel" data-bs-slide-to="${i}" ${i === 0 ? 'class="active" aria-current="true"' : ""} aria-label="Show ${esc(s.name)}"></button>`).join("");
      wrap.innerHTML = `
        <div id="studentCarousel" class="carousel slide" data-bs-ride="carousel" data-bs-interval="5000">
          ${many ? `<div class="carousel-indicators" style="position:static;margin:0 0 .8rem">${dots}</div>` : ""}
          <div class="carousel-inner">${slides}</div>
          ${many ? `<button class="carousel-control-prev" type="button" data-bs-target="#studentCarousel" data-bs-slide="prev"><span class="carousel-control-prev-icon" aria-hidden="true"></span><span class="visually-hidden">Previous</span></button>
          <button class="carousel-control-next" type="button" data-bs-target="#studentCarousel" data-bs-slide="next"><span class="carousel-control-next-icon" aria-hidden="true"></span><span class="visually-hidden">Next</span></button>` : ""}
        </div>`;
      if (many) bootstrap.Carousel.getOrCreateInstance("#studentCarousel", { interval: 5000, ride: "carousel" });
    } catch (e) { errorBox(wrap, e.message, loadStudents); }
  }

  // ---------- How I Studied ----------
  async function loadStudy() {
    const box = document.getElementById("studyContent");
    try {
      const items = await api("/api/study-content");
      if (!items.length) { box.innerHTML = '<div class="state-box card-soft">Content is coming soon.</div>'; return; }
      box.innerHTML = '<div class="accordion study-acc" id="studyAcc">' + items.map((s, i) => `
        <div class="accordion-item">
          <h3 class="accordion-header">
            <button class="accordion-button ${i ? "collapsed" : ""}" type="button" data-bs-toggle="collapse" data-bs-target="#sc${s.id}" aria-expanded="${i ? "false" : "true"}" aria-controls="sc${s.id}">${esc(s.sectionTitle)}</button>
          </h3>
          <div id="sc${s.id}" class="accordion-collapse collapse ${i ? "" : "show"}" data-bs-parent="#studyAcc">
            <div class="accordion-body">${paragraphs(s.content)}</div>
          </div>
        </div>`).join("") + "</div>";
    } catch (e) { errorBox(box, e.message, loadStudy); }
  }

  // ---------- forms ----------
  function wireForm(formId, statusId, endpoint, build, okText) {
    const form = document.getElementById(formId);
    const status = document.getElementById(statusId);
    form.addEventListener("submit", async (ev) => {
      ev.preventDefault();
      if (!form.reportValidity()) return;
      const btn = form.querySelector("button[type=submit]");
      btn.disabled = true; status.className = "ms-2 text-muted"; status.textContent = "Sending...";
      try {
        await api(endpoint, { method: "POST", body: build() });
        form.reset(); status.className = "ms-2 text-success"; status.textContent = okText;
      } catch (e) { status.className = "ms-2 text-danger"; status.textContent = e.message; }
      finally { btn.disabled = false; }
    });
  }
  const val = (id) => document.getElementById(id).value.trim();
  wireForm("contactForm", "cStatus", "/api/contact",
    () => ({ name: val("cName"), email: val("cEmail"), subject: val("cSubject"), message: val("cMessage") }),
    "Message sent. Thank you!");
  wireForm("quickFeedbackForm", "fbStatus", "/api/feedback",
    () => ({ studentName: val("fbName"), email: val("fbEmail") || null, message: val("fbMessage"),
             rating: val("fbRating") ? Number(val("fbRating")) : null }),
    "Thank you for your feedback!");

  loadSiteLinks();
  loadStudents();
  loadStudy();
})();
