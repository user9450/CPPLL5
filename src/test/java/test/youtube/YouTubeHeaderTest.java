package test.youtube;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class YouTubeHeaderTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void openYouTube_searchComputer_verifyHeaderDisplayed() {
        // Deschide youtube.com
        driver.get("https://www.youtube.com/");

        handleConsentDialogIfPresent();

        // Caută "computer"
        // Căutăm bara de search a YouTube
        try {
            // Așteptăm inputul de search să fie prezent și utilizabil
            By searchInputBy = By.name("search_query"); // fallback pe nume
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.presenceOfElementLocated(searchInputBy),
                    ExpectedConditions.presenceOfElementLocated(By.id("search"))
            ));

            WebElement searchInput;
            try { searchInput = driver.findElement(searchInputBy); }
            catch (NoSuchElementException e) { searchInput = driver.findElement(By.id("search")); }

            // Trimitem termenul și apăsăm ENTER
            searchInput.click();
            searchInput.clear();
            searchInput.sendKeys("computer");
            searchInput.sendKeys(Keys.ENTER);

        } catch (TimeoutException toe) {
            System.err.println("Nu s-a găsit imediat inputul de căutare: " + toe.getMessage());
        }

        // Verifică dacă antetul YouTube este afișat.
        By mastheadBy = By.tagName("ytd-masthead");

        try {
            WebElement masthead = wait.until(ExpectedConditions.visibilityOfElementLocated(mastheadBy));
            assertTrue(masthead.isDisplayed(), "Antetul YouTube ar trebui să fie vizibil după căutare.");
            System.out.println("Test PASSED: antetul YouTube este afișat.");
        } catch (TimeoutException e) {
            System.err.println("Nu s-a găsit <ytd-masthead> în timp util. Încercăm alt selector...");
            boolean headerFound = false;
            try {
                headerFound = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("masthead-container"))) != null;
            } catch (Exception ignored) {}

            try {
                headerFound = headerFound || wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("header[role='banner']"))) != null;
            } catch (Exception ignored) {}

            assertTrue(headerFound, "Antetul YouTube nu a fost detectat (folosite mai multe fallback-uri)." );
            if (headerFound) System.out.println("Test PASSED via fallback: antet detectat.");
        }
    }

    private void handleConsentDialogIfPresent() {
        try {
            // posibile texte: "AGREE", "Accept all", "I agree"
            By[] consentCandidates = new By[] {
                    By.xpath("//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'agree') or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept')]"),
                    By.xpath("//yt-button-renderer//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept')]")
            };

            for (By by : consentCandidates) {
                try {
                    WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                            .until(ExpectedConditions.elementToBeClickable(by));
                    btn.click();
                    // după ce dăm click, ieșim din metodă
                    return;
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }
}
