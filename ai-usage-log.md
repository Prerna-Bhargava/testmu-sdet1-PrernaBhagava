# AI Usage Log

This log records every AI tool used in the SDET-1 assessment, the task it helped with, and what was kept versus corrected.

## Task 1: Project Setup & Scaffolding

### GitHub Copilot - Initial Scaffold
**Used for:** Generating initial project structure and Maven pom.xml template  
**What was kept:**
- Directory structure (src/test/java/com/testmu/)
- pom.xml dependency layout
- Initial GitHub Actions CI skeleton

**What was corrected:**
- Maven dependencies required updates: switched from separate junit-jupiter-api/engine to aggregator (v5.11.0)
- Added WebDriverManager 5.7.0 for automatic ChromeDriver binary management
- Added OkHttp3 4.11.0 for REST API testing
- Added Jackson 2.15.2 for JSON serialization

## Task 2: Prompt Engineering & Test Generation

### Claude - Prompt Refinement
**Used for:** Iteratively engineering prompts for Selenium test generation

**Prompts created and stored in [prompts/prompts.md](prompts/prompts.md):**
- SauceDemo Login flows (valid login, invalid credentials, locked-out users, missing forgot-password behavior)
- SauceDemo Dashboard behavior (inventory loading, sort/filter, responsive layout, permission-based visibility)
- Swagger Petstore REST API (token authentication, CRUD operations, error handling 404/405, schema validation)

**What was kept:**
- All six SauceDemo UI test methods with correct selectors and wait strategies
- All five Petstore REST API test methods with proper OkHttp request building and Jackson JSON parsing
- Test data generation (random usernames, realistic CRUD payloads)

**What was corrected:**
- First SauceDemo prompt didn't account for missing forgot-password link; corrected to use negative assertions
- First dashboard prompt was too abstract; refined to specific SauceDemo inventory behavior and locked-out user flows
- First REST API prompt was not specific to a public endpoint; pivoted to Swagger Petstore after verification

## Task 3: LLM Integration & Failure Explainer

### Claude - Implementation
**Used for:** Building real OpenAI Chat Completions API integration

**Code created:**
- [src/test/java/com/testmu/OpenAiClient.java](src/test/java/com/testmu/OpenAiClient.java): HTTP client with OkHttp3 to call OpenAI API with model gpt-3.5-turbo
- [src/test/java/com/testmu/EnvLoader.java](src/test/java/com/testmu/EnvLoader.java): Utility to load .env file and set System properties for OPENAI_API_KEY
- Inline try-catch blocks in [SauceDemoTests.java](src/test/java/com/testmu/SauceDemoTests.java) and [PetstoreApiTests.java](src/test/java/com/testmu/PetstoreApiTests.java) to catch AssertionError and invoke LLM explainer

**Initial implementation challenges:**
- First attempt used `@RegisterExtension` JUnit 5 TestWatcher pattern
- Issue: RegisterExtension annotation not found; maven surefire classpath resolution problem
- **Fixed**: Removed `@RegisterExtension` pattern, replaced with simpler inline try-catch exception handling in test methods

**What was kept:**
- Real OpenAI API integration (no mocking)
- HTTP 200/429 response handling with user-friendly error messages
- Bearer token authentication with OPENAI_API_KEY from .env

**What was corrected:**
- Switched from JUnit 5 extension pattern to inline exception handlers for clarity and compatibility
- Initially OpenAiClient only checked System.getenv(); added EnvLoader to parse .env file and set System.setProperty()
- Added fallback logic: tries System.getProperty() first (set by EnvLoader), then falls back to System.getenv()

**Real LLM execution results:**
- Test run deliberately broken to capture sample output
- HTTP 429 response received from OpenAI (rate limit)
- Output documented in [docs/llm-failure-output.md](docs/llm-failure-output.md)
- Demonstrates working .env file loading and API authentication

## Test Execution Verification

- **Total tests:** 11 (6 UI + 5 REST API)
- **Passed:** 11
- **Failed:** 0
- **Errors:** 0
- **Build status:** SUCCESS
- **Runtime:** ~25 seconds (recent run)

## Summary of AI Tool Usage

| Tool | Task | Usage | Outcome |
|------|------|-------|----------|
| GitHub Copilot | Scaffolding | Project structure & initial pom.xml | Kept structure, corrected dependencies |
| Claude | Prompt Engineering | Refined 3 prompt groups iteratively | Raw prompts stored in prompts.md |
| Claude | Test Implementation | Generated 11 test cases (UI + API) | All 6 UI + 5 API tests passing |
| Claude | LLM Integration | Built OpenAiClient + EnvLoader | Real API calls working, HTTP 429 documented |
| Claude | Debugging | Fixed RegisterExtension error | Switched to inline try-catch pattern |
| Claude | Debugging | Fixed .env loading | Added EnvLoader utility |

## Key Decisions & Trade-offs

1. **Real vs. Mocked API:** Chose to use real OpenAI API calls instead of mocking to demonstrate true LLM integration
2. **JUnit Extension vs. Inline Try-Catch:** Moved from `@RegisterExtension` to inline try-catch for simplicity and maven compatibility
3. **System Properties vs. Environment Variables:** Use both (prioritize System.setProperty via EnvLoader for .env file support)
4. **Option A (Failure Explainer) over Option B (Flaky Classifier):** Real-time feedback is more actionable than post-run analysis
