# AI / LLM Integration

This project includes a runtime LLM integration for failure explanation.

- `src/test/java/com/testmu/OpenAiClient.java` handles OpenAI Chat Completions requests.
- `src/test/java/com/testmu/LlmFailureExplainer.java` is a JUnit 5 TestWatcher extension.
- On test failure, the extension sends the failure context to OpenAI and prints the returned explanation.

## Runtime behavior

The integration uses `OPENAI_API_KEY` from the environment. If the key is missing, the test suite continues and prints a clear skip message instead of failing.
