package com.octalogic.pages;

import com.octalogic.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class SidebarNavigation {
    
    private WebDriver driver;
    private static final Logger logger = LogManager.getLogger(SidebarNavigation.class);
    
    // Sidebar menu locators
    private final By userMenuLocator = By.xpath("//nav//a[contains(text(), 'User') or @href*='user']");
    private final By orderMenuLocator = By.xpath("//nav//a[contains(text(), 'Order') or @href*='order']");
    private final By jobMenuLocator = By.xpath("//nav//a[contains(text(), 'Job') or @href*='job']");
    private final By chatMenuLocator = By.xpath("//nav//a[contains(text(), 'Chat') or @href*='chat']");
    private final By fileManagerMenuLocator = By.xpath("//nav//a[contains(text(), 'File Manager') or @href*='file']");
    
    // Submenu locators
    private final By accountSubmenuLocator = By.xpath("//a[contains(text(), 'Account') or @href*='account']");
    private final By listSubmenuLocator = By.xpath("//a[contains(text(), 'List') or @href*='list']");
    
    // Tab locators
    private final By billingTabLocator = By.xpath("//button[contains(text(), 'Billing')] | //div[contains(@class, 'tab')]//span[contains(text(), 'Billing')]");
    
    public SidebarNavigation(WebDriver driver) {
        this.driver = driver;
    }
    
    public void navigateToUserAccount() {
        try {
            logger.info("Navigating to User -> Account");
            
            WebElement userMenu = WaitUtils.waitForElementToBeClickable(driver, userMenuLocator);
            userMenu.click();
            WaitUtils.hardWait(1000);
            
            WebElement accountSubmenu = WaitUtils.waitForElementToBeClickable(driver, accountSubmenuLocator);
            accountSubmenu.click();
            WaitUtils.hardWait(1000);
            
            logger.info("Successfully navigated to User Account");
            
        } catch (Exception e) {
            logger.error("Failed to navigate to User Account", e);
            throw e;
        }
    }
    
    public void navigateToOrderList() {
        try {
            logger.info("Navigating to Order -> List");
            
            WebElement orderMenu = WaitUtils.waitForElementToBeClickable(driver, orderMenuLocator);
            orderMenu.click();
            WaitUtils.hardWait(1000);
            
            WebElement listSubmenu = WaitUtils.waitForElementToBeClickable(driver, listSubmenuLocator);
            listSubmenu.click();
            WaitUtils.hardWait(1000);
            
            logger.info("Successfully navigated to Order List");
            
        } catch (Exception e) {
            logger.error("Failed to navigate to Order List", e);
            throw e;
        }
    }
    
    public void navigateToJobList() {
        try {
            logger.info("Navigating to Job -> List");
            
            WebElement jobMenu = WaitUtils.waitForElementToBeClickable(driver, jobMenuLocator);
            jobMenu.click();
            WaitUtils.hardWait(1000);
            
            WebElement listSubmenu = WaitUtils.waitForElementToBeClickable(driver, listSubmenuLocator);
            listSubmenu.click();
            WaitUtils.hardWait(1000);
            
            logger.info("Successfully navigated to Job List");
            
        } catch (Exception e) {
            logger.error("Failed to navigate to Job List", e);
            throw e;
        }
    }
    
    public void navigateToChat() {
        try {
            logger.info("Navigating to Chat");
            
            WebElement chatMenu = WaitUtils.waitForElementToBeClickable(driver, chatMenuLocator);
            chatMenu.click();
            WaitUtils.hardWait(1000);
            
            logger.info("Successfully navigated to Chat");
            
        } catch (Exception e) {
            logger.error("Failed to navigate to Chat", e);
            throw e;
        }
    }
    
    public void navigateToFileManager() {
        try {
            logger.info("Navigating to File Manager");
            
            WebElement fileManagerMenu = WaitUtils.waitForElementToBeClickable(driver, fileManagerMenuLocator);
            fileManagerMenu.click();
            WaitUtils.hardWait(1000);
            
            logger.info("Successfully navigated to File Manager");
            
        } catch (Exception e) {
            logger.error("Failed to navigate to File Manager", e);
            throw e;
        }
    }
    
    public void openBillingTab() {
        try {
            logger.info("Opening Billing tab");
            
            WebElement billingTab = WaitUtils.waitForElementToBeClickable(driver, billingTabLocator);
            billingTab.click();
            WaitUtils.hardWait(1000);
            
            logger.info("Successfully opened Billing tab");
            
        } catch (Exception e) {
            logger.error("Failed to open Billing tab", e);
            throw e;
        }
    }
}
