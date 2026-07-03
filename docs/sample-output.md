# Test Run Report

## Full Test Execution Output

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 43.78 s -- in com.testmu.SauceDemoTests
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: n/a -- in com.testmu.PetstoreApiTests
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
[INFO] Total time: 01:07 min
[INFO] Finished at: 2026-07-03T23:00:55+05:30
```

## Test Coverage

### SauceDemoTests - Login + Dashboard
- ✓ validLogin - standard_user can login and access inventory
- ✓ invalidCredentials - wrong password shows error
- ✓ lockedOutUserCannotLogin - locked_out_user is blocked
- ✓ forgotPasswordLinkIsAbsent - no forgot password link exposed
- ✓ responsiveLayoutMaintainsInventoryVisibility - mobile viewport shows inventory
- ✓ filterSortBehavior - sort dropdown reorders products

### PetstoreApiTests - REST API
- ✓ authTokenValidation - user can login and get session
- ✓ createReadUpdateDeleteUser - full CRUD workflow succeeds
- ✓ invalidUserReturns404 - missing users return 404
- ✓ schemaValidationOnCreate - created users have expected fields
- ✓ wrongHttpMethodReturns405 - POST to GET-only endpoint fails

## LLM Integration Status

The `OpenAiClient.explainFailure()` method is wired into each test's error handler. If a test fails and `OPENAI_API_KEY` is configured, the failure explanation will be printed to console. If the API key is not set, the suite continues without errors.
