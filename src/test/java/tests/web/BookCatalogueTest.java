package tests.web;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.web.BookPage;
import pages.web.CataloguePage;

import java.time.Duration;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class BookCatalogueTest {
    private static final String FEATURED_BOOK = "A Light in the Attic";
    private static final String TRAVEL_BOOK = "It's Only the Himalayas";

    private WebDriver driver;
    private CataloguePage catalogue;

    @BeforeClass
    public void setupChromeDriver() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeMethod
    public void openCatalogue() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(System.getProperty("web.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        catalogue = new CataloguePage(driver);
        catalogue.open(System.getProperty("web.baseUrl", "https://books.toscrape.com/"));
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void homePageShowsBookCatalogue() {
        assertEquals(catalogue.heading(), "All products", "Catalogue heading");
        List<String> titles = catalogue.bookTitles();
        assertEquals(titles.size(), 20, "Number of books on the first page");
        assertTrue(titles.contains(FEATURED_BOOK), "Expected book is missing from the first page");
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][]{
                {"Travel", TRAVEL_BOOK},
                {"Mystery", "Sharp Objects"}
        };
    }

    @Test(dataProvider = "categories")
    public void categoryMenuShowsMatchingBooks(String category, String expectedBook) {
        catalogue.selectCategory(category);
        assertEquals(catalogue.heading(), category, "Category heading");
        List<String> titles = catalogue.bookTitles();
        assertTrue(titles.contains(expectedBook), "Expected book is missing from " + category);
        assertFalse(titles.contains(FEATURED_BOOK), "An unrelated book is shown in " + category);
    }

    @Test
    public void bookDetailsShowTitlePriceAndAvailability() {
        BookPage book = catalogue.openBook(FEATURED_BOOK);
        assertEquals(book.title(), FEATURED_BOOK, "Book title");
        assertEquals(book.price(), "£51.77", "Book price");
        assertTrue(book.availability().contains("In stock"), "Book should be in stock");
    }

    @Test
    public void bookBreadcrumbReturnsToItsCategory() {
        catalogue.selectCategory("Travel");
        BookPage book = catalogue.openBook(TRAVEL_BOOK);
        CataloguePage category = book.selectBreadcrumb("Travel");
        assertEquals(category.heading(), "Travel", "Breadcrumb destination");
        assertTrue(category.bookTitles().contains(TRAVEL_BOOK), "Book is missing from its category");
    }

    @Test
    public void paginationShowsDifferentBooksAndReturnsToFirstPage() {
        List<String> firstPage = catalogue.bookTitles();
        catalogue.nextPage();
        assertEquals(catalogue.pageNumber(), "Page 2 of 50", "Page after clicking Next");
        assertTrue(catalogue.bookTitles().contains("In Her Wake"), "Expected book is missing from page 2");
        assertFalse(catalogue.bookTitles().contains(FEATURED_BOOK), "A book from page 1 is still shown");

        catalogue.previousPage();
        assertEquals(catalogue.pageNumber(), "Page 1 of 50", "Page after clicking Previous");
        assertEquals(catalogue.bookTitles(), firstPage, "Books after returning to the first page");
    }
}
