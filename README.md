# testmu-sdet1-prerna-bhargava

SDET-1 take-home assessment implemented with Selenium + Java.

## Project structure

- `src/test/java/` — Selenium tests and LLM integration code
- `ai/` — runtime AI integration utilities
- `prompts/` — prompt engineering history and raw LLM prompts
- `docs/` — architecture notes and sample outputs
- `.github/workflows/` — CI pipeline configuration

## Setup

1. Install Java 17+ and Maven
2. Set `OPENAI_API_KEY` in your environment for LLM failure explanations
3. Run `mvn test`

## What is included

- `SauceDemoTests` covers login and dashboard behavior in SauceDemo using Selenium + Java
- `PetstoreApiTests` covers token-based login, CRUD, and error handling on the Swagger Petstore API
- `OpenAiClient` and `LlmFailureExplainer` integrate a live OpenAI call into JUnit failure handling

## What I'd build next with more time

- Add real session-expiry and brute-force lockout coverage by pairing SauceDemo with a demo app that exposes those flows explicitly
- Add a dedicated Page Object Model layer and a shared test data generator for clearer maintainability
- Add CI pipeline reporting that stores LLM failure explanations in HTML/JUnit attachments
- Add a retry/flaky-test classifier using historical output to reduce noise from browser or network instability
