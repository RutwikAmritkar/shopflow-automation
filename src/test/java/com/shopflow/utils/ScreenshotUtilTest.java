package com.shopflow.utils;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ScreenshotUtilTest {

    @Test
    public void sanitizesWindowsUnsafeCharactersAndTruncatesLongNames() {
        String unsafe = "Login: user=\"a/b\\c\" <invalid>?*";
        String sanitized = ScreenshotUtil.sanitizeFilename(unsafe);

        assertThat(sanitized).matches("[a-zA-Z0-9._-]+");
        assertThat(ScreenshotUtil.sanitizeFilename("a".repeat(120))).hasSize(80);
        assertThat(ScreenshotUtil.sanitizeFilename("   ")).isEqualTo("scenario");
    }
}
