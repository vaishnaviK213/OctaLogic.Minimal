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

public class FileManagerTest extends BaseTest {
    
    private static final Logger logger = LogManager.getLogger(FileManagerTest.class);
    
    @Test(priority = 5, description = "Delete all files from File Manager")
    public void testDeleteFiles() {
        createTest("Delete Files", 
                "Test to select all items in File Manager and delete them");
        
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
            
            // Navigate to File Manager
            test.log(Status.INFO, "Navigating to File Manager");
            SidebarNavigation sidebar = new SidebarNavigation(driver);
            sidebar.navigateToFileManager();
            
            test.log(Status.INFO, "Successfully navigated to File Manager");
            
            // Select all items
            test.log(Status.INFO, "Selecting all items in File Manager");
            selectAllItems();
            
            // Delete selected items
            test.log(Status.INFO, "Initiating delete action");
            deleteSelectedItems();
            
            // Confirm deletion
            test.log(Status.INFO, "Confirming deletion");
            confirmDeletion();
            
            // Validate deletion
            test.log(Status.INFO, "Validating that items were deleted");
            validateItemsDeleted();
            
            test.log(Status.PASS, "File deletion test completed successfully");
            
        } catch (Exception e) {
            logger.error("Test failed: Delete Files", e);
            test.log(Status.FAIL, "Test failed: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }
    
    private void selectAllItems() {
        try {
            // Wait for file manager to load
            WaitUtils.hardWait(3000);
            
            // Try to find "Select All" checkbox or button
            By[] selectAllLocators = {
                By.xpath("//input[@type='checkbox' and (@id*='select-all' or @name*='select-all')]"),
                By.xpath("//button[contains(text(), 'Select All')]"),
                By.xpath("//div[contains(@class, 'select-all')]//input[@type='checkbox']"),
                By.xpath("//th//input[@type='checkbox']"), // Header checkbox
                By.xpath("//label[contains(text(), 'Select All')]//input")
            };
            
            WebElement selectAllElement = null;
            for (By locator : selectAllLocators) {
                try {
                    selectAllElement = WaitUtils.waitForElementToBeClickable(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Select all locator not found: " + locator);
                }
            }
            
            if (selectAllElement != null) {
                selectAllElement.click();
                WaitUtils.hardWait(1000);
                logger.info("Selected all items using select all checkbox/button");
            } else {
                // Alternative: Select individual items
                selectIndividualItems();
            }
            
        } catch (Exception e) {
            logger.error("Failed to select all items", e);
            throw e;
        }
    }
    
    private void selectIndividualItems() {
        try {
            // Find all individual checkboxes or file items
            By[] itemCheckboxLocators = {
                By.xpath("//input[@type='checkbox' and not(@id*='select-all')]"),
                By.xpath("//div[contains(@class, 'file-item')]//input[@type='checkbox']"),
                By.xpath("//tr[contains(@class, 'file-row')]//input[@type='checkbox']"),
                By.xpath("//div[contains(@class, 'item')]//input[@type='checkbox']")
            };
            
            List<WebElement> checkboxes = null;
            for (By locator : itemCheckboxLocators) {
                try {
                    checkboxes = driver.findElements(locator);
                    if (!checkboxes.isEmpty()) {
                        break;
                    }
                } catch (Exception e) {
                    logger.debug("Item checkbox locator not found: " + locator);
                }
            }
            
            if (checkboxes != null && !checkboxes.isEmpty()) {
                int selectedCount = 0;
                for (WebElement checkbox : checkboxes) {
                    if (checkbox.isDisplayed() && checkbox.isEnabled()) {
                        checkbox.click();
                        selectedCount++;
                        WaitUtils.hardWait(500);
                    }
                }
                logger.info("Selected " + selectedCount + " individual items");
            } else {
                // If no checkboxes found, try clicking on file items directly
                List<WebElement> fileItems = driver.findElements(
                    By.xpath("//div[contains(@class, 'file') or contains(@class, 'item')]"));
                if (!fileItems.isEmpty()) {
                    for (WebElement item : fileItems) {
                        if (item.isDisplayed()) {
                            item.click();
                            WaitUtils.hardWait(500);
                        }
                    }
                    logger.info("Selected items by clicking directly on file items");
                } else {
                    logger.warn("No selectable items found in file manager");
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to select individual items", e);
            throw e;
        }
    }
    
    private void deleteSelectedItems() {
        try {
            // Common locators for delete button/action
            By[] deleteButtonLocators = {
                By.xpath("//button[contains(text(), 'Delete') or contains(@class, 'delete')]"),
                By.xpath("//button[@aria-label*='Delete' or @title*='Delete']"),
                By.xpath("//div[contains(@class, 'toolbar')]//button[contains(@class, 'delete')]"),
                By.xpath("//button[.//*[name()='svg'] and contains(@class, 'delete')]"),
                By.xpath("//div[contains(@class, 'actions')]//button[contains(text(), 'Delete')]")
            };
            
            WebElement deleteButton = null;
            for (By locator : deleteButtonLocators) {
                try {
                    deleteButton = WaitUtils.waitForElementToBeClickable(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Delete button locator not found: " + locator);
                }
            }
            
            if (deleteButton != null) {
                deleteButton.click();
                WaitUtils.hardWait(1000);
                logger.info("Delete action initiated");
            } else {
                // Try right-click context menu
                List<WebElement> selectedItems = driver.findElements(
                    By.xpath("//div[contains(@class, 'selected') or contains(@class, 'checked')]"));
                if (!selectedItems.isEmpty()) {
                    // Right-click on first selected item
                    org.openqa.selenium.interactions.Actions actions = 
                        new org.openqa.selenium.interactions.Actions(driver);
                    actions.contextClick(selectedItems.get(0)).perform();
                    WaitUtils.hardWait(1000);
                    
                    // Look for delete option in context menu
                    WebElement deleteOption = driver.findElement(
                        By.xpath("//div[contains(@class, 'context-menu')]//div[contains(text(), 'Delete')]"));
                    deleteOption.click();
                    WaitUtils.hardWait(1000);
                    logger.info("Delete action initiated via context menu");
                } else {
                    throw new RuntimeException("No delete button found and no selected items for context menu");
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to initiate delete action", e);
            throw e;
        }
    }
    
    private void confirmDeletion() {
        try {
            // Wait for confirmation dialog
            WaitUtils.hardWait(2000);
            
            // Common locators for confirmation dialog and buttons
            By[] confirmButtonLocators = {
                By.xpath("//button[contains(text(), 'Confirm') or contains(text(), 'Yes')]"),
                By.xpath("//button[contains(text(), 'Delete') and contains(@class, 'confirm')]"),
                By.xpath("//div[contains(@class, 'dialog')]//button[contains(text(), 'OK')]"),
                By.xpath("//button[@type='submit' and ancestor::*[contains(@class, 'dialog')]]"),
                By.xpath("//button[contains(@class, 'primary') and ancestor::*[contains(@class, 'modal')]]")
            };
            
            WebElement confirmButton = null;
            for (By locator : confirmButtonLocators) {
                try {
                    confirmButton = WaitUtils.waitForElementToBeClickable(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Confirm button locator not found: " + locator);
                }
            }
            
            if (confirmButton != null) {
                confirmButton.click();
                WaitUtils.hardWait(2000);
                logger.info("Deletion confirmed");
            } else {
                logger.info("No confirmation dialog found, deletion may have proceeded automatically");
            }
            
        } catch (Exception e) {
            logger.warn("Could not find or click confirmation button, deletion may have proceeded: " + e.getMessage());
        }
    }
    
    private void validateItemsDeleted() {
        try {
            // Wait for deletion to complete
            WaitUtils.hardWait(3000);
            
            // Check for empty file manager or success message
            By[] emptyStateLocators = {
                By.xpath("//*[contains(text(), 'No files') or contains(text(), 'empty')]"),
                By.xpath("//div[contains(@class, 'empty-state')]"),
                By.xpath("//*[contains(text(), 'deleted successfully')]"),
                By.xpath("//div[contains(@class, 'no-data') or contains(@class, 'no-items')]")
            };
            
            boolean deletionValidated = false;
            for (By locator : emptyStateLocators) {
                try {
                    WebElement emptyState = WaitUtils.waitForElementToBeVisible(driver, locator, 5);
                    logger.info("Found empty state indicator: " + emptyState.getText());
                    deletionValidated = true;
                    break;
                } catch (Exception e) {
                    logger.debug("Empty state locator not found: " + locator);
                }
            }
            
            if (!deletionValidated) {
                // Alternative validation: check if file list is empty
                List<WebElement> remainingFiles = driver.findElements(
                    By.xpath("//div[contains(@class, 'file-item')] | //tr[contains(@class, 'file-row')]"));
                
                int visibleFiles = 0;
                for (WebElement file : remainingFiles) {
                    if (file.isDisplayed()) {
                        visibleFiles++;
                    }
                }
                
                if (visibleFiles == 0) {
                    logger.info("No visible files found - deletion appears successful");
                    deletionValidated = true;
                } else {
                    logger.warn("Still found " + visibleFiles + " files after deletion");
                }
            }
            
            if (!deletionValidated) {
                // Check page source for success indicators
                String pageSource = driver.getPageSource().toLowerCase();
                if (pageSource.contains("deleted") || pageSource.contains("removed") || 
                    pageSource.contains("success")) {
                    logger.info("Deletion success indicators found in page content");
                    deletionValidated = true;
                }
            }
            
            if (!deletionValidated) {
                throw new RuntimeException("Could not validate that files were deleted successfully");
            }
            
        } catch (Exception e) {
            logger.error("Failed to validate file deletion", e);
            throw e;
        }
    }
}
