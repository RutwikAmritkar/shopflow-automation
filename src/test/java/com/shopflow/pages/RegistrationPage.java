package com.shopflow.pages;

import com.shopflow.models.AddressData;
import com.shopflow.models.UserData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the full user account registration form.
 */
public class RegistrationPage extends BasePage {

    private final By accountInfoHeading = By.xpath("//b[contains(.,'Enter Account Information')]");
    private final By titleMrRadio = By.id("id_gender1");
    private final By titleMrsRadio = By.id("id_gender2");
    private final By passwordInput = By.id("password");
    private final By daysDropdown = By.id("days");
    private final By monthsDropdown = By.id("months");
    private final By yearsDropdown = By.id("years");
    private final By firstNameInput = By.id("first_name");
    private final By lastNameInput = By.id("last_name");
    private final By companyInput = By.id("company");
    private final By address1Input = By.id("address1");
    private final By address2Input = By.id("address2");
    private final By countryDropdown = By.id("country");
    private final By stateInput = By.id("state");
    private final By cityInput = By.id("city");
    private final By zipcodeInput = By.id("zipcode");
    private final By mobileNumberInput = By.id("mobile_number");
    private final By createAccountButton = By.cssSelector("button[data-qa='create-account']");

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    public boolean isRegistrationFormDisplayed() {
        return isDisplayed(accountInfoHeading);
    }

    public AccountPage registerUser(UserData user) {
        waitForVisible(accountInfoHeading);
        if ("Mrs".equalsIgnoreCase(user.title())) {
            click(titleMrsRadio);
        } else {
            click(titleMrRadio);
        }
        typeSensitive(passwordInput, user.password());
        selectByVisibleText(daysDropdown, user.birthDay());
        selectByVisibleText(monthsDropdown, user.birthMonth());
        selectByVisibleText(yearsDropdown, user.birthYear());

        AddressData addr = user.address();
        type(firstNameInput, user.firstName());
        type(lastNameInput, user.lastName());
        if (!addr.company().isBlank()) {
            type(companyInput, addr.company());
        }
        type(address1Input, addr.addressLine1());
        if (!addr.addressLine2().isBlank()) {
            type(address2Input, addr.addressLine2());
        }
        selectByVisibleText(countryDropdown, addr.country());
        type(stateInput, addr.state());
        type(cityInput, addr.city());
        type(zipcodeInput, addr.postalCode());
        type(mobileNumberInput, addr.mobileNumber());

        scrollIntoView(createAccountButton);
        click(createAccountButton);
        return new AccountPage(driver);
    }
}
