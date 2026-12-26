package com.shopflow.driver;

import com.shopflow.config.BrowserType;
import com.shopflow.context.ScenarioContext;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DriverAndGridUnitTest {

    @Test
    public void browserOptionsFactoryBuildsTypedOptionsPerBrowser() {
        Path dl = Path.of("target", "downloads", "s1");

        assertThat(BrowserOptionsFactory.build(BrowserType.CHROME, true, dl))
                .isInstanceOf(ChromeOptions.class);
        assertThat(BrowserOptionsFactory.build(BrowserType.FIREFOX, true, dl))
                .isInstanceOf(FirefoxOptions.class);
        assertThat(BrowserOptionsFactory.build(BrowserType.EDGE, true, dl))
                .isInstanceOf(EdgeOptions.class);
    }

    @Test
    public void parsesSeleniumGrid4StatusJson() throws Exception {
        String readyJson = """
                {
                  "value": {
                    "ready": true,
                    "message": "Selenium Grid ready.",
                    "nodes": [
                      {
                        "id": "node-1",
                        "slots": [
                          { "stereotype": { "browserName": "chrome" } },
                          { "stereotype": { "browserName": "MicrosoftEdge" } }
                        ]
                      }
                    ]
                  }
                }
                """;
        GridHealthChecker.GridStatus status = GridHealthChecker.parseStatusJson(readyJson);
        assertThat(status.ready()).isTrue();
        assertThat(status.nodeCount()).isEqualTo(1);
        assertThat(GridHealthChecker.supportsBrowser(status, BrowserType.CHROME)).isTrue();
        assertThat(GridHealthChecker.supportsBrowser(status, BrowserType.EDGE)).isTrue();
        assertThat(GridHealthChecker.supportsBrowser(status, BrowserType.FIREFOX)).isFalse();
    }

    @Test
    public void uninitializedDriverAccessFailsFastAndQuitIsSafe() {
        DriverFactory.quitDriver();
        assertThat(DriverFactory.hasDriver()).isFalse();
        assertThatThrownBy(DriverFactory::getDriver)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("WebDriver is not initialized");
    }

    @Test
    public void concurrentThreadsMaintainIsolatedScenarioContexts() throws Exception {
        Set<String> scenarioIds = ConcurrentHashMap.newKeySet();
        CountDownLatch latch = new CountDownLatch(2);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 2; i++) {
                pool.submit(() -> {
                    ScenarioContext ctx = new ScenarioContext();
                    scenarioIds.add(ctx.getScenarioId());
                    latch.countDown();
                });
            }
            assertThat(latch.await(5, TimeUnit.SECONDS)).isTrue();
        }
        assertThat(scenarioIds).hasSize(2);
    }
}
