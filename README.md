# SQL Injection Lab (Java + HTML/CSS/JS)

This project helps you learn SQL injection practically in a safe local environment.

## What you will learn
1. How login bypass happens when SQL is built with string concatenation.
2. Why client-side input validation (like HTML email type) is not a security control.
3. Why weak server-side email checks are bypassable.
4. How to stop SQL injection using parameterized queries (`PreparedStatement`) + strict server-side validation.

## Tech stack
- Backend: Java 17, Spring Boot, JDBC, H2 (in-memory DB)
- Frontend: Plain HTML, CSS, JavaScript

## Run the project
```bash
mvn spring-boot:run
```
Then open:
- http://localhost:8080

## Deploy on Render (Web Service)
1. Push this repo to GitHub.
2. In Render, click **New +** -> **Web Service**.
3. Select your repo.
4. In **Language**, select **Docker**.
5. Keep **Root Directory** empty (unless your `Dockerfile` is in a subfolder).
6. Click **Deploy Web Service**.

### Alternative (Blueprint)
1. In Render, click **New +** -> **Blueprint**.
2. Select your repo (Render reads `render.yaml`).
3. Deploy.

### Important notes for this lab app
- The app uses in-memory H2 (`jdbc:h2:mem:...`), so all data resets on restart/redeploy.
- The container starts Spring Boot with Render's `PORT` value automatically.
- This project is intentionally vulnerable for learning; avoid public internet exposure unless access is restricted.

## Seed users
- `admin / admin123 / admin@lab.local`
- `alice / alice123 / alice@lab.local`
- `bob / bob123 / bob@lab.local`

## Step-by-step practice

### A) Username SQL injection (classic)
1. Username: `admin` Password: `admin123`
2. Click `Login (Vulnerable)` and verify success.
3. Username: `admin' -- ` Password: `wrong`
4. Click `Login (Vulnerable)` and observe bypass.
5. Click `Login (Safe)` with same payload and observe failure.

### B) Email validation bypass scenarios

#### Scenario 1: Client-side email validation can be bypassed
1. In Email, enter payload that is not a valid email format, for example: `admin' -- `
2. Click `Email Login (Client Check + Vulnerable API)`
3. UI blocks request due to browser validation.
4. Now click `Bypass Client Check (Vulnerable API)` with the same input.
5. Request is sent anyway, proving client checks alone are not security.

#### Scenario 2: Weak server-side email validation still vulnerable
1. Use payload that passes weak check (`@` and `.` only):
   - Email: `admin@lab.local' OR '1'='1' -- `
   - Password: `wrong`
2. Click `Email Login (Weak Validation + Vulnerable API)`
3. Observe success/bypass because SQL is still concatenated.

#### Scenario 3: Proper fix
1. Keep same payload from Scenario 2.
2. Click `Email Login (Safe)`.
3. Observe failure because strict validation + `PreparedStatement` block injection.

## Endpoint summary
- `/api/vuln/login` (username login, vulnerable)
- `/api/safe/login` (username login, safe)
- `/api/vuln/email/login` (email login, vulnerable, no server validation)
- `/api/vuln/email/login-weak-validation` (email login, weak server validation, still vulnerable)
- `/api/safe/email/login` (email login, strict validation + parameterized query)

## Key fix checklist for real apps
- Always use `PreparedStatement` / parameterized queries.
- Never build SQL by string concatenation with user input.
- Treat client-side validation as UX only.
- Use strict server-side validation.
- Use least-privilege DB accounts.
- Avoid leaking raw SQL/database errors to end users.

## Important note
Use this project only for legal local practice and defensive learning.
