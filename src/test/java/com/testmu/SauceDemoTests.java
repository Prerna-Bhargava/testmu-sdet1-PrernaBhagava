package com.testmu;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class SauceDemoTests extends BaseTest {

    @Test
    @DisplayName("Login with standard credentials succeeds")
    public void validLogin() {
        try {
            loginAs("standard_user", "secret_sauce");
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_list")));
            String title = driver.findElement(By.className("title")).getText();
            Assertions.assertEquals("Products", title, "The inventory page should open after successful login.");
        } catch (AssertionError e) {
            String context = "URL=" + driver.getCurrentUrl() + ", username=standard_user";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: validLogin failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Invalid credentials produce an error")
    public void invalidCredentials() {
        try {
            loginAs("standard_user", "wrong_password");
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h3[data-test='error']")));
            String errorText = errorMessageText();
            Assertions.assertTrue(errorText.contains("Username and password do not match") || errorText.contains("Epic sadface"),
                    "The app should show a credentials mismatch message.");
        } catch (AssertionError e) {
            String context = "Attempted invalid login; URL=" + driver.getCurrentUrl();
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: invalidCredentials failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Locked out user cannot access the dashboard")
    public void lockedOutUserCannotLogin() {
        try {
            loginAs("locked_out_user", "secret_sauce");
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h3[data-test='error']")));
            String errorText = errorMessageText();
            Assertions.assertTrue(errorText.contains("locked out") || errorText.contains("Sorry"), "Locked out user should see an account lock message.");
        } catch (AssertionError e) {
            String context = "Locked out login attempt; URL=" + driver.getCurrentUrl();
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: lockedOutUserCannotLogin failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Forgot password link is not exposed in the demo app")
    public void forgotPasswordLinkIsAbsent() {
        try {
            driver.get(SAUCEDEMO_URL);
            boolean found = !driver.findElements(By.linkText("Forgot Password")).isEmpty();
            Assertions.assertFalse(found, "This SauceDemo instance does not expose a standard forgot password flow.");
        } catch (AssertionError e) {
            String context = "Checked login page for forgot password link";
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: forgotPasswordLinkIsAbsent failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Dashboard responds at mobile viewport sizes")
    public void responsiveLayoutMaintainsInventoryVisibility() {
        try {
            loginAs("standard_user", "secret_sauce");
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_list")));
            driver.manage().window().setSize(new Dimension(375, 812));
            boolean visible = driver.findElement(By.className("inventory_list")).isDisplayed();
            Assertions.assertTrue(visible, "Inventory should remain visible in a narrow viewport.");
        } catch (AssertionError e) {
            String context = "Mobile viewport test; width=375, height=812; URL=" + driver.getCurrentUrl();
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: responsiveLayoutMaintainsInventoryVisibility failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }

    @Test
    @DisplayName("Sort filter updates the dashboard order")
    public void filterSortBehavior() {
        try {
            loginAs("standard_user", "secret_sauce");
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_list")));
            driver.findElement(By.className("product_sort_container")).sendKeys("Name (Z to A)");
            List<String> names = driver.findElements(By.className("inventory_item_name")).stream()
                    .map(WebElement::getText)
                    .collect(Collectors.toList());
            Assertions.assertTrue(names.size() >= 2, "There should be at least two items to validate sorting.");
            Assertions.assertTrue(names.get(0).compareTo(names.get(names.size() - 1)) > 0,
                    "Product order should start with a later alphabet value after Z-to-A sorting.");
        } catch (AssertionError e) {
            String context = "Sort/filter test on dashboard; URL=" + driver.getCurrentUrl();
            System.out.println("[LLM] " + OpenAiClient.explainFailure("Test: filterSortBehavior failed\n" + context + "\nError: " + e.getMessage()));
            throw e;
        }
    }
}
