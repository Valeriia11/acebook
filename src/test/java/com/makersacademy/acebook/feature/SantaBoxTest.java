package com.makersacademy.acebook.feature;
import com.github.javafaker.Faker;
import com.github.javafaker.Faker;
import com.sun.source.util.SourcePositions;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedCondition;

import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;

// create one instance test class for all tests

@TestInstance(TestInstance.Lifecycle.PER_CLASS)


public class SantaBoxTest {

    private WebDriver driver;
    private Faker faker;
    private String testEmail;

    @BeforeEach
    public void setupOnce() throws InterruptedException {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        faker = new Faker();

        //create email once

        testEmail = faker.name().username() + "@email.com";

        // sing up once

        driver.get("http://localhost:8080/");
        Thread.sleep(1000);
        driver.findElement(By.linkText("Sign up")).click();
        driver.findElement(By.name("email")).sendKeys(testEmail);
        driver.findElement(By.name("password")).sendKeys("P@55qw0rd");
        driver.findElement(By.name("action")).click();


    }

    @AfterEach
    public void teardown() {
        driver.quit();
    }


    @Test
    public void santaBoxIsVisibleOnHomePage() throws InterruptedException {
        driver.get("http://localhost:8080/");
        Thread.sleep(1000);
        WebElement santaBox = driver.findElement(By.className("santa-box"));
        WebElement santaTitle = driver.findElement(By.className("santa-title"));

        assertTrue(santaBox.isDisplayed());
        assertTrue(santaTitle.getText().contains("Write a Message to Santa"));
    }


// 2. — btn "Send to North Pole" works

    @Test
    public void santaBoxInputAndButtonWork() throws InterruptedException {
        driver.get("http://localhost:8080/");
        Thread.sleep(1000);
        WebElement textarea = driver.findElement(By.className("santa-textarea"));
        WebElement sendButton = driver.findElement(By.className("santa-button" ));

        assertTrue(textarea.isDisplayed());
        assertTrue(sendButton.isDisplayed());


        textarea.sendKeys("Dear Santa, testing works!");


        sendButton.click();


        assertTrue(sendButton.isDisplayed());
    }
}




