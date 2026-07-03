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
2. Set `OPENAI_API_KEY` or `ANTHROPIC_API_KEY` in your environment
3. Run `mvn test`
