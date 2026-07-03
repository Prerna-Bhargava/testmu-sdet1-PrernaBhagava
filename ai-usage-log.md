# AI Usage Log

This log records every AI tool used, why it was used, and what output was kept versus corrected.

## GitHub Copilot - Initial Scaffold

Used to generate project structure and CI skeleton. Kept the directory layout and pom.xml structure. Reviewed and corrected Maven dependencies.

## Claude (This Agent) - Prompt Engineering & Implementation

- Drafted prompts for SauceDemo and Swagger Petstore testing
- Built Java Selenium test suite targeting SauceDemo login/dashboard flows
- Built Java REST API tests targeting Swagger Petstore CRUD endpoints
- Implemented OpenAI integration in `OpenAiClient.java` for real LLM calls at runtime
- Initially used `@RegisterExtension` pattern for JUnit test watchers, but faced compatibility issues with Maven classpath resolution
- **Fixed**: Removed `@RegisterExtension` and implemented inline try-catch LLM calls in each test method for cleaner error handling
- Updated pom.xml to use junit-jupiter aggregator (v5.11.0) and added WebDriverManager for automatic ChromeDriver setup
- All 11 tests pass successfully

## What was kept vs. corrected

- **Kept**: The core test logic for all six SauceDemo UI scenarios and five REST API scenarios
- **Corrected**: The LLM integration pattern from JUnit extension-based to inline exception handlers for simplicity
- **Corrected**: Maven dependency resolution by switching to junit-jupiter aggregator instead of separate API/engine jars
- **Added**: WebDriverManager to handle ChromeDriver binary management automatically

## Test Execution Results

- Total tests: 11
- Passed: 11
- Failed: 0
- Errors: 0
- Build status: SUCCESS
- Total runtime: ~67 seconds
