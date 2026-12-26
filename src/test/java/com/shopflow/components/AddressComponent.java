package com.shopflow.components;

import com.shopflow.models.AddressData;
import com.shopflow.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Reusable address box component for delivery and billing address verification on Checkout.
 */
public class AddressComponent extends BasePage {

    private final By containerLocator;
    private final By fullNameLine = By.cssSelector("li.address_firstname");
    private final By addressLines = By.cssSelector("li.address_address1");
    private final By cityStatePostcodeLine = By.cssSelector("li.address_city");
    private final By countryLine = By.cssSelector("li.address_country_name");
    private final By phoneLine = By.cssSelector("li.address_phone");

    public AddressComponent(WebDriver driver, By containerLocator) {
        super(driver);
        this.containerLocator = containerLocator;
    }

    public boolean isDisplayed() {
        return super.isDisplayed(containerLocator);
    }

    public AddressData getAddressData() {
        WebElement root = waitForVisible(containerLocator);
        String fullName = root.findElement(fullNameLine).getText().trim();
        List<WebElement> lines = root.findElements(addressLines);
        String company = !lines.isEmpty() ? lines.get(0).getText().trim() : "";
        String line1 = lines.size() > 1 ? lines.get(1).getText().trim() : "";
        String line2 = lines.size() > 2 ? lines.get(2).getText().trim() : "";
        String cityStateZip = root.findElement(cityStatePostcodeLine).getText().trim();
        String country = root.findElement(countryLine).getText().trim();
        String phone = root.findElement(phoneLine).getText().trim();

        return AddressData.builder()
                .fullName(fullName)
                .company(company)
                .addressLine1(line1)
                .addressLine2(line2)
                .city(cityStateZip)
                .country(country)
                .mobileNumber(phone)
                .build();
    }
}
