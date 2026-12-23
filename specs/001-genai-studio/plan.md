# Implementation Plan — GenAI Studio

1. Establish Maven and Vite project scaffolding plus runtime configuration.
2. Implement persistence entities, repositories, DTOs, and validation.
3. Implement centralized Ollama/OpenAI-compatible routing and evaluation
   recording.
4. Implement document upload, chunking, summary, chat, RAG, prompt lab, and
   journal endpoints.
5. Build the React API layer, study/lab/evaluation pages, reusable components,
   and monochrome responsive UI.
6. Document local startup/provider configuration and run available builds/tests.

## Verification
- Backend: compile/test with Maven; verify REST wiring and the request/response
  behavior with focused tests where practical.
- Frontend: install from the lockfile/package manifest and run the Vite
  production build.
- Manual setup documented for H2 and Ollama; cloud configuration documented
  without embedding credentials.
