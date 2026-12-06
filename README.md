# Pagewise

Pagewise is a PDF question-answering app with a React frontend and a Spring Boot
backend. Sign in with Google, create conversations, upload a PDF to a conversation,
and ask questions grounded in that document.

## Project layout

```text
frontend/
└── src/
    ├── app/                 # App shell and composition
    ├── components/          # Shared UI
    ├── features/
    │   ├── auth/            # Sign-in UI
    │   └── chat/            # Chat UI, state, and interactions
    ├── services/            # HTTP/API clients
    ├── styles/              # Global styles
    ├── utils/               # Shared helpers
    └── main.jsx             # React entry point

backend/src/main/java/final_year/com/rag_project/
├── config/                  # Spring configuration
├── controller/              # REST endpoints
├── dto/                      # API request and response types
├── repository/               # PostgreSQL persistence
├── service/                  # Application and RAG logic
└── RagProjectApplication.java
```

The backend tests mirror the `controller/` and `service/` packages.

## Requirements

- Node.js 20.19+ (or 22.12+) and npm
- Java 21
- PostgreSQL with the pgvector extension
- Ollama with `llama3.2` and `nomic-embed-text` available
- Google OAuth credentials

## Configure the backend

Set these environment variables before starting the backend:

| Variable | Default | Description |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/ragdb` | PostgreSQL JDBC URL |
| `DATABASE_USERNAME` | `raguser` | Database user |
| `DATABASE_PASSWORD` | `ragpass` | Database password |
| `GOOGLE_CLIENT_ID` | — | Google OAuth client ID from a Web application credential |
| `GOOGLE_CLIENT_SECRET` | — | Google OAuth client secret |
| `GOOGLE_REDIRECT_URI` | `http://localhost:5173/login/oauth2/code/google` | OAuth callback; register this exact URI with Google |

In Google Cloud Console, open **APIs & Services → Credentials**, create or select an
OAuth client whose type is **Web application**, and add the callback above under
**Authorized redirect URIs**. For local development, open the app at
`http://localhost:5173` (not `http://127.0.0.1:5173`); Google treats those hosts as
different redirect URIs. The Vite development proxy forwards the callback to Spring
Boot.

Set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` from that OAuth client in the
environment where the backend runs. Never commit the client secret. For a deployed
app, set `GOOGLE_REDIRECT_URI` to its public callback URL and register that exact
URL in Google Cloud Console.

The backend uses `http://localhost:11434` for Ollama. PostgreSQL must have the
pgvector extension available; the Spring AI vector-store starter initializes its
schema at startup.

## Run locally

1. Start PostgreSQL and Ollama, then set the backend environment variables above.
2. In `backend/`, run `.\mvnw.cmd spring-boot:run` (or `mvn spring-boot:run`).
3. In `frontend/`, run `npm install` once, then `npm run dev`.
4. Open the Vite URL shown in the terminal, usually `http://localhost:5173`.

## Build for deployment

From `frontend/`, run `npm install` and `npm run build`. Vite writes the compiled
React app into `backend/src/main/resources/static/`. Then package the backend from
`backend/` with `.\mvnw.cmd package`; the resulting Spring Boot JAR serves the UI
and API from the same origin. Configure the production database, Ollama endpoint,
and Google OAuth credentials through environment variables.

## API

- `GET /api/me` — current signed-in user
- `GET /api/chats` and `POST /api/chats` — list and create conversations
- `GET /api/chats/{chatId}/messages` — load conversation history
- `POST /api/upload` — multipart fields `file` and `chatId`
- `POST /api/ask` — JSON fields `chatId` and `question`
