package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SearchScreen {
    private static final By SEARCH_INPUT = AppiumBy.id("org.wikipedia:id/search_src_text");
    private static final By RESULTS = AppiumBy.id("org.wikipedia:id/fragment_search_results");
    private static final By NO_RESULTS = text("No results");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public SearchScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public void searchFor(String query) {
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT)).sendKeys(query);
    }

    public String resultTitle(String title) {
        return result(title).getText();
    }

    public String emptyResultsMessage() {
        return wait.until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(
                RESULTS, NO_RESULTS)).get(0).getText();
    }

    public ArticleScreen openResult(String title) {
        result(title).click();
        return new ArticleScreen(driver);
    }

    private WebElement result(String title) {
        return wait.until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(RESULTS, text(title))).get(0);
    }

    private static By text(String value) {
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + escaped + "\")");
    }
}
