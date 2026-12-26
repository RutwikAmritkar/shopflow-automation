package com.shopflow.utils;

import com.shopflow.models.PaymentData;
import com.shopflow.models.UserData;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TestDataFactoryTest {

    @Test
    public void generatesUniqueParallelSafeUsers() {
        UserData first = TestDataFactory.randomUser();
        UserData second = TestDataFactory.randomUser();

        assertThat(first.email()).isNotEqualTo(second.email());
        assertThat(first.password()).isNotBlank();
        assertThat(first.address().country()).isEqualTo("United States");
    }

    @Test
    public void generatesSyntheticPaymentWithMaskedToString() {
        PaymentData payment = TestDataFactory.syntheticPayment("Jane Tester");

        assertThat(payment.cardholderName()).isEqualTo("Jane Tester");
        assertThat(payment.toString()).contains("****1111").doesNotContain("123");
    }
}
