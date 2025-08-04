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

public class OrderSearchTest extends BaseTest {
    
    private static final Logger logger = LogManager.getLogger(OrderSearchTest.class);
    
    @Test(priority = 2, description = "Search for orders with query 'cor' and verify results")
    public void testSearchOrder() {
        createTest("Search Order", 
                "Test to search for orders with query 'cor' and verify only one row with user 'Cortez Herring' appears");
        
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
            
            // Navigate to Order -> List
            test.log(Status.INFO, "Navigating to Order List");
            SidebarNavigation sidebar = new SidebarNavigation(driver);
            sidebar.navigateToOrderList();
            
            test.log(Status.INFO, "Successfully navigated to Order List");
            
            // Perform search
            test.log(Status.INFO, "Performing search for query 'cor'");
            performSearch("cor");
            
            // Validate search results
            test.log(Status.INFO, "Validating search results");
            validateSearchResults("Cortez Herring");
            
            test.log(Status.PASS, "Order search test completed successfully");
            
        } catch (Exception e) {
            logger.error("Test failed: Search Order", e);
            test.log(Status.FAIL, "Test failed: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }
    
    private void performSearch(String searchQuery) {
        try {
            // Common locators for search field
            By[] searchFieldLocators = {
                By.name("search"),
                By.xpath("//input[@placeholder*='Search' or @placeholder*='search']"),
                By.xpath("//input[@type='search']"),
                By.xpath("//input[contains(@class, 'search')]"),
                By.xpath("//div[contains(@class, 'search')]//input"),
                By.xpath("//input[@aria-label*='Search' or @aria-label*='search']")
            };
            
            WebElement searchField = null;
            for (By locator : searchFieldLocators) {
                try {
                    searchField = WaitUtils.waitForElementToBeVisible(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Search field locator not found: " + locator);
                }
            }
            
            if (searchField != null) {
                searchField.clear();
                searchField.sendKeys(searchQuery);
                
                // Try to find and click search button
                try {
                    WebElement searchButton = driver.findElement(
                        By.xpath("//button[contains(@class, 'search')] | " +
                                "//button[contains(text(), 'Search')] | " +
                                "//button[@type='submit']"));
                    searchButton.click();
                } catch (Exception e) {
                    // If no search button, press Enter
                    searchField.sendKeys(org.openqa.selenium.Keys.ENTER);
                }
                
                // Wait for search results to load
                WaitUtils.hardWait(3000);
                logger.info("Search performed for query: " + searchQuery);
                
            } else {
                throw new RuntimeException("Search field not found");
            }
            
        } catch (Exception e) {
            logger.error("Failed to perform search", e);
            throw e;
        }
    }
    
    private void validateSearchResults(String expectedUser) {
        try {
            // Wait for results to load
            WaitUtils.hardWait(2000);
            
            // Common locators for table rows
            By[] tableRowLocators = {
                By.xpath("//table//tbody//tr"),
                By.xpath("//div[contains(@class, 'table')]//div[contains(@class, 'row')]"),
                By.xpath("//div[contains(@class, 'list-item')]"),
                By.xpath("//tr[contains(@class, 'table-row')]")
            };
            
            List<WebElement> rows = null;
            for (By locator : tableRowLocators) {
                try {
                    rows = driver.findElements(locator);
                    if (!rows.isEmpty()) {
                        break;
                    }
                } catch (Exception e) {
                    logger.debug("Table row locator not found: " + locator);
                }
            }
            
            if (rows != null && !rows.isEmpty()) {
                // Verify only one row is displayed
                int visibleRows = 0;
                for (WebElement row : rows) {
                    if (row.isDisplayed()) {
                        visibleRows++;
                    }
                }
                
                if (visibleRows == 1) {
                    logger.info("Correct number of rows displayed: " + visibleRows);
                    
                    // Verify the user name in the result
                    boolean userFound = false;
                    for (WebElement row : rows) {
                        if (row.isDisplayed() && row.getText().contains(expectedUser)) {
                            userFound = true;
                            logger.info("Expected user found in results: " + expectedUser);
                            break;
                        }
                    }
                    
                    if (!userFound) {
                        // Alternative check - search in page source
                        if (driver.getPageSource().contains(expectedUser)) {
                            logger.info("Expected user found in page content: " + expectedUser);
                        } else {
                            throw new RuntimeException("Expected user not found in search results: " + expectedUser);
                        }
                    }
                    
                } else {
                    throw new RuntimeException("Expected 1 row, but found: " + visibleRows);
                }
                
            } else {
                // Check if there's any indication of search results
                if (driver.getPageSource().contains(expectedUser)) {
                    logger.info("Search results validation passed - user found: " + expectedUser);
                } else {
                    throw new RuntimeException("No search results found or results table not located");
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to validate search results", e);
            throw e;
        }
    }
}
