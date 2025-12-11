package com.makersacademy.acebook.feature;

import com.github.javafaker.Faker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SignUpTest {

    WebDriver driver;
    Faker faker;
    WebDriverWait wait;


    @BeforeEach
    public void setup() {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        faker = new Faker();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    public void tearDown() {
        driver.close();
    }

    public void enterRegistrationDetails() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
        String firstName = faker.name().firstName();
        String lastName = faker.name().lastName();
        driver.findElement(By.name("firstName")).sendKeys(firstName);
        driver.findElement(By.name("lastName")).sendKeys(lastName);
        driver.findElement(By.id("registerButton")).click();
    }

    @Test
    public void successfulSignUpAlsoLogsInUser() throws InterruptedException {
        String email = faker.name().username() + "@email.com";
        driver.get("http://localhost:8080/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Sign up")));
        driver.findElement(By.linkText("Sign up")).click();
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("P@55qw0rd");
        driver.findElement(By.name("action")).click();
        wait.until(ExpectedConditions.titleIs("Complete Registration"));
    }
}
