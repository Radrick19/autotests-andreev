package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");
    private static final By BREADCRUMBS = By.cssSelector(".breadcrumb");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public BookPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String title() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(TITLE)).getText();
    }

    public String price() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PRICE)).getText();
    }

    public String availability() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(AVAILABILITY)).getText();
    }

    public CataloguePage selectBreadcrumb(String category) {
        WebElement link = wait.until(
                ExpectedConditions.presenceOfNestedElementLocatedBy(BREADCRUMBS, By.linkText(category)));
        wait.until(ExpectedConditions.elementToBeClickable(link)).click();
        return new CataloguePage(driver);
    }
}
