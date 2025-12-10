package com.makersacademy.acebook.model;
import com.github.javafaker.Faker;
import org.junit.Assert;
import org.junit.Before;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PostTest {

    WebDriver driver;
    Faker faker;
    String email;
    WebDriverWait wait;


    @BeforeEach
    public void setup() throws InterruptedException {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        faker = new Faker();
        email = faker.name().username() + "@email.com";
        driver.get("http://localhost:8080/");
        driver.findElement(By.linkText("Sign up")).click();
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("P@55qw0rd");
        driver.findElement(By.name("action")).click();
        enterRegistrationDetails();
        Thread.sleep(800);
    }

//    @AfterEach
//    public void tearDown() {
//        driver.close();
//    }
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit(); // Changed from driver.close() to driver.quit()
        }
    }


    private WebElement findPostInput() {
        By[] candidates = new By[] {
                By.name("content"),
                By.id("content"),
                By.cssSelector("textarea"),
                By.cssSelector("input[name='content']")
        };
        for (By b : candidates) {
            try {
                WebElement el = driver.findElement(b);
                if (el.isDisplayed()) return el;
            } catch (NoSuchElementException ignored) {}
        }
        throw new RuntimeException("Post input not found");
    }


    private void clickFirst(By... candidates) {
        for (By b : candidates) {
            try {
                WebElement el = driver.findElement(b);
                if (el.isDisplayed() && el.isEnabled()) {
                    el.click();
                    return;
                }
            } catch (NoSuchElementException ignored) {}
        }
        throw new RuntimeException("No clickable button found for provided selectors");
    }

	@Test
    public void postHasContent() {
        User user = new User();
        Post post = new Post("hello world", LocalDateTime.now(), user);
        Assertions.assertTrue(post.getContent().contains("hello"));
    }

    private void enterRegistrationDetails() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
        String firstName = faker.name().firstName();
        String lastName = faker.name().lastName();
        driver.findElement(By.name("firstName")).sendKeys(firstName);
        driver.findElement(By.name("lastName")).sendKeys(lastName);
        driver.findElement(By.id("registerButton")).click();
    }

    @Test
    public void testDataIsPresent() throws InterruptedException {
        String greetingText = driver.findElement(By.id("signed-in")).getText();
        Assert.assertEquals("Signed In", greetingText);
        String bodyText = driver.findElement(By.tagName("body")).getText();
        Assert.assertTrue(bodyText.contains("Happy to be here!"));
    }

    @Test
    public void testHeaderIsPresent() throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("navbar")));
        String bodyText = driver.findElement(By.className("navbar")).getText();
        Assertions.assertTrue(bodyText.contains("POWERHOUSE"), "Navbar should contain POWERHOUSE text");

    }

    @Test
    public void testSubmitButtonCreatesPost() throws InterruptedException {
        String uniqueContent = "selenium-post-" + System.currentTimeMillis();
        WebElement postInput = findPostInput();
        postInput.clear();
        postInput.sendKeys(uniqueContent);

        clickFirst(
                By.id("submitPostButton"),
                By.xpath("//button[text()='Post']"),
                By.xpath("//button[text()='Submit']"),
                By.cssSelector("input[type='submit']"),
                By.cssSelector("button[type='submit']")
        );

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
        String bodyText = driver.findElement(By.tagName("body")).getText();
        Assertions.assertTrue(bodyText.contains(uniqueContent), "Submitted post should appear on the page");
    }

    @Test
    public void testResetButtonClearsTextArea() throws Exception {
        String uniqueContent = "selenium-reset-" + System.currentTimeMillis();
        WebElement postInput = findPostInput();
        postInput.clear();
        postInput.sendKeys(uniqueContent);

        // click the reset/discard button (try several selectors like other tests do)
        clickFirst(
                By.id("resetPostButton"),
                By.xpath("//button[text()='DISCARD']"),
                By.xpath("//button[text()='Discard']"),
                By.cssSelector("button.discard-btn"),
                By.cssSelector("button[type='reset']")
        );

        WebElement textareaAfter = findPostInput();
        String valueAfter = textareaAfter.getAttribute("value");
        Assertions.assertTrue(valueAfter == null || valueAfter.isEmpty(), "Textarea should be cleared after reset");

    }

    @Test
    public void userCanAccessTheirProfilePage() throws InterruptedException {
        String uniqueContent = "test post";
        WebElement postInput = findPostInput();
        postInput.clear();
        postInput.sendKeys(uniqueContent);

        // click the reset/discard button (try several selectors like other tests do)
        clickFirst(
                By.id("submitPostButton"),
                By.xpath("//button[text()='Post']"),
                By.xpath("//button[text()='Submit']"),
                By.cssSelector("input[type='submit']"),
                By.cssSelector("button[type='submit']")
        );

        WebElement textareaAfter = findPostInput();

        // Navigate to Profile Page
        driver.findElement(By.id("my-profile-auth")).click();
        Thread.sleep(500);
        assert (driver.getCurrentUrl().contains("http://localhost:8080/posts?user"));
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));
        List<WebElement> userPosts = driver.findElements(By.className("post-card"));
        assertEquals(1, userPosts.size());
        String uniqueContentUser = "test post 2";
        WebElement postInputUser = findPostInput();
        postInputUser.clear();
        postInputUser.sendKeys(uniqueContentUser);

        // click the reset/discard button (try several selectors like other tests do)
        clickFirst(
                By.id("submitPostButton"),
                By.xpath("//button[text()='Post']"),
                By.xpath("//button[text()='Submit']"),
                By.cssSelector("input[type='submit']"),
                By.cssSelector("button[type='submit']")
        );
        Thread.sleep(500);
        driver.findElement(By.id("my-profile-auth")).click();
        Thread.sleep(500);
        userPosts = driver.findElements(By.className("post-card"));
        assertEquals(2, userPosts.size());
    }

    @Test
    public void userCanAccessAnothersProfilePage() throws InterruptedException {
        driver.get("http://localhost:8080/posts?user=CamMc");
        Thread.sleep(500);
        assert (driver.findElement(By.id("greeting")).getText().contains("Welcome,"));
        List<WebElement> userPosts = driver.findElements(By.className("post-card"));
        assertEquals(2, userPosts.size());
    }

    @Test
    public void testDeleteButtonRemovesPost() throws InterruptedException {
        String uniqueContent = "selenium-delete-test-" + System.currentTimeMillis();
        WebElement postInput = findPostInput();
        postInput.clear();
        postInput.sendKeys(uniqueContent);

        // Submit the post
        clickFirst(
                By.id("submitPostButton"),
                By.xpath("//button[text()='Post']"),
                By.xpath("//button[text()='Submit']"),
                By.cssSelector("input[type='submit']"),
                By.cssSelector("button[type='submit']")
        );
        Thread.sleep(1500); // Give time for the post to appear and the page to update

        // Verify the post is initially present
        List<WebElement> postCardsBeforeDelete = driver.findElements(By.xpath("//p[contains(text(), '" + uniqueContent + "')]/ancestor::li[contains(@class, 'post-card')]"));
        Assertions.assertFalse(postCardsBeforeDelete.isEmpty(), "Post should be present before deletion.");
        WebElement postCardToDelete = postCardsBeforeDelete.get(0);

        // Find the delete button within that specific post card
        WebElement deleteButton = postCardToDelete.findElement(By.className("delete-post-btn"));
        deleteButton.click();
        Thread.sleep(500); // Give time for the confirmation dialog to appear

        // Accept the confirmation dialog
        driver.switchTo().alert().accept();
        Thread.sleep(1500); // Give time for the deletion to process and UI to update

        // Verify the post is no longer present
        List<WebElement> postCardsAfterDelete = driver.findElements(By.xpath("//p[contains(text(), '" + uniqueContent + "')]/ancestor::li[contains(@class, 'post-card')]"));
        Assertions.assertTrue(postCardsAfterDelete.isEmpty(), "Post should be removed after deletion.");

    }
}