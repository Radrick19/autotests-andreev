package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public class CataloguePage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By CATEGORY_MENU = By.cssSelector(".side_categories");
    private static final By BOOK_LINKS = By.cssSelector(".product_pod h3 a");
    private static final By PAGE_NUMBER = By.cssSelector(".pager .current");
    private static final By NEXT_PAGE = By.cssSelector(".pager .next a");
    private static final By PREVIOUS_PAGE = By.cssSelector(".pager .previous a");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CataloguePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String url) {
        driver.get(url);
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING)).getText();
    }

    public void selectCategory(String category) {
        WebElement menu = wait.until(ExpectedConditions.visibilityOfElementLocated(CATEGORY_MENU));
        wait.until(ExpectedConditions.elementToBeClickable(menu.findElement(By.linkText(category)))).click();
    }

    public List<String> bookTitles() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(BOOK_LINKS))
                .stream()
                .map(link -> link.getDomAttribute("title"))
                .collect(Collectors.toList());
    }

    public BookPage openBook(String title) {
        WebElement book = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(BOOK_LINKS))
                .stream()
                .filter(link -> title.equals(link.getDomAttribute("title")))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Book not found in catalogue: " + title));
        wait.until(ExpectedConditions.elementToBeClickable(book)).click();
        return new BookPage(driver);
    }

    public String pageNumber() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_NUMBER)).getText();
    }

    public void nextPage() {
        wait.until(ExpectedConditions.elementToBeClickable(NEXT_PAGE)).click();
    }

    public void previousPage() {
        wait.until(ExpectedConditions.elementToBeClickable(PREVIOUS_PAGE)).click();
    }
}
