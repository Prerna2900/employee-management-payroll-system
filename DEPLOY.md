# Deploying PayrollPro

This project has three parts:

| Part | Hosted on |
| --- | --- |
| Angular frontend | **Netlify** (static site) |
| Spring Boot backend | **Railway** (Docker) — Render/Fly.io/Koyeb also work |
| MySQL database | **Railway MySQL** (or Aiven / TiDB Cloud) |

Netlify **cannot** run the Java backend or MySQL. Only the Angular build can be
deployed there. The Netlify site will proxy `/api/*` calls to the Railway backend,
so the frontend code needs no changes.

Deploy order: **backend + database first**, then **frontend**, then update CORS.

---

## 0. Push the project to GitHub

Netlify and Railway both deploy from a Git repository.

```powershell
cd "C:\Users\HP\Documents\Default Project"
git init
git add .
git commit -m "PayrollPro full-stack payroll app"
git branch -M main
git remote add origin https://github.com/<YOUR-USERNAME>/payrollpro.git
git push -u origin main
```

> `frontend/node_modules`, `target` and `dist` are ignored by the existing
> `.gitignore` files, so the repository stays small.

---

## 1. Backend + MySQL on Railway

### 1.1 Create the project

1. Go to <https://railway.app> and sign in with GitHub.
2. **New Project → Deploy from GitHub repo** → choose your repository.
3. Railway detects the `Dockerfile` and starts building the backend.

### 1.2 Add MySQL

1. In the same project click **+ New → Database → MySQL**.
2. Wait until the MySQL service is **Active**.

### 1.3 Configure backend variables

Open the backend service → **Variables** → add:

| Variable | Value |
| --- | --- |
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `CORS_ORIGINS` | `https://YOUR-SITE.netlify.app` (add the real URL in step 3) |
| `DEMO_DATA_ENABLED` | `true` |
| `JPA_DDL_AUTO` | `update` |

`PORT` is injected by Railway; `application.properties` already uses `${PORT:8080}`.

> If your MySQL service is not named `MySQL`, use its actual name inside
> `${{...}}`, for example `${{mysql-production.MYSQLHOST}}`.

### 1.4 Get the public backend URL

1. Backend service → **Settings → Networking → Generate Domain**.
2. Copy the URL, e.g. `https://payrollpro-api-production.up.railway.app`.
3. Open this in a browser to verify:

```
https://YOUR-BACKEND.up.railway.app/api/dashboard/summary
```

You should see JSON with `totalEmployees`, `activeEmployees`, etc.
On the first start Hibernate creates the tables and the demo seeder inserts data
(this can take 30–60 seconds).

---

## 2. Frontend on Netlify

### 2.1 Point the API proxy at your backend

Edit `netlify.toml` in the project root and replace the placeholder:

```toml
[[redirects]]
  from = "/api/*"
  to = "https://YOUR-BACKEND.up.railway.app/api/:splat"
  status = 200
  force = true
```

Commit and push:

```powershell
git add netlify.toml
git commit -m "Point Netlify API proxy at Railway backend"
git push
```

### 2.2 Create the Netlify site

1. Go to <https://app.netlify.com> → **Add new site → Import an existing project**.
2. Choose **GitHub** and select your repository.
3. Netlify reads `netlify.toml`, which already sets:
   - **Base directory:** `frontend`
   - **Build command:** `npm run build`
   - **Publish directory:** `dist/frontend/browser`
   - **Node version:** 24
4. Click **Deploy site** and wait for the build to finish.
5. Copy the site URL, e.g. `https://payrollpro-abc123.netlify.app`.

### 2.3 Allow the Netlify origin in the backend

Back in Railway → backend service → **Variables**, set:

```
CORS_ORIGINS = https://payrollpro-abc123.netlify.app
```

(You can also keep several comma-separated origins:
`https://payrollpro-abc123.netlify.app,http://localhost:4200`.)

Railway redeploys automatically. Wait for it to be live.

---

## 3. Verify the deployment

Open your Netlify URL and check:

- [ ] Dashboard loads with cards and charts
- [ ] Employees list loads and search works
- [ ] Payroll page shows records
- [ ] Payslips → View → **Download PDF** works
- [ ] Reports → charts and **Export CSV** work
- [ ] Settings loads and saves

If the UI loads but all API calls fail, check `netlify.toml` proxy URL and the
`/api/dashboard/summary` backend URL first.

---

## Troubleshooting

**Netlify build fails with a Node version error**
`netlify.toml` sets `NODE_VERSION = "24"`. If your plan pins a different version,
change it to `"22"` (Angular 21 requires Node 20.19+, 22.12+ or 24+).

**502 / 503 from the backend**
The service may still be starting or crashed. Open Railway → backend → **Logs**.
A cold start can take up to a minute.

**`Communications link failure` / DB errors**
- Make sure the MySQL service is running and the variable names match.
- If the backend runs outside Railway, enable **TCP Proxy** on MySQL and use the
  proxy host/port instead of the internal ones.

**CORS error in the browser console**
`CORS_ORIGINS` must exactly match the Netlify URL, including `https://` and no
trailing slash. Redeploy the backend after changing it.

**PDF download works but the filename is missing**
The backend already exposes `Content-Disposition`; through the Netlify proxy the
response is same-origin, so this works. If you bypass the proxy and call the
backend directly, keep `CORS_ORIGINS` correct.

**Tables are empty**
Set `DEMO_DATA_ENABLED=true` and restart the backend. Seeding only runs when the
`employees` table is empty. For a clean production database set it to `false`.

**Railway free/trial limits**
Railway gives limited monthly usage/credits. Render's free web service sleeps
after inactivity, so the first request after idle can take ~30 seconds.

---

## Alternative: one service, no Netlify

If you prefer a single URL, deploy only the backend and let Spring Boot serve the
Angular build:

1. Build the frontend: `cd frontend && npm run build`
2. Copy `frontend/dist/frontend/browser/*` into `src/main/resources/static/`
3. Add a small SPA fallback controller (forward non-API routes to `index.html`)
4. Deploy the Dockerfile with MySQL as above.

Then `https://YOUR-BACKEND.up.railway.app` serves both the UI and `/api`.
No Netlify and no CORS configuration needed.

---

## Security notes for a real deployment

- Change the demo database password; do not commit secrets.
- Set `DEMO_DATA_ENABLED=false` for a production database.
- `JPA_DDL_AUTO=update` is convenient for demos. For production, use a migration
  tool (Flyway/Liquibase) and `validate`.
- The app has no authentication by design. Add login before exposing real payroll
  data to the internet.
- The tax calculation is a demo estimate, not legal/tax advice.
