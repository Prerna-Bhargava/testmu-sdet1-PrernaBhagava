package com.testmu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class PetstoreApiTests {
    private static final String BASE_URL = "https://petstore.swagger.io/v2";
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final ObjectMapper mapper = new ObjectMapper();

    private String randomUsername;

    @BeforeEach
    void prepare() {
        randomUsername = "sdet1_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    @DisplayName("Auth token validation returns a successful login session message")
    public void authTokenValidation() throws IOException {
        try {
            String username = randomUsername;
            JsonNode userPayload = mapper.createObjectNode()
                    .put("id", Instant.now().toEpochMilli())
                    .put("username", username)
                    .put("firstName", "Prerna")
                    .put("lastName", "Bhargava")
                    .put("email", "prerna.login@example.com")
                    .put("password", "Password1!")
                    .put("phone", "5555551234")
                    .put("userStatus", 1);
            Response createResponse = sendRequest("POST", BASE_URL + "/user", userPayload.toString());
            assertEquals(200, createResponse.code(), "Precondition: user creation must succeed.");

            String url = BASE_URL + "/user/login?username=" + username + "&password=Password1!";
            Response response = sendRequest("GET", url, null);
            String body = response.body().string();
            assertEquals(200, response.code(), "Successful login should return a 200 status.");
            assertTrue(body.contains("logged in user session"), "Login response should contain a session indicator.");

            sendRequest("DELETE", BASE_URL + "/user/" + username, null).close();
        } catch (AssertionError e) {
            String context = "Auth login test";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: authTokenValidation failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Create, read, update, and delete a user via the Petstore API")
    public void createReadUpdateDeleteUser() throws IOException {
        try {
            JsonNode userPayload = mapper.createObjectNode()
                    .put("id", Instant.now().toEpochMilli())
                    .put("username", randomUsername)
                    .put("firstName", "Prerna")
                    .put("lastName", "Bhargava")
                    .put("email", "prerna+bdd@example.com")
                    .put("password", "Secret123!")
                    .put("phone", "5555551234")
                    .put("userStatus", 1);

            Response createResponse = sendRequest("POST", BASE_URL + "/user", userPayload.toString());
            String createBody = createResponse.body().string();
            assertEquals(200, createResponse.code(), "User creation should succeed.");

            Response getResponse = sendRequest("GET", BASE_URL + "/user/" + randomUsername, null);
            String getBody = getResponse.body().string();
            assertEquals(200, getResponse.code(), "User retrieval should return 200.");
            JsonNode readUser = mapper.readTree(getBody);
            assertEquals(randomUsername, readUser.path("username").asText());
            assertEquals("Prerna", readUser.path("firstName").asText());

            JsonNode updatedPayload = mapper.createObjectNode()
                    .put("id", readUser.path("id").asLong())
                    .put("username", randomUsername)
                    .put("firstName", "PrernaUpdated")
                    .put("lastName", "Bhargava")
                    .put("email", "prerna.updated@example.com")
                    .put("password", "Secret123!")
                    .put("phone", "5555551234")
                    .put("userStatus", 1);

            Response updateResponse = sendRequest("PUT", BASE_URL + "/user/" + randomUsername, updatedPayload.toString());
            String updateBody = updateResponse.body().string();
            assertEquals(200, updateResponse.code(), "User update should succeed.");
            assertTrue(updateBody.contains("200"), "Update response should confirm success.");

            Response deleteResponse = sendRequest("DELETE", BASE_URL + "/user/" + randomUsername, null);
            assertEquals(200, deleteResponse.code(), "User delete should return 200.");
        } catch (AssertionError e) {
            String context = "CRUD operations test";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: createReadUpdateDeleteUser failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Invalid user request returns 404 and is handled gracefully")
    public void invalidUserReturns404() throws IOException {
        try {
            Response response = sendRequest("GET", BASE_URL + "/user/nonexistent_user_12345", null);
            String body = response.body().string();
            assertEquals(404, response.code(), "The API should return 404 for a missing user.");
            assertFalse(body.isBlank(), "Response body should still include an error payload.");
        } catch (AssertionError e) {
            String context = "Invalid user lookup test";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: invalidUserReturns404 failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Schema validation ensures created user includes the expected fields")
    public void schemaValidationOnCreate() throws IOException {
        try {
            JsonNode userPayload = mapper.createObjectNode()
                    .put("id", Instant.now().toEpochMilli())
                    .put("username", randomUsername)
                    .put("firstName", "Prerna")
                    .put("lastName", "Bhargava")
                    .put("email", "prerna.schema@example.com")
                    .put("password", "Secret123!")
                    .put("phone", "5555551234")
                    .put("userStatus", 1);

            Response response = sendRequest("POST", BASE_URL + "/user", userPayload.toString());
            String body = response.body().string();
            assertEquals(200, response.code(), "User creation should return status 200.");
            JsonNode result = mapper.readTree(body);
            assertTrue(result.has("code"), "Create response should include a code field.");
            assertTrue(result.has("message"), "Create response should include a message field.");
            sendRequest("DELETE", BASE_URL + "/user/" + randomUsername, null).close();
        } catch (AssertionError e) {
            String context = "Schema validation test";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: schemaValidationOnCreate failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Wrong method returns a 405 method not allowed response")
    public void wrongHttpMethodReturns405() throws IOException {
        try {
            Response response = sendRequest("POST", BASE_URL + "/user/login", "{\"username\":\"invalid\",\"password\":\"x\"}");
            String body = response.body().string();
            assertTrue(response.code() == 405 || response.code() == 400,
                    "Using the wrong HTTP method should return a client error status.");
        } catch (AssertionError e) {
            String context = "Wrong HTTP method test";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: wrongHttpMethodReturns405 failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    private Response sendRequest(String method, String url, String body) throws IOException {
        Request.Builder builder = new Request.Builder().url(url);
        if (body != null) {
            builder.method(method, RequestBody.create(body, JSON));
        } else {
            builder.method(method, null);
        }
        Request request = builder.build();
        return client.newCall(request).execute();
    }
}
