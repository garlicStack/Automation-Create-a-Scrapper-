
package demo;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;

import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.util.logging.Level;

import demo.wrappers.Wrappers;

public class TestCases {

    ChromeDriver driver;

    private static final String BASE_URL =
            "https://www.scrapethissite.com/pages/forms/";

    /*
     * Safely convert String to Integer.
     * Empty values are stored as 0.
     */
    private int safeParseInt(String value) {

        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        return Integer.parseInt(value.trim());
    }

    /*
     * Browser initialization
     */
    @BeforeTest
    public void startBrowser() {

        System.setProperty(
                "java.util.logging.config.file",
                "logging.properties"
        );

        ChromeOptions options = new ChromeOptions();

        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);

        options.setCapability("goog:loggingPrefs", logs);

        options.addArguments("--remote-allow-origins=*");

        System.setProperty(
                ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY,
                "build/chromedriver.log"
        );

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        }

        /*
        * TEST CASE 01:z
        * Hockey Teams Web Scraping
        */
        @Test
        public void testCase01() {

            ArrayList<HashMap<String, Object>> hockeyTeamData =
                    new ArrayList<>();

            try {

                // Open main website
                Wrappers.navigateTo(
                        driver,
                        "https://www.scrapethissite.com/pages/"
                );

                // Click Hockey Teams
                Wrappers.click(
                        driver,
                        By.linkText(
                                "Hockey Teams: Forms, Searching and Pagination"
                        )
                );

                // Iterate through 4 pages
                for (int page = 1; page <= 4; page++) {

                    Wrappers.navigateTo(
                            driver,
                            BASE_URL + "?page_num=" + page
                    );

                    List<WebElement> teams =
                            Wrappers.findElements(
                                    driver,
                                    By.cssSelector("tr.team")
                            );

                    for (WebElement team : teams) {

                        String teamName = Wrappers.getText(
                                team.findElement(
                                        By.cssSelector("td.name")
                                )
                        );

                        String year = Wrappers.getText(
                                team.findElement(
                                        By.cssSelector("td.year")
                                )
                        );

                        String winPercentageText = Wrappers.getText(
                                team.findElement(
                                        By.cssSelector("td.pct")
                                )
                        );

                        double winPercentage =
                                Double.parseDouble(winPercentageText);

                        // Filter teams with Win % below 0.40
                        if (winPercentage < 0.40) {

                            HashMap<String, Object> teamDetails =
                                    new HashMap<>();

                            teamDetails.put(
                                    "Epoch Time of Scrape",
                                    System.currentTimeMillis() / 1000
                            );

                            teamDetails.put("Team Name", teamName);
                            teamDetails.put("Year", year);
                            teamDetails.put("Win %", winPercentage);

                            hockeyTeamData.add(teamDetails);
                        }
                    }
                }

                // Generate Hockey JSON file
                ObjectMapper mapper = new ObjectMapper();

                mapper.enable(
                        SerializationFeature.INDENT_OUTPUT
                );

                File outputFile =
                        new File("hockey-team-data.json");

                mapper.writeValue(outputFile, hockeyTeamData);

                Assert.assertTrue(
                        outputFile.exists(),
                        "Hockey JSON file was not generated"
                );

                Assert.assertTrue(
                        outputFile.length() > 0,
                        "Hockey JSON file is empty"
                );

                System.out.println(
                        "Hockey records: " + hockeyTeamData.size()
                );

            } catch (Exception e) {

                throw new RuntimeException(
                        "Hockey Teams scraping failed", e
                );
            }
        }

        /*
        * TEST CASE 02:
        * Oscar Winning Films AJAX and JavaScript
        */
        
    
    @Test
    public void testCase02() {

        ArrayList<HashMap<String, Object>> oscarData =
                new ArrayList<>();

        try {

            // Open main website
            Wrappers.navigateTo(
                    driver,
                    "https://www.scrapethissite.com/pages/"
            );

            // Click Oscar Winning Films
            Wrappers.click(
                    driver,
                    By.linkText(
                            "Oscar Winning Films: AJAX and Javascript"
                    )
            );

            // Find all available years
            List<WebElement> yearElements =
                    Wrappers.findElements(
                            driver,
                            By.cssSelector("a.year-link")
                    );

            ArrayList<String> years = new ArrayList<>();

            for (WebElement element : yearElements) {

                String year = Wrappers.getText(element);

                if (year.matches("\\d{4}")) {
                    years.add(year);
                }
            }

            Assert.assertFalse(
                    years.isEmpty(),
                    "No Oscar years found"
            );

            By movieRows = By.cssSelector("tr.film");

            // Iterate through all available years
            for (String year : years) {

                // Capture previous table content
                List<WebElement> existingRows =
                        driver.findElements(movieRows);

                String previousText = existingRows.isEmpty()
                        ? null
                        : existingRows.get(0).getText();

                // Click the year
                Wrappers.click(
                        driver,
                        By.id(year)
                );

                // Wait for AJAX update
                Wrappers.waitForAjaxUpdate(
                        driver,
                        movieRows,
                        previousText
                );

                // Get fresh movie data without WebElement references
                List<Map<String, Object>> movies =
                        Wrappers.getOscarMovieRows(driver);

                // Collect top 5 movies
                int limit = Math.min(5, movies.size());

                for (int i = 0; i < limit; i++) {

                    Map<String, Object> movie = movies.get(i);

                    String title = String.valueOf(
                            movie.get("title")
                    );

                    String nomination = String.valueOf(
                            movie.get("nominations")
                    );

                    String awards = String.valueOf(
                            movie.get("awards")
                    );

                    boolean isWinner = Boolean.TRUE.equals(
                            movie.get("isWinner")
                    );

                    // Create movie HashMap
                    HashMap<String, Object> movieDetails =
                            new HashMap<>();

                    movieDetails.put(
                            "Epoch Time of Scrape",
                            System.currentTimeMillis() / 1000
                    );

                    movieDetails.put(
                            "Year",
                            Integer.parseInt(year)
                    );

                    movieDetails.put(
                            "Title",
                            title
                    );

                    movieDetails.put(
                            "Nomination",
                            safeParseInt(nomination)
                    );

                    movieDetails.put(
                            "Awards",
                            safeParseInt(awards)
                    );

                    movieDetails.put(
                            "isWinner",
                            isWinner
                    );

                    oscarData.add(movieDetails);
                }
            }

            // Create output folder
            Path outputDirectory = Paths.get("output");

            Files.createDirectories(outputDirectory);

            // Generate JSON file
            Path jsonPath = outputDirectory.resolve(
                    "oscar-winner-data.json"
            );

            ObjectMapper mapper = new ObjectMapper();

            mapper.enable(
                    SerializationFeature.INDENT_OUTPUT
            );

            mapper.writeValue(
                    jsonPath.toFile(),
                    oscarData
            );

            // TestNG assertions
            Assert.assertTrue(
                    Files.exists(jsonPath),
                    "Oscar JSON file does not exist"
            );

            Assert.assertTrue(
                    Files.size(jsonPath) > 0,
                    "Oscar JSON file is empty"
            );

            Assert.assertFalse(
                    oscarData.isEmpty(),
                    "Oscar movie data is empty"
            );

            System.out.println(
                    "Total Oscar records: " + oscarData.size()
            );

            System.out.println(
                    "Oscar JSON generated at: " +
                    jsonPath.toAbsolutePath()
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Oscar Winning Films scraping failed", e
            );
        }
    }



    /*
     * Close browser after test execution
     */
    @AfterTest
    public void endTest() {

        if (driver != null) {
            driver.quit();
        }
    }
}
