package com.makersacademy.acebook.feature;

import com.github.javafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class Error404Test {
    private WebDriver driver;

    @BeforeEach
    public void setupOnce() throws InterruptedException {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        Faker faker = new Faker();

        //create email once

        String testEmail = faker.name().username() + "@email.com";

        // sing up once

        driver.get("http://localhost:8080/");
        Thread.sleep(1000);
        driver.findElement(By.linkText("Sign up")).click();
        driver.findElement(By.name("email")).sendKeys(testEmail);
        driver.findElement(By.name("password")).sendKeys("P@55qw0rd");
        driver.findElement(By.name("action")).click();
        Thread.sleep(500);



    }
    @AfterEach
    public void teardown() {
        driver.quit();
    }


    @Test
    public void error404PageLoadsCorrectly() throws InterruptedException {
        driver.navigate().to("http://localhost:8080/user");
        Thread.sleep(500);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement subtitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("team-title")));
        assertEquals("Looks like you're lost! Make your way home!", subtitle.getText());
    }
}
