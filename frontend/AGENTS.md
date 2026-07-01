# Demo3 Coursework Skeleton — Multi-modal Customer Service

This is the student coursework (`cw`) version of the week-18 demo for the Mobile Internet Software Comprehensive Practice course.

## What to implement

1. **Basic AI configuration** — `AiConfigService` and the admin AI Settings panel.
2. **Chat customer service** — SSE streaming chat in `AiServiceImpl.chatStream` and `Chat.vue`.
3. **One enhancement** (choose one):
   - A. Tool calling + RAG (`EmbeddingService`, `RagService`, tool loop in `AiServiceImpl`).
   - B. Text-to-image + vision (`VisionService.analyze`, `AiServiceImpl.generateImage`, image upload in `Chat.vue`).
   - C. ASR + intent (`AsrService.transcribe`, voice upload in `Chat.vue`).

## Project structure

- `backend/` — Spring Boot 3 + MyBatis-Plus, database `demo3`.
- `frontend/` — Vue 3 + Vite + Pinia + Vant/Element Plus.
- `shop.sql` — initialize the `demo3` database.

## Running

1. Import `shop.sql` into MySQL as `demo3`.
2. Start backend: `cd backend && mvn spring-boot:run`.
3. Start frontend: `cd frontend && npm install && npm run dev`.

## Checkpoint logger

This project includes a silent checkpoint-logger skill under `backend/.agents/skills/checkpoint-logger/` and `frontend/.agents/skills/checkpoint-logger/`. The AI assistant should invoke it for checkpoint-related tasks; see `CLAUDE.md`.
