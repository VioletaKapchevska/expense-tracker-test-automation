package com.example.project;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;


public class LoginSmokeTest {

    //check if the username field, password field and login button are visible
    @Test
    void displaysLoginForm(){
        WebDriver driver = new ChromeDriver();
     try{
         driver.get("http://localhost:8080/login");
         assertTrue(driver.findElement(By.id("username")).isDisplayed());
         assertTrue(driver.findElement(By.id("password")).isDisplayed());
         assertTrue(driver.findElement(By.cssSelector("form[action='/login'] button[type='submit']"))
                 .isDisplayed());
     }finally {
         driver.quit();
     }
    }
    //reject invalid credentials - negative test
    @Test
    void rejectsInvalidCredentials(){
        WebDriver driver = new ChromeDriver();
        try{
            driver.get("http://localhost:8080/login");
            driver.findElement(By.id("username")).sendKeys("qa-username-invalid");
            driver.findElement(By.id("password")).sendKeys("123456");
            driver.findElement(By.cssSelector("form[action='/login'] button[type='submit']")).click();
            String errorMsg = driver.findElement(By.id("loginErrorToast")).getText();
            assertTrue(errorMsg.contains("Invalid username or password."));
        }finally {
            driver.quit();
        }
    }
    //successful login - positive test
    @Test
    void logsInWithValidCredentials(){
        WebDriver driver = new ChromeDriver();
        try{
            driver.get("http://localhost:8080/login");
            driver.findElement(By.id("username")).sendKeys("anabanana");
            driver.findElement(By.id("password")).sendKeys("ana123");
            driver.findElement(By.cssSelector("form[action='/login'] button[type='submit']")).click();
            //redirects to home page
            assertTrue(driver.getCurrentUrl().endsWith("/home"));
            assertTrue(driver.findElement(By.cssSelector("a[href='/logout-message']")).isDisplayed(),
                    "Logout button should be displayed");
        }finally {
            driver.quit();
        }
    }

}
