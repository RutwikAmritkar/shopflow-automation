package com.shopflow.models;

import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ModelsTest {

    @Test
    public void userDataMasksPasswordAndEmailInToString() {
        UserData user = UserData.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@example.com")
                .password("SuperSecret99!")
                .build();

        assertThat(user.fullName()).isEqualTo("Jane Doe");
        assertThat(user.toString())
                .doesNotContain("SuperSecret99!")
                .doesNotContain("jane.doe@example.com")
                .contains("password=****")
                .contains("j****@example.com");
    }

    @Test
    public void paymentDataMasksCardNumberAndCvcInToString() {
        PaymentData payment = PaymentData.builder()
                .cardholderName("Test User")
                .cardNumber("4111111111111234")
                .cvc("999")
                .expiry("08", "2029")
                .build();

        assertThat(payment.toString())
                .doesNotContain("4111111111111234")
                .doesNotContain("999")
                .contains("****1234")
                .contains("cvc=***");
    }

    @Test
    public void productDataParsesCurrencyStringsToBigDecimal() {
        assertThat(ProductData.parsePrice("Rs. 500")).isEqualByComparingTo(new BigDecimal("500"));
        assertThat(ProductData.parsePrice("$1,250.50")).isEqualByComparingTo(new BigDecimal("1250.50"));
        assertThatThrownBy(() -> ProductData.parsePrice("N/A"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
