package com.shopflow.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.nio.file.Path;

/**
 * Page Object for the Contact Us support form.
 */
public class ContactUsPage extends BasePage {

    private final By nameInput = By.cssSelector("input[data-qa='name']");
    private final By emailInput = By.cssSelector("input[data-qa='email']");
    private final By subjectInput = By.cssSelector("input[data-qa='subject']");
    private final By messageInput = By.cssSelector("textarea[data-qa='message']");
    private final By fileUploadInput = By.cssSelector("input[name='upload_file']");
    private final By submitButton = By.cssSelector("input[data-qa='submit-button']");
    private final By successAlert = By.cssSelector(".status.alert-success");

    public ContactUsPage(WebDriver driver) {
        super(driver);
    }

    public ContactUsPage open() {
        navigateTo("/contact_us");
        return this;
    }

    public ContactUsPage attachFile(Path attachment) {
        if (attachment != null) {
            waitForVisible(fileUploadInput).sendKeys(attachment.toAbsolutePath().toString());
        }
        return this;
    }

    public ContactUsPage submitInquiry(String name, String email, String subject, String message) {
        type(nameInput, name);
        type(emailInput, email);
        type(subjectInput, subject);
        type(messageInput, message);
        scrollIntoView(submitButton);
        click(submitButton);
        driver.switchTo().alert().accept();
        return this;
    }

    public String getSuccessMessage() {
        return getText(successAlert);
    }
}
