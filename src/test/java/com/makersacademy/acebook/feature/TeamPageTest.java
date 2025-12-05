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


// create one istance test class for all tests

@TestInstance(TestInstance.Lifecycle.PER_CLASS)


public class TeamPageTest {

    private WebDriver driver;
    private Faker faker;
    private String testEmail;

    @BeforeEach
    public void setupOnce() {
        System.setProperty("webdriver.chrome.driver", "/opt/homebrew/bin/chromedriver");
        driver = new ChromeDriver();
        faker = new Faker();

     //create email once

     testEmail = faker.name().username() + "@email.com";

     // sing up once

        driver.get("http://localhost:8080/");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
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
    public void teamPageLoadsCorrectly() throws InterruptedException {
        driver.navigate().to("http://localhost:8080/team");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

         WebElement subtitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("team-subtitle")));


        assertEquals("our team", subtitle.getText().trim().toLowerCase());
    }

    @Test
    public void teamIntroCardContentIsCorrect() {

        driver.get("http://localhost:8080/team");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement introText = driver.findElement(By.className("team-title"));
        String text = introText.getText();

        assertTrue(text.contains("Ice Tiger Team"));
    }

    @Test
    public void fourTeamMembersAreDisplayed() {
        driver.get("http://localhost:8080/team");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        List<WebElement> members = driver.findElements(By.className("card"));

        assertEquals(5, members.size());
    }

    @Test
    public void eachMemberCardHasNameRoleAndDescription() {

        var members = driver.findElements(By.className("card"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        for (WebElement card : members) {

            WebElement name = card.findElement(By.className("name"));
            WebElement role = card.findElement(By.className("role"));
            WebElement description = card.findElement(By.tagName("p"));

            assertFalse(name.getText().isEmpty());
            assertFalse(role.getText().isEmpty());
            assertFalse(description.getText().isEmpty());
        }
    }

    @Test
    public void generalContactsAreDisplayed() {

        driver.navigate().to("http://localhost:8080/team");

// Print page source for debugging
        String source = driver.getPageSource();
        System.out.println("=== PAGE SOURCE ===");
        System.out.println(source);

// DEBUG assert: make sure we're on the right page
        assertTrue(source.toLowerCase().contains("our team"));

// Check General Contacts text
        assertTrue(source.contains("General Contacts"));

// Check email
        assertTrue(source.contains("tiger.team@icetiger.com"));

// Check phone number
        assertTrue(source.contains("+440000044441"));
    }
}
