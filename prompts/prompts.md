# Prompt Engineering Log

## Login / SauceDemo prompt

### First attempt
Write a set of Selenium Java test cases for SauceDemo login flows covering:
- valid login
- invalid credentials
- forgot password behavior
- session expiry or lockout
- brute-force lockout handling

Use JUnit 5 and Selenium best practices. Output only Java test methods and helper functions.

### Final prompt
You are a QA engineer writing Java Selenium tests for the SauceDemo app at https://www.saucedemo.com.
Generate test cases for these flows:
- valid login with `standard_user` and `secret_sauce`
- invalid credentials with wrong password
- locked out user behavior for `locked_out_user`
- rely on page behavior for a missing forgot-password flow if the app does not expose one
- responsive layout validation at a mobile viewport size

Produce JUnit 5 test methods, using ChromeDriver in headless mode, and include explicit assertions for page content or error messages.

## Dashboard prompt

### First attempt
Generate Selenium tests for dashboard behavior at SauceDemo: widget loading, data accuracy, filter/sort behavior, responsive layout, and permission-based visibility. Output Java methods only.

### Final prompt
Write Java Selenium tests for SauceDemo dashboard behavior covering:
- inventory widget loading and item count
- product data accuracy for the first displayed item
- sort/filter behavior using the product sort dropdown
- responsive layout validation by resizing the browser window to 375x812
- permission-based visibility by verifying locked-out users cannot access the dashboard

## REST API prompt

### First attempt
Write Java API tests for a public token-based REST service that supports CRUD and error handling. Use OkHttp and JUnit.

### Final prompt
Use the Swagger Petstore public API at https://petstore.swagger.io/v2.
Generate Java tests that cover:
- auth token validation via the /user/login endpoint
- CRUD on the /user resource
- error handling for missing users (404) and wrong HTTP methods (405)
- schema validation of created user payloads
- realistic 4xx behavior for invalid requests

## Notes on prompt iteration

- The first SauceDemo prompt missed the fact that the demo site does not expose a classic forgot-password flow, so the final prompt explicitly allows a negative assertion for that behavior.
- The first dashboard prompt was too abstract about widgets; I corrected it to require specific SauceDemo inventory loading, sort dropdown behavior, and locked-out user visibility.
- The first REST API prompt did not commit to a concrete public API. I pivoted to Swagger Petstore after verifying it supports token-style login and CRUD.
