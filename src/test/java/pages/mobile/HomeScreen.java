package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomeScreen {
    private static final By SEARCH_TAB =
            By.xpath("//*[@resource-id='org.wikipedia:id/main_nav_bar']//*[@text='Search']");
    private static final By SEARCH_ENTRY = AppiumBy.id("org.wikipedia:id/search_text_view");
    private static final By SEARCH_WIDGET_DISMISS =
            By.xpath("//*[@resource-id='org.wikipedia:id/design_bottom_sheet']//*[@content-desc='Close']");
    private static final By ONBOARDING_FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By PERSONALIZATION_SKIP = By.xpath("//*[@text='Skip']");
    private static final By INTRO_TITLE = By.xpath("//*[@text=\"All the world's knowledge\"]");
    private static final By PRIVACY_TITLE = AppiumBy.accessibilityId("Data & Privacy");
    private static final By LANGUAGES_TITLE = AppiumBy.accessibilityId("Read in more than 300 languages");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public HomeScreen(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void finishWelcomeFlowIfPresent() {
        ExpectedCondition<Boolean> homeVisible = ignored -> homeIsReady();
        wait.until(ExpectedConditions.or(
                homeVisible,
                ExpectedConditions.elementToBeClickable(ONBOARDING_FORWARD),
                ExpectedConditions.elementToBeClickable(PERSONALIZATION_SKIP)));

        if (!driver.findElements(ONBOARDING_FORWARD).isEmpty()) {
            advanceFrom(INTRO_TITLE);
            advanceFrom(PRIVACY_TITLE);
            advanceFrom(LANGUAGES_TITLE);
        }

        wait.until(ExpectedConditions.or(
                homeVisible,
                ExpectedConditions.elementToBeClickable(PERSONALIZATION_SKIP)));

        if (!driver.findElements(PERSONALIZATION_SKIP).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(PERSONALIZATION_SKIP)).click();
        }
        wait.until(homeVisible);
    }

    public String searchTabLabel() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_TAB)).getText();
    }

    public SearchScreen openSearch() {
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_TAB)).click();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.elementToBeClickable(SEARCH_WIDGET_DISMISS),
                ExpectedConditions.elementToBeClickable(SEARCH_ENTRY)));
        if (!driver.findElements(SEARCH_WIDGET_DISMISS).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(SEARCH_WIDGET_DISMISS)).click();
        }
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_ENTRY)).click();
        return new SearchScreen(driver);
    }

    private void advanceFrom(By screenTitle) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(screenTitle));
        wait.until(ExpectedConditions.elementToBeClickable(ONBOARDING_FORWARD)).click();
    }

    private boolean homeIsReady() {
        // Wikipedia can show its seasonal Year in Review screen on a cold launch.
        if (driver.currentActivity().endsWith(".YearInReviewOnboardingActivity")) {
            driver.navigate().back();
            return false;
        }
        return driver.findElements(SEARCH_TAB).stream().anyMatch(element -> element.isDisplayed());
    }
}
