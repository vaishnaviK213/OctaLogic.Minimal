package com.octalogic.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.octalogic.utils.ConfigReader;
import com.octalogic.utils.DriverManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

import java.time.Duration;

public class BaseTest {
    
    protected WebDriver driver;
    protected static ExtentReports extent;
    protected ExtentTest test;
    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    
    private static final String BASE_URL = "https://minimals.cc/";
    private static final String EMAIL = "demo@minimals.cc";
    private static final String PASSWORD = "@2Minimal";
    
    @BeforeSuite
    public void setupSuite() {
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter("test-output/extent-report.html");
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        
        sparkReporter.config().setDocumentTitle("Minimals Test Automation Report");
        sparkReporter.config().setReportName("Test Execution Report");
        
        logger.info("Test suite setup completed");
    }
    
    @BeforeMethod
    @Parameters("browser")
    public void setup(@Optional("chrome") String browser) {
        logger.info("Setting up test environment");
        
        // Setup WebDriver using WebDriverManager
        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                break;
            default:
                WebDriverManager.chromedriver().setup();
        }
        
        driver = DriverManager.getDriver(browser);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        
        // Navigate to base URL and login
        navigateAndLogin();
        
        logger.info("Browser setup completed: " + browser);
    }
    
    private void navigateAndLogin() {
        logger.info("Navigating to: " + BASE_URL);
        driver.get(BASE_URL);
        
        // Login logic will be implemented in LoginPage
        try {
            Thread.sleep(2000); // Wait for page to load
            // Login implementation will be done through Page Object Model
        } catch (InterruptedException e) {
            logger.error("Thread interrupted during login wait", e);
        }
    }
    
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            logger.info("Closing browser");
            driver.quit();
        }
    }
    
    @AfterSuite
    public void tearDownSuite() {
        if (extent != null) {
            extent.flush();
        }
        logger.info("Test suite execution completed");
    }
    
    protected void createTest(String testName, String description) {
        test = extent.createTest(testName, description);
        logger.info("Created test: " + testName);
    }
    
    // Getters for test data
    protected String getBaseUrl() {
        return BASE_URL;
    }
    
    protected String getEmail() {
        return EMAIL;
    }
    
    protected String getPassword() {
        return PASSWORD;
    }
}
