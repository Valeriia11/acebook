package com.makersacademy.acebook.feature;

import com.github.javafaker.Faker;
import org.junit.Assert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SidebarNavbarTest {
    WebDriver driver;
    Faker faker;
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
    public void tearDown() {
        driver.close();
    }

    @Test
    public void userCanNavigateUsingTheNavBArandSideBarDisplayed() throws InterruptedException {
        driver.navigate().to("http://localhost:8080/");
        Thread.sleep(1000);

        // Navigate to Team Page
        driver.findElement(By.id("team")).click();
        Thread.sleep(500);
        assert (driver.getCurrentUrl().equals("http://localhost:8080/team"));
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));


        // Navigate to Home
        driver.findElement(By.id("home")).click();
        Thread.sleep(500);
        assert (driver.getCurrentUrl().equals("http://localhost:8080/posts"));
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));

        //more tests to be added as pages create
        driver.findElement(By.id("my-profile-auth")).click();
        Thread.sleep(500);
        assert (driver.getCurrentUrl().contains("http://localhost:8080/posts?user"));
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));}

        //more tests to be added as pages created

        @Test
        public void TestHeaderIsPresent() throws InterruptedException {
            String bodyText = driver.findElement(By.className("navbar")).getText();
            Assert.assertTrue(bodyText.contains("ACEBOOK"));

        }
    }
