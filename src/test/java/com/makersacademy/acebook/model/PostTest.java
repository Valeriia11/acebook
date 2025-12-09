package com.makersacademy.acebook.model;
import com.github.javafaker.Faker;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PostTest {

    WebDriver driver;
    Faker faker;
    String email;

    @BeforeEach
    public void setup() throws InterruptedException {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        faker = new Faker();
        email = faker.name().username() + "@email.com";
        driver.get("http://localhost:8080/");
        driver.findElement(By.linkText("Sign up")).click();
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("P@55qw0rd");
        driver.findElement(By.name("action")).click();
        Thread.sleep(800);
    }

    @AfterEach
    public void tearDown() {
        driver.close();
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

    @Test
    public void TestDataIsPresent() throws InterruptedException {
        String greetingText = driver.findElement(By.id("signed-in")).getText();
        Assert.assertEquals("Signed In", greetingText);
        String bodyText = driver.findElement(By.tagName("body")).getText();
        Assert.assertTrue(bodyText.contains("Happy to be here!"));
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

        Thread.sleep(1000); // wait for post to appear
        String bodyText = driver.findElement(By.tagName("body")).getText();
        Assertions.assertTrue(bodyText.contains(uniqueContent), "Submitted post should appear on the page");
    }

    @Test
    public void testResetButtonClearsTextRAea() throws Exception {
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
}