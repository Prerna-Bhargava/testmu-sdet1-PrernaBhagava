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
2. Create `.env` file in the project root:
   ```
   OPENAI_API_KEY=sk-your-key-here
   ```
   Or set environment variable:
   - PowerShell: `$env:OPENAI_API_KEY="sk-..."`
   - Command Prompt: `set OPENAI_API_KEY=sk-...`
3. Run `mvn test`

## Task 3: LLM Integration (Option A — Failure Explainer)

**Why Option A over Option B:**
- Option A (Failure Explainer) is more actionable in real-time during test execution
- Provides immediate context from the failing test (page URL, error message, state)
- Developers get a plain-English explanation + suggested fix right in the test output
- Option B (Flaky Classifier) requires historical data and post-run analysis, which delays feedback

**How it works:**
- When a test fails, `OpenAiClient.explainFailure()` is called automatically
- The failure context (URL, error message) is sent to OpenAI Chat Completions API
- The LLM response is printed to console with the `[LLM]` prefix
- If `OPENAI_API_KEY` is not set, the test suite skips the LLM call gracefully

**Sample output:**
```
[LLM] The test failed because the page did not load the inventory list within the 10-second timeout. 
This could indicate a slow network response or a JavaScript loading issue on the SauceDemo page. 
Next step: increase the WebDriverWait timeout or verify the page selector is correct.
```

**Code location:**
- Real API call: [src/test/java/com/testmu/OpenAiClient.java](src/test/java/com/testmu/OpenAiClient.java)
- Test failure wrappers: [src/test/java/com/testmu/SauceDemoTests.java](src/test/java/com/testmu/SauceDemoTests.java), [src/test/java/com/testmu/PetstoreApiTests.java](src/test/java/com/testmu/PetstoreApiTests.java)
- `.env` loader: [src/test/java/com/testmu/EnvLoader.java](src/test/java/com/testmu/EnvLoader.java)

## What is included

- `SauceDemoTests` covers login and dashboard behavior in SauceDemo using Selenium + Java
- `PetstoreApiTests` covers token-based login, CRUD, and error handling on the Swagger Petstore API
- `OpenAiClient` and `EnvLoader` integrate a live OpenAI call into test failure handling

## What I'd build next with more time

- Add real session-expiry and brute-force lockout coverage by pairing SauceDemo with a demo app that exposes those flows explicitly
- Add a dedicated Page Object Model layer and a shared test data generator for clearer maintainability
- Add CI pipeline reporting that stores LLM failure explanations in HTML/JUnit attachments
- Add a retry/flaky-test classifier using historical output to reduce noise from browser or network instability
