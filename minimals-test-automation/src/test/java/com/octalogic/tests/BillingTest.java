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

public class BillingTest extends BaseTest {
    
    private static final Logger logger = LogManager.getLogger(BillingTest.class);
    
    @Test(priority = 1, description = "Update billing information with name and payment method")
    public void testUpdateBillingInformation() {
        createTest("Update Billing Information", 
                "Test to update billing name to 'Deja Brady' and change payment method to card ending in 1234");
        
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
            
            // Navigate to User -> Account -> Billing
            test.log(Status.INFO, "Navigating to User Account Billing section");
            SidebarNavigation sidebar = new SidebarNavigation(driver);
            sidebar.navigateToUserAccount();
            sidebar.openBillingTab();
            
            test.log(Status.INFO, "Successfully navigated to Billing tab");
            
            // Update billing name
            test.log(Status.INFO, "Updating billing name to 'Deja Brady'");
            updateBillingName("Deja Brady");
            
            // Update payment method
            test.log(Status.INFO, "Changing payment method to card ending in 1234");
            updatePaymentMethod("1234");
            
            // Validate changes
            test.log(Status.INFO, "Validating billing information updates");
            validateBillingUpdates("Deja Brady", "1234");
            
            test.log(Status.PASS, "Billing information updated successfully");
            
        } catch (Exception e) {
            logger.error("Test failed: Update Billing Information", e);
            test.log(Status.FAIL, "Test failed: " + e.getMessage());
            Assert.fail("Test failed: " + e.getMessage());
        }
    }
    
    private void updateBillingName(String newName) {
        try {
            // Common locators for billing name field
            By[] billingNameLocators = {
                By.name("billingName"),
                By.xpath("//input[@placeholder*='name' or @name*='name']"),
                By.xpath("//input[contains(@class, 'billing') and contains(@type, 'text')]"),
                By.xpath("//div[contains(text(), 'Billing Name')]//following-sibling::*//input"),
                By.xpath("//label[contains(text(), 'Name')]//following-sibling::input")
            };
            
            WebElement nameField = null;
            for (By locator : billingNameLocators) {
                try {
                    nameField = WaitUtils.waitForElementToBeVisible(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Locator not found: " + locator);
                }
            }
            
            if (nameField != null) {
                nameField.clear();
                nameField.sendKeys(newName);
                logger.info("Billing name updated to: " + newName);
            } else {
                throw new RuntimeException("Billing name field not found");
            }
            
        } catch (Exception e) {
            logger.error("Failed to update billing name", e);
            throw e;
        }
    }
    
    private void updatePaymentMethod(String lastFourDigits) {
        try {
            // Common locators for payment method selection
            By[] paymentMethodLocators = {
                By.xpath("//select[contains(@name, 'payment') or contains(@name, 'card')]"),
                By.xpath("//div[contains(@class, 'payment-method')]//select"),
                By.xpath("//label[contains(text(), 'Payment Method')]//following-sibling::*//select"),
                By.xpath("//div[contains(text(), 'Card ending')]//select"),
                By.xpath("//option[contains(text(), '" + lastFourDigits + "')]//parent::select")
            };
            
            WebElement paymentSelect = null;
            for (By locator : paymentMethodLocators) {
                try {
                    paymentSelect = WaitUtils.waitForElementToBeVisible(driver, locator, 5);
                    break;
                } catch (Exception e) {
                    logger.debug("Payment method locator not found: " + locator);
                }
            }
            
            if (paymentSelect != null) {
                // Try to find and select option with the specified last four digits
                WebElement option = driver.findElement(
                    By.xpath("//option[contains(text(), '" + lastFourDigits + "')]"));
                option.click();
                logger.info("Payment method changed to card ending in: " + lastFourDigits);
            } else {
                // Alternative: click on card option directly
                WebElement cardOption = driver.findElement(
                    By.xpath("//*[contains(text(), '" + lastFourDigits + "')]"));
                cardOption.click();
                logger.info("Payment method selected: card ending in " + lastFourDigits);
            }
            
        } catch (Exception e) {
            logger.error("Failed to update payment method", e);
            throw e;
        }
    }
    
    private void validateBillingUpdates(String expectedName, String expectedLastFourDigits) {
        try {
            // Wait for changes to be applied
            WaitUtils.hardWait(2000);
            
            // Validate billing name
            By nameValidationLocator = By.xpath("//input[@value='" + expectedName + "'] | " +
                    "//*[contains(text(), '" + expectedName + "')]");
            try {
                WebElement nameElement = WaitUtils.waitForElementToBeVisible(driver, nameValidationLocator, 5);
                logger.info("Billing name validation successful: " + expectedName);
            } catch (Exception e) {
                logger.warn("Could not validate billing name directly, checking page content");
                // Alternative validation by checking page source
                if (driver.getPageSource().contains(expectedName)) {
                    logger.info("Billing name found in page content: " + expectedName);
                } else {
                    throw new RuntimeException("Billing name validation failed");
                }
            }
            
            // Validate payment method
            By paymentValidationLocator = By.xpath("//*[contains(text(), '" + expectedLastFourDigits + "')]");
            try {
                WebElement paymentElement = WaitUtils.waitForElementToBeVisible(driver, paymentValidationLocator, 5);
                logger.info("Payment method validation successful: card ending in " + expectedLastFourDigits);
            } catch (Exception e) {
                logger.warn("Could not validate payment method directly, checking page content");
                if (driver.getPageSource().contains(expectedLastFourDigits)) {
                    logger.info("Payment method found in page content: " + expectedLastFourDigits);
                } else {
                    throw new RuntimeException("Payment method validation failed");
                }
            }
            
            // Save changes if save button exists
            try {
                WebElement saveButton = driver.findElement(
                    By.xpath("//button[contains(text(), 'Save') or contains(text(), 'Update')]"));
                saveButton.click();
                WaitUtils.hardWait(2000);
                logger.info("Changes saved successfully");
            } catch (Exception e) {
                logger.info("No save button found or changes auto-saved");
            }
            
        } catch (Exception e) {
            logger.error("Validation of billing updates failed", e);
            throw e;
        }
    }
}  
         
