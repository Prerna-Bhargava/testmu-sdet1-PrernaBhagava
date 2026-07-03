package com.testmu;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;

public class OpenAiClient {
    private static final String OPENAI_API_KEY;
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final OkHttpClient client = new OkHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    static {
        EnvLoader.load();
        String key = System.getProperty("OPENAI_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("OPENAI_API_KEY");
        }
        OPENAI_API_KEY = key;
    }

    public static boolean isConfigured() {
        return OPENAI_API_KEY != null && !OPENAI_API_KEY.isBlank();
    }

    public static String explainFailure(String requestContext) {
        if (!isConfigured()) {
            return "LLM explanation skipped because OPENAI_API_KEY is not configured.";
        }

        String prompt = "You are a QA assistant helping with Selenium and API failures. " +
                "Summarize the failure and suggest the most likely cause and a next step.\n\n" +
                requestContext;

        try {
            String payload = mapper.writeValueAsString(mapper.createObjectNode()
                    .put("model", "gpt-3.5-turbo")
                    .set("messages", mapper.createArrayNode()
                            .add(mapper.createObjectNode().put("role", "system").put("content", "You are a quality assurance engineer.") )
                            .add(mapper.createObjectNode().put("role", "user").put("content", prompt))));

            RequestBody body = RequestBody.create(payload, JSON);
            Request request = new Request.Builder()
                    .url(OPENAI_URL)
                    .addHeader("Authorization", "Bearer " + OPENAI_API_KEY)
                    .post(body)
                    .build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    return "LLM request failed with status " + response.code() + ": " + response.message();
                }
                String responseBody = response.body().string();
                JsonNode root = mapper.readTree(responseBody);
                return root.path("choices").get(0).path("message").path("content").asText();
            }
        } catch (IOException e) {
            return "LLM explanation failed due to: " + e.getMessage();
        }
    }
}
