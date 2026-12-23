# GenAI Studio

GenAI Studio is a hands-on honors-level workbench for exploring text generation,
prompt design, document-aware Q&A, retrieval-augmented generation, evaluation,
responsible AI signals, and experiment journaling.

<img width="1668" height="862" alt="Screenshot 2026-12-23 at 4 17 46 PM" src="https://github.com/user-attachments/assets/81d29f96-6a3b-420f-8ccc-56ad8c0fbffb" />

<img width="1655" height="869" alt="Screenshot 2026-12-23 at 4 19 43 PM" src="https://github.com/user-attachments/assets/6476293c-838e-47d4-8058-1e5ec2a3b56d" />

<img width="1682" height="800" alt="Screenshot 2026-12-23 at 4 20 28 PM" src="https://github.com/user-attachments/assets/7c4fac58-6ed7-427f-8fa6-c56b951cb108" />

## Requirements

- Java 17
- Maven 3.8+
- Node.js 20.19+ (or 22.12+) and npm
- [Ollama](https://ollama.com/) for the default local model provider

Ollama is **free, local, and requires NO API key**. Start Ollama and download the
default model before using the AI actions:

```bash
ollama pull llama3.2
ollama serve
```

Ollama normally listens on `http://localhost:11434`.

## Run the backend

```bash
cd backend
mvn spring-boot:run
```

The REST API starts on <http://localhost:18080/api>. H2 is created automatically
as an in-memory development database; its console is at
<http://localhost:18080/h2-console> (JDBC URL: `jdbc:h2:mem:genaistudio`).
In-memory data is cleared when the backend stops.

## Run the frontend

In another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>. Vite proxies `/api` requests to port 18080.
If you change the backend's `PORT` environment variable, update the proxy
target in `frontend/vite.config.js` to match, then restart Vite.
`npm run build` creates a production bundle in `frontend/dist`.

## LLM provider

Ollama is the default. Change one setting in
`backend/src/main/resources/application.properties` to switch providers:

```properties
llm.provider=ollama
```

For the optional OpenAI-compatible provider, configure:

```properties
llm.provider=openai
```

Then set the key in the backend process environment; do not put real keys in
source files:

```bash
export OPENAI_API_KEY="your-key"
cd backend
mvn spring-boot:run
```

Provider endpoints and model names can be overridden with `OLLAMA_API_URL`,
`OLLAMA_API_MODEL`, `OPENAI_API_URL`, and `OPENAI_API_MODEL`.

## PostgreSQL

The default H2 profile needs no setup. To use PostgreSQL, supply the JDBC
connection settings as environment variables:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/genaistudio"
export SPRING_DATASOURCE_DRIVER="org.postgresql.Driver"
export SPRING_DATASOURCE_USERNAME="postgres"
export SPRING_DATASOURCE_PASSWORD="your-local-password"
```

Create the `genaistudio` database first. JPA creates/updates tables on startup.

## What to explore

- **Study studio:** steer text with a system role, tone, temperature, and output
  limit; upload source material; summarize it; ask document-grounded questions.
- **Evidence-first RAG:** text is split into overlapping chunks and ranked with
  keyword overlap. Retrieved passages are shown with the response. If no passage
  matches, the app does not ask the model to invent an answer.
- **Prompt lab:** compare up to three prompt variants launched concurrently.
- **Evaluation:** every generated response is recorded with its task, prompt,
  settings, output, latency, approximate token count, and optional reference
  word-overlap score. Word overlap is a simple reference-word recall metric,
  not a semantic-quality score. Token counts are estimates based on text length.
- **Responsible AI and journal:** inspect grounding evidence/confidence and save
  reflections. Export the evaluation history and reflections as Markdown.

## API overview

All routes use `/api`:

| Method | Route | Purpose |
| --- | --- | --- |
| `POST` | `/documents` | Save title and pasted material |
| `GET` | `/documents/{id}` | Read a saved document |
| `POST` | `/documents/summary/{id}` | Generate a summary and key points |
| `POST` / `GET` | `/chats/{id}` | Ask from full document context / read history |
| `POST` | `/rag/{id}` | Retrieve relevant chunks and answer from evidence |
| `POST` | `/generate` | Generate text with role/tone/temperature settings |
| `POST` | `/lab` | Run up to three prompt variants |
| `GET` | `/evaly` | List evaluation runs |
| `POST` / `GET` | `/journal` | Save / list reflections |

Requests are validated and provider failures are returned as API errors. The
development API has no authentication; do not expose it directly to the public
internet.

## Author
TULSI KAVATHIYA
