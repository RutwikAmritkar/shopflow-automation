package com.shopflow.utils;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SensitiveDataMaskerTest {

    @Test
    public void masksKeyValueSecretsAndBearerTokens() {
        String raw = "Login payload password=mySecret123 token:abcXYZ Authorization: Bearer eyJhbGciOiJIUzI1NiJ9";
        String masked = SensitiveDataMasker.mask(raw);

        assertThat(masked)
                .doesNotContain("mySecret123")
                .doesNotContain("abcXYZ")
                .doesNotContain("eyJhbGciOiJIUzI1NiJ9")
                .contains("password=****")
                .contains("token:****")
                .contains("****");
    }

    @Test
    public void masksEmailAddressPreservingDomain() {
        assertThat(SensitiveDataMasker.maskEmail("alice@example.com")).isEqualTo("a****@example.com");
        assertThat(SensitiveDataMasker.maskEmail("a@b.com")).isEqualTo("****");
    }
}
