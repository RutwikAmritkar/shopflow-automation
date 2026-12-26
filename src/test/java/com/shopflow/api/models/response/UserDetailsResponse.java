package com.shopflow.api.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Deserialized response for /getUserDetailByEmail.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDetailsResponse(
        @JsonProperty("responseCode") int responseCode,
        @JsonProperty("user") UserProfile user
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfile(
            @JsonProperty("id") int id,
            @JsonProperty("name") String name,
            @JsonProperty("email") String email,
            @JsonProperty("title") String title,
            @JsonProperty("birth_day") String birthDay,
            @JsonProperty("birth_month") String birthMonth,
            @JsonProperty("birth_year") String birthYear,
            @JsonProperty("first_name") String firstName,
            @JsonProperty("last_name") String lastName,
            @JsonProperty("company") String company,
            @JsonProperty("address1") String address1,
            @JsonProperty("address2") String address2,
            @JsonProperty("country") String country,
            @JsonProperty("state") String state,
            @JsonProperty("city") String city,
            @JsonProperty("zipcode") String zipcode
    ) {
    }
}
