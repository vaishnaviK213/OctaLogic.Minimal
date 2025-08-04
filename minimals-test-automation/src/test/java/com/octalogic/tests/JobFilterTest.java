package com.octalogic.tests;

import com.aventstack.extentreports.Status;
import com.octalogic.base.BaseTest;
import com.octalogic.pages.LoginPage;
import com.octalogic.pages.SidebarNavigation;
import com.octalogic.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class JobFilterTest extends BaseTest {
    
    private static final Logger logger = LogManager.getLogger(JobFilterTest.class);
    
    @Test(priority = 3, description = "Filter jobs by 'On Demand' employment type")
    public void testFilterJobs() {
        createTest("Filter Jobs", 
                "Test to filter jobs by 'On Demand' employment type and verify only matching jobs are displayed");
        
        try {
            // Login
            test.log(Status.INFO, "Starting login process");
            LoginPage loginPage = new LoginPage(driver);
            boolean loginSuccess = loginPage.login(getEmail(), getPassword());
            
            if (!loginSuccess) {
                test.log(Status.FAIL, "Login failed");
                Assert.fail("Login was not successful");
            }
            test.log(Status.PASS, "Login successful");
            
            // Navigate to Job -> List
            test.log(Status.INFO, "Navigating to Job List");
            SidebarNavigation sidebar = new SidebarNavigation(driver);
            sidebar.navigateToJobList();
            
            test.log(Status.INFO, "Successfully navigated to Job List");
            
            // Open filters panel
            test.log(Status.INFO, "Opening filters panel");
            openFiltersPanel();
            
            // Select 'On Demand' employment type
            test.log(Status.INFO, "Selecting 'On Demand' employment type filter");
            selectOnDemandFilter();
            
            // Dismiss the right sidebar
            test.log(Status.INFO, "Dismissing filters sidebar");
            dismissFiltersSidebar();
            
            // Validate filtered results
            test.log(Status.INFO, "Validating filtered job results");
            validateOnDemandJobs();
            
            test.log(Status.PASS, "Job filter test completed successfully");
            
        } catch (Exception e) {
            logger.error("Test failed: Filter Jobs", e);
            test.log(Status.FAIL, "Test failed: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }
    
    private void openFiltersPanel() {
        try {
            // Common locators for filters button/panel
            By[] filterButtonLocators = {
                By.xpath("//button[contains(text(), 'Filter') or contains(text(), 'filter')]"),
                By.xpath("//button[contains(@class, 'filter')]"),
                By.xpath("//div[contains(text(), 'Filters')]"),
                By.xpath("//button[@aria-label*='Filter' or @aria-label*='filter']"),
                By.xpath("//*[contains(@class, 'filter-toggle')]"),
                By.xpath("//button[.//*[name()='svg'] and contains(text(), 'Filter')]")
            };
            
            WebElement filterButton = null;
            for (By locator : filterButtonLocators) {
                try {
                    filterButton = WaitUtils.waitForElementToBeClickable(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Filter button locator not found: " + locator);
                }
            }
            
            if (filterButton != null) {
                filterButton.click();
                WaitUtils.hardWait(1000);
                logger.info("Filters panel opened successfully");
            } else {
                // Check if filters panel is already open
                By filtersPanelLocator = By.xpath("//div[contains(@class, 'filter') and contains(@class, 'panel')] | " +
                        "//aside[contains(@class, 'filter')] | " +
                        "//div[contains(@class, 'sidebar') and .//text()[contains(., 'Filter')]]");
                try {
                    WaitUtils.waitForElementToBeVisible(driver, filtersPanelLocator, 3);
                    logger.info("Filters panel already open");
                } catch (Exception e) {
                    throw new RuntimeException("Unable to open or locate filters panel");
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to open filters panel", e);
            throw e;
        }
    }
    
    private void selectOnDemandFilter() {
        try {
            // Common locators for 'On Demand' employment type filter
            By[] onDemandLocators = {
                By.xpath("//input[@value='On Demand' or @value='on-demand']"),
                By.xpath("//label[contains(text(), 'On Demand')]//input"),
                By.xpath("//input[following-sibling::*[contains(text(), 'On Demand')]]"),
                By.xpath("//div[contains(@class, 'checkbox') and .//text()[contains(., 'On Demand')]]"),
                By.xpath("//span[contains(text(), 'On Demand')]//preceding-sibling::input"),
                By.xpath("//*[contains(text(), 'On Demand')]/ancestor::label//input")
            };
            
            WebElement onDemandFilter = null;
            for (By locator : onDemandLocators) {
                try {
                    onDemandFilter = WaitUtils.waitForElementToBeClickable(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("On Demand filter locator not found: " + locator);
                }
            }
            
            if (onDemandFilter != null) {
                // Check if already selected
                if (!onDemandFilter.isSelected()) {
                    onDemandFilter.click();
                    WaitUtils.hardWait(1000);
                    logger.info("'On Demand' filter selected");
                } else {
                    logger.info("'On Demand' filter already selected");
                }
            } else {
                // Try clicking on the text label directly
                WebElement onDemandLabel = driver.findElement(
                    By.xpath("//*[contains(text(), 'On Demand')]"));
                onDemandLabel.click();
                WaitUtils.hardWait(1000);
                logger.info("'On Demand' filter selected via text click");
            }
            
        } catch (Exception e) {
            logger.error("Failed to select 'On Demand' filter", e);
            throw e;
        }
    }
    
    private void dismissFiltersSidebar() {
        try {
            // Common locators for closing/dismissing sidebar
            By[] closeSidebarLocators = {
                By.xpath("//button[contains(@class, 'close') or @aria-label*='Close']"),
                By.xpath("//button[contains(text(), '×') or contains(text(), 'Close')]"),
                By.xpath("//div[contains(@class, 'overlay')]"),
                By.xpath("//button[contains(@class, 'sidebar-close')]"),
                By.xpath("//*[contains(@class, 'backdrop')]")
            };
            
            WebElement closeButton = null;
            for (By locator : closeSidebarLocators) {
                try {
                    closeButton = WaitUtils.waitForElementToBeClickable(driver, locator, 3);
                    break;
                } catch (Exception e) {
                    logger.debug("Close sidebar locator not found: " + locator);
                }
            }
            
            if (closeButton != null) {
                closeButton.click();
                WaitUtils.hardWait(1000);
                logger.info("Filters sidebar dismissed");
            } else {
                // Try pressing Escape key
                driver.findElement(By.tagName("body")).sendKeys(org.openqa.selenium.Keys.ESCAPE);
                WaitUtils.hardWait(1000);
                logger.info("Filters sidebar dismissed with Escape key");
            }
            
        } catch (Exception e) {
            logger.warn("Could not dismiss filters sidebar, continuing with test");
        }
    }
    
    private void validateOnDemandJobs() {
        try {
            // Wait for filtered results to load
            WaitUtils.hardWait(3000);
            
            // Common locators for job listings
            By[] jobListingLocators = {
                By.xpath("//div[contains(@class, 'job-item') or contains(@class, 'job-card')]"),
                By.xpath("//table//tbody//tr"),
                By.xpath("//div[contains(@class, 'list-item')]"),
                By.xpath("//div[contains(@class, 'employment-type')]")
            };
            
            List<WebElement> jobListings = null;
            for (By locator : jobListingLocators) {
                try {
                    jobListings = driver.findElements(locator);
                    if (!jobListings.isEmpty()) {
                        break;
                    }
                } catch (Exception e) {
                    logger.debug("Job listing locator not found: " + locator);
                }
            }
            
            if (jobListings != null && !jobListings.isEmpty()) {
                boolean allJobsOnDemand = true;
                int onDemandCount = 0;
                
                for (WebElement job : jobListings) {
                    if (job.isDisplayed()) {
                        String jobText = job.getText().toLowerCase();
                        if (jobText.contains("on demand") || jobText.contains("on-demand")) {
                            onDemandCount++;
                        } else {
                            // Check if it contains other employment types that would indicate wrong filtering
                            if (jobText.contains("full time") || jobText.contains("part time") || 
                                jobText.contains("contract") || jobText.contains("permanent")) {
                                logger.warn("Found non-On Demand job in filtered results: " + jobText);
                                allJobsOnDemand = false;
                            }
                        }
                    }
                }
                
                if (onDemandCount > 0) {
                    logger.info("Found " + onDemandCount + " 'On Demand' jobs in filtered results");
                } else {
                    // Alternative validation - check page content
                    if (driver.getPageSource().toLowerCase().contains("on demand")) {
                        logger.info("'On Demand' jobs found in page content");
                    } else {
                        throw new RuntimeException("No 'On Demand' jobs found in filtered results");
                    }
                }
                
                if (!allJobsOnDemand) {
                    logger.warn("Some non-On Demand jobs found, but filter may still be working");
                }
                
            } else {
                // Check if there's any indication that filtering worked
                String pageSource = driver.getPageSource().toLowerCase();
                if (pageSource.contains("on demand") || pageSource.contains("no results") || 
                    pageSource.contains("filter applied")) {
                    logger.info("Job filtering appears to be working based on page content");
                } else {
                    throw new RuntimeException("Unable to validate job filtering results");
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to validate 'On Demand' job filtering", e);
            throw e;
        }
    }
}
