package com.makersacademy.acebook.feature;

import com.github.javafaker.Faker;
import org.junit.Assert;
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

public class SidebarNavbarTest {
    WebDriver driver;
    Faker faker;
    private String testEmail;
    private WebDriverWait wait;
    String firstName;
    String lastName;

    @BeforeEach
    public void setupOnce() throws InterruptedException {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        faker = new Faker();
        firstName = faker.name().firstName();
        lastName = faker.name().lastName();

        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        //create email once

        testEmail = faker.name().username() + "@email.com";

        driver.get("http://localhost:8080/");
        Thread.sleep(1000);
        driver.findElement(By.linkText("Sign up")).click();
        driver.findElement(By.name("email")).sendKeys(testEmail);
        driver.findElement(By.name("password")).sendKeys("P@55qw0rd");
        driver.findElement(By.name("action")).click();
        enterRegistrationDetails();

    }

    public void enterRegistrationDetails() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
        driver.findElement(By.name("firstName")).sendKeys(firstName);
        driver.findElement(By.name("lastName")).sendKeys(lastName);
        driver.findElement(By.id("registerButton")).click();
    }

    @AfterEach
    public void tearDown() {
        driver.close();
    }

    @Test
    public void userCanNavigateUsingTheNavBarAndSideBarDisplayed() throws InterruptedException {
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

        //Navigate to My Profile
        driver.findElement(By.id("my-profile-auth")).click();
        Thread.sleep(500);
        assert (driver.getCurrentUrl().contains("http://localhost:8080/posts?user"));
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));

        // Navigate to About Us Page
        driver.findElement(By.id("about")).click();
        Thread.sleep(1000);
        assert (driver.getCurrentUrl().contains("http://localhost:8080/about"));
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));}
        //more tests to be added as pages created

        @Test
        public void TestHeaderIsPresent() throws InterruptedException {
            Thread.sleep(1000);
            String bodyText = driver.findElement(By.className("navbar")).getText();
            Assert.assertTrue(bodyText.contains("POWERHOUSE"));
    }

    @Test
    public void musicTextIsDisplayedInSidebar() {
        // Ensure we are on the posts page where the sidebar is visible
        driver.navigate().to("http://localhost:8080/posts");
        wait.until(ExpectedConditions.urlContains("/posts"));

        // Find the element containing the "Music" text in the sidebar
        // We use cssSelector to target the 'a' tag within the 'left-sidebar-music' div
        WebElement musicLink = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".left-sidebar-music a")));

        // Assert that the text of this element contains "Music"
        assert musicLink.getText().contains("Music") : "Expected 'Music' text to be displayed in the sidebar, but it was not.";
    }

    @Test
    public void autoplayNoteTextIsDisplayed() {
        // Ensure we are on the posts page where the music player is visible
        driver.navigate().to("http://localhost:8080/posts");
        wait.until(ExpectedConditions.urlContains("/posts"));

        // Find the element containing the autoplay note
        WebElement autoplayNote = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".autoplay-note")));

        // Assert that the text of this element contains the expected message
        String expectedText = "Make some noise! press play!";
        assert autoplayNote.getText().contains(expectedText) :
                "Expected autoplay note to contain '" + expectedText + "', but found '" + autoplayNote.getText() + "'";
    }

    @Test
    public void nextSongButtonIsDisplayedAndClickable() {

        driver.navigate().to("http://localhost:8080/posts");
        wait.until(ExpectedConditions.urlContains("/posts"));

        // Find the "Next Song" button
        WebElement nextSongButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("nextSongBtn")));
        assert nextSongButton.isDisplayed() : "Next Song button is not displayed.";
        // Assert that the button is enabled (clickable)
        assert nextSongButton.isEnabled() : "Next Song button is not enabled.";
        nextSongButton.click();

    }

    @Test
    public void UserDetailsAreDisplayed() throws InterruptedException {

        driver.navigate().to("http://localhost:8080/posts");
        wait.until(ExpectedConditions.urlContains("/posts"));

        // Find the "Next Song" button
        WebElement greeting = wait.until(ExpectedConditions.elementToBeClickable(By.id("greeting")));
        assert greeting.getText().contains(firstName);
        WebElement bio = driver.findElement(By.id("user-bio"));
        assert bio.getText().contains("This user has not yet added a bio");
        driver.findElement(By.id("edit-bio-btn")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("bio")));
        driver.findElement(By.id("bio")).sendKeys("New BIO");
        driver.findElement(By.id("registerButton")).click();
        Thread.sleep(20x00);
        WebElement after = driver.findElement(By.id("user-bio"));
        assert after.getText().contains("New BIO");


    }


}