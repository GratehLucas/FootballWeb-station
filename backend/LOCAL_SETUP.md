# Local configuration

The application no longer contains usable database, mail, AI, or JWT secrets.
Set these environment variables in the shell/service that launches Spring Boot:

- `DB_PASSWORD`
- `MAIL_USERNAME` and `MAIL_PASSWORD`
- `ZHIPU_API_KEY`
- `JUHE_FOOTBALL_API_KEY` (match data synchronization)
- `JWT_SECRET` (at least 32 characters; use a cryptographically random value)
- `REDIS_HOST` (optional; defaults to `localhost`)

For example, in PowerShell (replace values locally; do not commit them):

```powershell
$env:DB_PASSWORD = '...'
$env:MAIL_USERNAME = '...'
$env:MAIL_PASSWORD = '...'
$env:ZHIPU_API_KEY = '...'
$env:JUHE_FOOTBALL_API_KEY = '...'
$env:JWT_SECRET = '...'
$env:REDIS_HOST = 'localhost'
mvn spring-boot:run
```

The Vite development proxy defaults to the previous backend host. Override it
when needed with `VITE_API_TARGET`, for example `http://localhost:8080`.

Previously exposed database, mail, and AI credentials must be rotated at their
respective providers. Changing `JWT_SECRET` invalidates all existing login
tokens, so users will need to sign in again.
