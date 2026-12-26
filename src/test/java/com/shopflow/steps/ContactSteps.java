package com.shopflow.steps;

import com.shopflow.driver.DriverFactory;
import com.shopflow.pages.ContactUsPage;
import com.shopflow.utils.TestDataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class ContactSteps {

    private ContactUsPage contactUsPage() {
        return new ContactUsPage(DriverFactory.getDriver());
    }

    @Given("I open the Contact Us page")
    public void i_open_the_contact_us_page() {
        contactUsPage().open();
    }

    @When("I submit a support inquiry with a generated attachment")
    public void i_submit_a_support_inquiry_with_a_generated_attachment() throws IOException {
        Path tempFile = Files.createTempFile("shopflow-support-", ".txt");
        try {
            Files.writeString(tempFile, "Automated support attachment generated for Contact Us verification.");
            contactUsPage()
                    .attachFile(tempFile)
                    .submitInquiry(
                            "ShopFlow QA",
                            TestDataFactory.uniqueEmail("support"),
                            "Order Inquiry",
                            "Automated verification inquiry with file attachment.");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @Then("I should see the contact confirmation {string}")
    public void i_should_see_the_contact_confirmation(String expectedMessage) {
        assertThat(contactUsPage().getSuccessMessage())
                .as("Expected Contact Us submission success message")
                .contains(expectedMessage);
    }
}
