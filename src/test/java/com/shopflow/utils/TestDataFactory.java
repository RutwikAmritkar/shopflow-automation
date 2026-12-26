package com.shopflow.utils;

import com.shopflow.models.AddressData;
import com.shopflow.models.PaymentData;
import com.shopflow.models.UserData;
import net.datafaker.Faker;

import java.util.UUID;

/**
 * Parallel-safe dynamic test data generator powered by Datafaker.
 */
public final class TestDataFactory {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);

    private TestDataFactory() {
    }

    public static String uniqueEmail(String prefix) {
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        return prefix + "." + token + "@shopflow-test.example.com";
    }

    public static AddressData randomAddress() {
        Faker faker = FAKER.get();
        return AddressData.builder()
                .company(faker.company().name())
                .addressLine1(faker.address().streetAddress())
                .addressLine2("Suite " + faker.number().numberBetween(100, 999))
                .country("United States")
                .state(faker.address().state())
                .city(faker.address().city())
                .postalCode(faker.address().zipCode())
                .mobileNumber("555" + faker.number().digits(7))
                .build();
    }

    public static UserData randomUser() {
        Faker faker = FAKER.get();
        String firstName = faker.name().firstName().replaceAll("[^a-zA-Z]", "");
        String lastName = faker.name().lastName().replaceAll("[^a-zA-Z]", "");
        if (firstName.isEmpty()) {
            firstName = "Alex";
        }
        if (lastName.isEmpty()) {
            lastName = "Taylor";
        }
        return UserData.builder()
                .title("Mr")
                .firstName(firstName)
                .lastName(lastName)
                .email(uniqueEmail("user"))
                .password("SfPass!" + faker.number().digits(6))
                .dateOfBirth("15", "May", "1994")
                .address(randomAddress())
                .build();
    }

    public static PaymentData syntheticPayment(String cardholderName) {
        return PaymentData.builder()
                .cardholderName(cardholderName)
                .cardNumber("4111111111111111")
                .cvc("123")
                .expiry("12", "2029")
                .build();
    }
}
