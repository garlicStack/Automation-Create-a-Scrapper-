
package demo.wrappers;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Wrappers {

    private static final int DEFAULT_TIMEOUT = 15;

    public static void navigateTo(
            ChromeDriver driver, String url) {

        driver.get(url);
    }

    public static void click(
            ChromeDriver driver, By locator) {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        WebElement element = wait.until(
                ExpectedConditions.elementToBeClickable(locator));

        element.click();
    }

    public static String getText(WebElement element) {
        return element.getText().trim();
    }

    public static List<WebElement> findElements(
            ChromeDriver driver, By locator) {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        return wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
    }

    public static WebElement findElement(
            ChromeDriver driver, By locator) {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static void waitForElements(
            ChromeDriver driver, By locator) {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static boolean isElementPresent(
            WebElement parent, By locator) {

        return !parent.findElements(locator).isEmpty();
    }

    // Wait for AJAX to update the movie table
    public static void waitForAjaxUpdate(
            ChromeDriver driver,
            By locator,
            String previousText) {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        wait.until(d -> {

            JavascriptExecutor js = (JavascriptExecutor) d;

            String currentText = (String) js.executeScript(
                    "var row = document.querySelector(arguments[0]);" +
                    "return row ? row.innerText : null;",
                    "tr.film"
            );

            return currentText != null &&
                    (previousText == null ||
                    !currentText.equals(previousText));
        });
    }

    // Extract all movie details in one JavaScript execution.
    // This avoids StaleElementReferenceException.
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> getOscarMovieRows(
            ChromeDriver driver) {

        WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(DEFAULT_TIMEOUT));

        return wait.until(d -> {

            JavascriptExecutor js = (JavascriptExecutor) d;

            List<Map<String, Object>> rows =
                    (List<Map<String, Object>>) js.executeScript(

                    "return Array.from(document.querySelectorAll('tr.film'))" +
                    ".map(row => {" +

                    "const title = row.querySelector('td.film-title');" +
                    "const nominations = row.querySelector('td.film-nominations');" +
                    "const awards = row.querySelector('td.film-awards');" +
                    "const bestPicture = row.querySelector('td.film-best-picture');" +

                    "return {" +
                    "title: title ? title.innerText.trim() : ''," +
                    "nominations: nominations ? nominations.innerText.trim() : ''," +
                    "awards: awards ? awards.innerText.trim() : ''," +
                    "isWinner: bestPicture ? !!bestPicture.querySelector('.glyphicon-flag') : false" +
                    "};" +
                    "});"
            );

            return rows.isEmpty() ? null : rows;
        });
    }
}
