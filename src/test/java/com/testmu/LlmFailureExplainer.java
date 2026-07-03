package com.testmu;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

// Option A chosen: a failure explainer directly attaches to a failing test and can use the current page or API context.
// This is more actionable for a Selenium/API suite than a post-run flaky classifier, which requires historical execution data.
public class LlmFailureExplainer implements TestWatcher {
    private String context = "";

    public void setContext(String context) {
        this.context = context;
    }

    @Override
    public void testFailed(ExtensionContext extensionContext, Throwable throwable) {
        String explanationContext = "Test failed: " + extensionContext.getDisplayName() + "\n" +
                "Cause: " + throwable.getMessage() + "\n" +
                "Context: " + context;
        String explanation = OpenAiClient.explainFailure(explanationContext);
        System.out.println("[LLM FAILURE EXPLAINER] Explanation for " + extensionContext.getDisplayName() + ":");
        System.out.println(explanation);
    }

    @Override
    public void testSuccessful(ExtensionContext extensionContext) {
        // no-op
    }

    @Override
    public void testAborted(ExtensionContext extensionContext, Throwable throwable) {
        // no-op
    }

    @Override
    public void testDisabled(ExtensionContext extensionContext, Optional<String> reason) {
        // no-op
    }
}
