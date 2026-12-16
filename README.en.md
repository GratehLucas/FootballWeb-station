# Football Webstation

A football community platform with a Vue 3 frontend and Spring Boot backend.

## Structure

- `src/`, `public/`: Vue 3 + TypeScript + Vite frontend
- `backend/`: Spring Boot 3 and MyBatis backend

## Run locally

1. Install Node.js 22+ and pnpm. From the repository root run `pnpm install` and `pnpm dev`.
2. Configure the database, Redis, and required environment variables in `backend/`; see [`backend/LOCAL_SETUP.md`](backend/LOCAL_SETUP.md).
3. From `backend/`, run `mvn spring-boot:run`.
4. The Vite proxy defaults to `http://192.168.120.130:8080`; set `VITE_API_TARGET` to override it.

Never commit real secrets, user uploads, `node_modules`, `dist`, or `backend/target`.
