<<<<<<< HEAD
# Government School Guidance – Full-Stack Educational Website
**From Tamil Nadu Government School to IIIT Kottayam**
*"Your School Background Does Not Decide Your Future."*

A student-to-student guidance website with a Spring Boot REST API, a MySQL database and an admin dashboard.

| Part | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript, Bootstrap 5, Bootstrap Icons, Fetch API |
| Backend | Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Security, Validation, Maven |
| Database | MySQL 8, Flyway migrations |
| Hosting | Cloudflare Pages (frontend), Render (backend), any MySQL 8 host (database) |

---
## 1. Folder structure
```
government-school-guidance/
├── frontend/          index.html, admin.html, css/, js/ (config, util, app, resources, admin), assets/images/
├── backend/           pom.xml, Dockerfile, src/main/java/com/govschool/guidance/{controller,service,repository,entity,dto,security,config,exception}
│                      src/main/resources/application.properties, db/migration/V1__schema.sql, V2__seed_data.sql
├── database/          schema.sql, sample_data.sql  (same SQL as the Flyway files, for manual use)
├── render.yaml        Render blueprint for the backend
├── .env.example       every environment variable explained
└── README.md
```

## 2. Run it on your laptop (macOS)
You need Java 17, Maven and MySQL 8.
```bash
brew install openjdk@17 maven mysql
brew services start mysql
```
**Backend**
```bash
cd backend
export DB_USERNAME=root
export DB_PASSWORD='your_mysql_password'
export JWT_SECRET="$(openssl rand -base64 48)"
export ADMIN_USERNAME=admin
export ADMIN_PASSWORD='choose_a_strong_password'     # 10+ characters
mvn spring-boot:run
```
On first start Flyway creates the database `government_school_guidance`, all tables, and the seed data (every original link). The admin user is created from `ADMIN_USERNAME` / `ADMIN_PASSWORD` and stored as a BCrypt hash.
Check: open http://localhost:8080/actuator/health → `{"status":"UP"}` and http://localhost:8080/api/resources.

**Frontend** (new terminal)
```bash
cd frontend
python3 -m http.server 5500
```
Open http://localhost:5500 (site) and http://localhost:5500/admin.html (admin).
`frontend/js/config.js` already points to `http://localhost:8080`.

> Do not open `index.html` by double-clicking. Use a local server so the browser allows API calls (CORS allows `localhost:5500`).

> Lombok is used in the entities. In VS Code, install the "Extension Pack for Java". Maven builds work without any plugin.

## 3. Database
Flyway runs `V1__schema.sql` and `V2__seed_data.sql` automatically. Use `database/schema.sql` and `database/sample_data.sql` only if you want to run the SQL by hand (do not do both on the same database).

Tables: `students`, `resources`, `study_content`, `feedback`, `contact_messages`, `admin_users` (as requested) plus:
- **`resource_subjects`**: links a resource to one or more subjects with a foreign key. *4G Silver Academy Tamil* is stored once and linked to Mathematics, Physics and Chemistry, so there is no duplicate row. This replaces a single `subject` column on `resources`.
- **`site_links`**: the Google Meet, personal Instagram and WhatsApp links, so you can change or hide them from the admin dashboard.

## 4. Admin dashboard
Open `/admin.html` and log in. You can:
- add, edit, delete **student profiles**
- add, edit, delete **resources** (entrance PDFs, apps, YouTube channels, Instagram pages, other) and switch them **Active / Hidden**
- edit all 13 **How I Studied** sections (the text is placeholder text for you to replace; nothing personal was invented)
- change the **Google Meet / Instagram / WhatsApp** links
- read and delete **feedback** and **contact enquiries**

There is no public admin registration. Login is limited to 5 failed attempts per 15 minutes per username.
To change the admin password: set `ADMIN_USERNAME`, the new `ADMIN_PASSWORD` and `ADMIN_RESET=true`, restart once, then remove `ADMIN_RESET`.

## 5. API
All responses use `{ "success": true/false, "message": "...", "data": ... }`.

| Method | Path | Access |
|---|---|---|
| GET | `/api/students`, `/api/students/{id}` | public |
| POST/PUT/DELETE | `/api/admin/students[/{id}]` | admin |
| GET | `/api/resources`, `/api/resources/category/{category}`, `/api/resources/subject/{subject}` | public (active only) |
| GET | `/api/admin/resources` | admin (all) |
| POST/PUT/DELETE | `/api/admin/resources[/{id}]` | admin |
| GET | `/api/study-content`, `/api/study-content/{id}` | public (active only) |
| GET/POST | `/api/admin/study-content` | admin |
| PUT | `/api/admin/study-content/{id}` | admin |
| GET | `/api/site-links` | public |
| GET/POST/PUT | `/api/admin/site-links[/{id}]` | admin |
| POST | `/api/feedback`, `/api/contact` | public |
| GET / DELETE | `/api/admin/feedback[/{id}]`, `/api/admin/contact[/{id}]` | admin |
| POST | `/api/admin/login` | public → returns a JWT |
| GET | `/api/admin/dashboard` | admin |
| GET | `/actuator/health` | public (Render health check) |

Categories: `ENTRANCE_PDF, APP, YOUTUBE, INSTAGRAM, OTHER`. Subjects: `MATHEMATICS, PHYSICS, CHEMISTRY, GENERAL`.

Quick test with curl:
```bash
curl http://localhost:8080/api/resources/subject/physics
TOKEN=$(curl -s -X POST localhost:8080/api/admin/login -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"YOUR_PASSWORD"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["data"]["token"])')
curl -H "Authorization: Bearer $TOKEN" localhost:8080/api/admin/dashboard
```

## 6. Deploy
Push the whole project to a GitHub repository first. Never commit a real `.env`.

**A. Database (MySQL 8 host).** Create a MySQL 8 database with any provider (for example Aiven, TiDB Cloud or Railway; check each provider's current free-tier rules). Note the host, port, user, password. Your JDBC URL looks like:
`jdbc:mysql://HOST:PORT/DATABASE?sslMode=REQUIRED`
(Flyway will create the tables on the first backend start.)

**B. Backend on Render.**
1. Render → New → Blueprint (uses `render.yaml`) or New → Web Service with: *Runtime* **Docker**, *Root Directory* `backend`, *Health Check Path* `/actuator/health`.
2. Environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (32+ random characters), `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `CORS_ALLOWED_ORIGINS` (your Cloudflare URL, e.g. `https://your-project.pages.dev`, no trailing slash).
3. Deploy. Open `https://YOUR-SERVICE.onrender.com/actuator/health`.
Free Render services sleep when idle, so the first request can take about a minute.

**C. Frontend on Cloudflare Pages.**
1. Pages → Create project → connect the GitHub repo.
2. *Build command:* `echo "window.APP_CONFIG = { API_BASE_URL: '$API_BASE_URL' };" > frontend/js/config.js`
3. *Build output directory:* `frontend`
4. *Environment variable:* `API_BASE_URL` = `https://YOUR-SERVICE.onrender.com`
5. Deploy, then add the Pages URL to `CORS_ALLOWED_ORIGINS` on Render (and redeploy the backend).

## 7. Preservation checklist (all 14 original links/images)
| # | Item | Where it lives |
|---|---|---|
| 1-3 | Three student photos (Arul Jeeva, Sharithkumar, Thrupathi) | `students` table; Arul Jeeva's photo is also in the hero |
| 4 | Google Meet link | `site_links` + HTML default |
| 5 | CBSE Entrance Exams guide PDF | `resources` |
| 6 | Malar Keni App | `resources` |
| 7 | 4G Silver Academy Tamil (Maths, Physics, Chemistry) | `resources` + 3 rows in `resource_subjects` |
| 8 | Mathematics Kala | `resources` |
| 9 | MurugaMP | `resources` |
| 10 | CHEMISTRYTEACHu | `resources` |
| 11 | JEE Mains Instagram | `resources` |
| 12 | Personal Instagram | `site_links` + HTML default |
| 13 | WhatsApp community | `site_links` + HTML default |
| 14 | Original Google Form (embedded, not replaced) | `index.html` (works without the backend) |

The three original notes are in the Study Resources section. If the backend is down, the Meet, Instagram and WhatsApp buttons and the Google Form still work from the HTML defaults. Everything else shows a clear error with a "Try again" button (no fake data).

## 8. Testing checklist
Tick these after running locally and again after deploying.
- [ ] 1-3 Student photos load, the carousel slides and the arrows/dots work (About Me section)
- [ ] 4 About Me hero shows photo, name, JEE Main 2025, IIIT Kottayam
- [ ] 5 JOIN GOOGLE MEET opens in a new tab
- [ ] 6 Feedback form loads in the iframe and "Open Form Separately" works
- [ ] 7 Personal Instagram and WhatsApp buttons open correctly
- [ ] 8-12 CBSE PDF, Malar Keni, all Maths / Physics / Chemistry channels, JEE Instagram open
- [ ] 13 How I Studied shows 13 sections you can open
- [ ] 14 `/api/resources` returns data; `/actuator/health` is UP
- [ ] 15 Admin login works; wrong password is rejected
- [ ] 16 In admin: add, edit, hide and delete a test resource, and see it change on the site
- [ ] 17 Edit a How I Studied section and see it on the site
- [ ] 18 Send a contact message and a quick feedback note, then read them in admin
- [ ] 19 Check on a phone-width screen (browser dev tools) and on desktop
- [ ] 20 `mvn test` passes (JWT unit tests)

## 9. Security notes
BCrypt (strength 12) password hashing · stateless JWT login (token kept in `sessionStorage`, sent in the `Authorization` header) · every `/api/admin/**` route needs the ADMIN role · request validation on all inputs · SQL injection protection through JPA parameter binding · CORS limited to `CORS_ALLOWED_ORIGINS` · all secrets from environment variables · database text is HTML-escaped before display · external links use `rel="noopener noreferrer"` · only `http(s)` links are accepted.
Login attempt counting is kept in memory, so it resets when the backend restarts or sleeps.

## 10. Things to know
- **How I Studied**, student descriptions for Sharithkumar and Thrupathi, and their college/achievement are left blank or as placeholders. Fill them in from the admin dashboard. No marks, rank, school name or routine was invented.
- The college section describes the *general* JEE Main pathway only and tells students to check official sites.
- The "Prefer a short note?" form under the Google Form is an extra. It saves to your database so "View feedback" has data. The Google Form itself is untouched.
- Bootstrap is loaded from the jsDelivr CDN, fonts from Google Fonts.
=======
# government-school-guidance---web

web link:
   https://government-school-guidance---web.pages.dev
>>>>>>> 2ef547ee13086c24411752d39448d93e6b91372e
