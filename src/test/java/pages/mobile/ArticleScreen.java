package pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ArticleScreen {
    // The accessible WebView exposes the article heading as its first non-empty text node.
    private static final By ARTICLE_HEADING = By.xpath(
            "(//*[@resource-id='org.wikipedia:id/page_contents_container']"
                    + "//android.webkit.WebView[normalize-space(@text) != '']"
                    + "//android.widget.TextView[normalize-space(@text) != ''])[1]");

    private final WebDriverWait wait;

    public ArticleScreen(AndroidDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    public String title() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_HEADING)).getText();
    }
}
