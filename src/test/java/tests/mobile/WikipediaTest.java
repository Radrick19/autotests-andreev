package tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.mobile.ArticleScreen;
import pages.mobile.HomeScreen;
import pages.mobile.SearchScreen;

import java.net.MalformedURLException;
import java.net.URI;

import static org.testng.Assert.assertEquals;

public class WikipediaTest {
    private AndroidDriver driver;
    private HomeScreen home;

    @BeforeMethod
    public void launchWikipedia() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setUdid(System.getProperty("mobile.udid", "emulator-5554"))
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.*")
                .setNoReset(true)
                .setDisableWindowAnimation(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);

        URI server = URI.create(System.getProperty("mobile.serverUrl", "http://127.0.0.1:4723"));
        driver = new AndroidDriver(server.toURL(), options);
        home = new HomeScreen(driver);
        home.finishWelcomeFlowIfPresent();
    }

    @AfterMethod(alwaysRun = true)
    public void closeWikipedia() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void homeScreenShowsWikipediaSearch() {
        assertEquals(home.searchTabLabel(), "Search", "Search tab on the home screen");
    }

    @Test
    public void searchFindsAnArticleByKeyword() {
        SearchScreen search = home.openSearch();
        search.searchFor("Ada Love");
        assertEquals(search.resultTitle("Ada Lovelace"), "Ada Lovelace", "Matching article in search results");
    }

    @Test
    public void unknownQueryShowsNoResults() {
        SearchScreen search = home.openSearch();
        search.searchFor("zzqwxvplkmnbgfdsr78251");
        assertEquals(search.emptyResultsMessage(), "No results", "Empty search results message");
    }

    @Test
    public void openingSearchResultShowsTheArticleTitle() {
        SearchScreen search = home.openSearch();
        search.searchFor("Alan Turing");
        ArticleScreen article = search.openResult("Alan Turing");
        assertEquals(article.title(), "Alan Turing", "Title of the opened article");
    }
}
