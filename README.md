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

**Testing the LLM failure case:**

To see the LLM integration in action with a deliberately failing test:

1. Edit [src/test/java/com/testmu/SauceDemoTests.java](src/test/java/com/testmu/SauceDemoTests.java) line ~26 in the `validLogin()` method:
   ```java
   // Change this:
   Assertions.assertEquals("Products", title, ...);
   
   // To this:
   Assertions.assertEquals("WRONG_PAGE_TITLE", title, ...);
   ```

2. Run the test:
   ```bash
   mvn test -Dtest=SauceDemoTests#validLogin
   ```

3. Observe the output:
   - Test will fail on the assertion
   - Catch block will invoke `OpenAiClient.explainFailure()`
   - Look for `[LLM]` prefix in the console output
   - Real OpenAI API call will be attempted (or rate limit message if API quota exceeded)

4. Restore the correct assertion:
   ```java
   Assertions.assertEquals("Products", title, ...);
   ```

**Sample output (from real execution):**
```
[LLM] LLM request failed with status 429: 
```
This shows the HTTP 429 rate limit response from OpenAI. In production with available quota, you'd see the actual LLM explanation.

Full details in [docs/llm-failure-output.md](docs/llm-failure-output.md).

**Code location:**
- Real API call: [src/test/java/com/testmu/OpenAiClient.java](src/test/java/com/testmu/OpenAiClient.java)
- Test failure wrappers: [src/test/java/com/testmu/SauceDemoTests.java](src/test/java/com/testmu/SauceDemoTests.java), [src/test/java/com/testmu/PetstoreApiTests.java](src/test/java/com/testmu/PetstoreApiTests.java)
- `.env` loader: [src/test/java/com/testmu/EnvLoader.java](src/test/java/com/testmu/EnvLoader.java)

## What is included

- `SauceDemoTests` covers login and dashboard behavior in SauceDemo using Selenium + Java
- `PetstoreApiTests` covers token-based login, CRUD, and error handling on the Swagger Petstore API
- `OpenAiClient` and `EnvLoader` integrate a live OpenAI call into test failure handling

## Verification Checklist

- ✅ Selenium 4.19.0 with ChromeDriver headless mode
- ✅ JUnit 5.11.0 with 11 passing tests (6 UI + 5 REST API)
- ✅ Real OpenAI API integration in `OpenAiClient.java`
- ✅ `.env` file support via `EnvLoader.java`
- ✅ Prompt engineering history in [prompts/prompts.md](prompts/prompts.md)
- ✅ LLM failure output documented in [docs/llm-failure-output.md](docs/llm-failure-output.md)
- ✅ AI tool usage log in [ai-usage-log.md](ai-usage-log.md)

## What I'd build next with more time

- Add real session-expiry and brute-force lockout coverage by pairing SauceDemo with a demo app that exposes those flows explicitly
- Add a dedicated Page Object Model layer and a shared test data generator for clearer maintainability
- Add CI pipeline reporting that stores LLM failure explanations in HTML/JUnit attachments
- Add a retry/flaky-test classifier using historical output to reduce noise from browser or network instability
- Implement persistent caching of LLM failure explanations to reduce API calls for repeated failures
