package com.example.project;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpenseTest {

    @Test
    void addingExpenseReducesCategoryBudget() {
        WebDriver driver = new ChromeDriver();

        try {
            // Sign in
            driver.get("http://localhost:8080/login");
            driver.findElement(By.id("username")).sendKeys("anabanana");
            driver.findElement(By.id("password")).sendKeys("ana123");
            driver.findElement(By.cssSelector(
                    "form[action='/login'] button[type='submit']")).click();

            assertTrue(driver.findElement(By.cssSelector("a[href='/logout-message']"))
                    .isDisplayed(), "Expected to be signed in");

            // Check the starting budget
            driver.get("http://localhost:8080/budget");
            assertEquals("$550.0", householdBudget(driver),
                    "Household must start at $550");

            // Open and fill in the expense form
            driver.get("http://localhost:8080/transactions/add-form");
            WebElement form = driver.findElement(
                    By.cssSelector("form[action='/transactions/add']"));

            Select category = new Select(form.findElement(By.id("category")));
            category.selectByVisibleText("Household");

            Select type = new Select(form.findElement(By.id("type")));
            type.selectByVisibleText("EXPENSE");

            WebElement amount = form.findElement(By.id("amount"));
            WebElement description = form.findElement(By.id("description"));
            WebElement date = form.findElement(By.id("date"));

            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].value = arguments[1];", amount, "50");
            js.executeScript("arguments[0].value = arguments[1];",
                    description, "Description123");
            js.executeScript("arguments[0].value = arguments[1];", date, "2026-12-01");

            assertEquals("50", amount.getDomProperty("value"));
            assertEquals("Description123", description.getDomProperty("value"));
            assertEquals("2026-12-01", date.getDomProperty("value"));

            // Submit the form and wait for the redirect
            js.executeScript("arguments[0].requestSubmit();", form);

            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.urlToBe("http://localhost:8080/transactions"));

            // Verify the remaining budget
            driver.get("http://localhost:8080/budget");
            assertEquals("$500.0", householdBudget(driver),
                    "A $50 expense should reduce the Household budget from $550 to $500");
        } finally {
            driver.quit();
        }
    }

    private String householdBudget(WebDriver driver) {
        return driver.findElement(By.xpath(
                        "//*[@id='budgetList']//div[contains(@class,'budget-item')]"
                                + "[.//div[@class='total-budget' and normalize-space(.)='Household']]"
                                + "//div[@class='total-budget'][1]"))
                .getText();
    }
}