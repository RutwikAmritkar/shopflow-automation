package com.shopflow.assertions.crosslayer;

import com.shopflow.api.models.response.UserDetailsResponse;
import com.shopflow.models.AddressData;
import com.shopflow.models.UserData;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cross-layer assertions comparing API user profiles against domain UserData and UI addresses.
 */
public final class AccountConsistencyAssertions {

    private AccountConsistencyAssertions() {
    }

    public static void assertApiProfileMatchesUserData(
            UserDetailsResponse.UserProfile apiProfile, UserData expected) {
        assertThat(apiProfile).as("API user profile must not be null").isNotNull();
        assertThat(apiProfile.email()).as("Account email").isEqualToIgnoringCase(expected.email());
        assertThat(apiProfile.firstName()).as("First name").isEqualTo(expected.firstName());
        assertThat(apiProfile.lastName()).as("Last name").isEqualTo(expected.lastName());
        assertThat(apiProfile.country()).as("Country").isEqualTo(expected.address().country());
        assertThat(apiProfile.city()).as("City").isEqualTo(expected.address().city());
        assertThat(apiProfile.state()).as("State").isEqualTo(expected.address().state());
        assertThat(apiProfile.zipcode()).as("Zipcode").isEqualTo(expected.address().postalCode());
    }

    public static void assertUiAddressMatchesUserData(AddressData uiAddress, UserData expected) {
        assertThat(uiAddress.fullName())
                .as("UI checkout address full name")
                .contains(expected.firstName())
                .contains(expected.lastName());
        assertThat(uiAddress.country())
                .as("UI checkout address country")
                .isEqualToIgnoringCase(expected.address().country());
        assertThat(uiAddress.addressLine1())
                .as("UI checkout address line 1")
                .isEqualTo(expected.address().addressLine1());
    }
}
