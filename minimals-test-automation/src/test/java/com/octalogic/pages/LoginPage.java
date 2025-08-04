package com.octalogic.pages;

import com.octalogic.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage {
    
    private WebDriver driver;
    private static final Logger logger = LogManager.getLogger(LoginPage.class);
    
    // Page elements
    @FindBy(name = "email")
    private WebElement emailField;
    
    @FindBy(name = "password")
    private WebElement passwordField;
    
    @FindBy(xpath = "//button[@type='submit']")
    private WebElement loginButton;
    
    @FindBy(xpath = "//div[contains(@class, 'alert') or contains(@class, 'error')]")
    private WebElement errorMessage;
    
    // Alternative locators (in case @FindBy doesn't work)
    private final By emailLocator = By.name("email");
    private final By passwordLocator = By.name("password");
    private final By loginButtonLocator = By.xpath("//button[@type='submit']");
    private final By dashboardLocator = By.xpath("//nav[@class='drawer'] | //div[contains(@class, 'sidebar')]");
    
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }
    
    public void enterEmail(String email) {
        try {
            WebElement emailElement = WaitUtils.waitForElementToBeVisible(driver, emailLocator);
            emailElement.clear();
            emailElement.sendKeys(email);
            logger.info("Email entered: " + email);
        } catch (Exception e) {
            logger.error("Failed to enter email", e);
            throw e;
        }
    }
    
    public void enterPassword(String password) {
        try {
            WebElement passwordElement = WaitUtils.waitForElementToBeVisible(driver, passwordLocator);
            passwordElement.clear();
            passwordElement.sendKeys(password);
            logger.info("Password entered");
        } catch (Exception e) {
            logger.error("Failed to enter password", e);
            throw e;
        }
    }
    
    public void clickLoginButton() {
        try {
            WebElement loginBtn = WaitUtils.waitForElementToBeClickable(driver, loginButtonLocator);
            loginBtn.click();
            logger.info("Login button clicked");
        } catch (Exception e) {
            logger.error("Failed to click login button", e);
            throw e;
        }
    }
    
    public boolean isLoginSuccessful() {
        try {
            // Wait for dashboard/sidebar to appear
            WaitUtils.waitForElementToBeVisible(driver, dashboardLocator, 10);
            logger.info("Login successful - dashboard visible");
            return true;
        } catch (Exception e) {
            logger.warn("Login may have failed - dashboard not visible");
            return false;
        }
    }
    
    public String getErrorMessage() {
        try {
            WebElement error = WaitUtils.waitForElementToBeVisible(driver, 
                    By.xpath("//div[contains(@class, 'alert') or contains(@class, 'error')]"), 5);
            return error.getText();
        } catch (Exception e) {
            logger.info("No error message found");
            return "";
        }
    }
    
    public boolean login(String email, String password) {
        try {
            logger.info("Attempting to login with email: " + email);
            
            // Wait for page to load
            WaitUtils.hardWait(2000);
            
            enterEmail(email);
            enterPassword(password);
            clickLoginButton();
            
            // Wait for login to process
            WaitUtils.hardWait(3000);
            
            boolean success = isLoginSuccessful();
            if (success) {
                logger.info("Login completed successfully");
            } else {
                logger.warn("Login may have failed");
            }
            
            return success;
        } catch (Exception e) {
            logger.error("Login process failed", e);
            return false;
        }
    }
}
