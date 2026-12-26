package com.shopflow.hooks;

import com.shopflow.config.ConfigReader;
import com.shopflow.context.ScenarioContext;
import com.shopflow.driver.DriverFactory;
import com.shopflow.lifecycle.CleanupCoordinator;
import com.shopflow.reporting.collectors.ExecutionEventCollector;
import com.shopflow.reporting.models.ScenarioResult;
import com.shopflow.utils.ExtentManager;
import com.shopflow.utils.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;


/**
 * Cucumber lifecycle hooks managing MDC logging, conditional WebDriver setup,
 * failure diagnostics, WebDriver-independent API cleanup, and unified analytics.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);
    private static final String MDC_SCENARIO_KEY = "scenarioId";

    private final ScenarioContext scenarioContext;
    private final CleanupCoordinator cleanupCoordinator;

    public Hooks(ScenarioContext scenarioContext, CleanupCoordinator cleanupCoordinator) {
        this.scenarioContext = scenarioContext;
        this.cleanupCoordinator = cleanupCoordinator;
    }

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        scenarioContext.setScenarioName(scenario.getName());
        MDC.put(MDC_SCENARIO_KEY, scenarioContext.getScenarioId());

        boolean apiOnly = scenario.getSourceTagNames().contains("@api")
                && !scenario.getSourceTagNames().contains("@ui")
                && !scenario.getSourceTagNames().contains("@hybrid");
        scenarioContext.setApiOnly(apiOnly);

        log.info("Starting scenario: '{}' [tags={}, apiOnly={}]",
                scenario.getName(), scenario.getSourceTagNames(), apiOnly);
        ExtentManager.createTest(scenario.getName());

        if (!apiOnly) {
            DriverFactory.initDriver();
        }
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        String screenshotPath = null;
        try {
            screenshotPath = captureOutcomeAndEvidence(scenario);
        } finally {
            DriverFactory.quitDriver();
            CleanupCoordinator.CleanupSummary cleanup = cleanupCoordinator.cleanupScenarioResources();
            if (cleanup.attempted() > 0) {
                log.info("Cleanup summary [attempted={}, cleaned={}, failed={}, durationMs={}]",
                        cleanup.attempted(), cleanup.cleaned(), cleanup.failed(), cleanup.durationMs());
            }
            recordResult(scenario, screenshotPath, cleanup);
            ExtentManager.unloadTest();
            MDC.remove(MDC_SCENARIO_KEY);
        }
    }

    private String captureOutcomeAndEvidence(Scenario scenario) {
        if (scenario.isFailed()) {
            String screenshotPath = null;
            if (DriverFactory.hasDriver()) {
                try {
                    byte[] pngBytes = ScreenshotUtil.captureBytes(DriverFactory.getDriver());
                    scenario.attach(pngBytes, "image/png", scenario.getName());
                    screenshotPath = ScreenshotUtil.saveScreenshot(
                            DriverFactory.getDriver(), scenario.getName(), pngBytes);
                } catch (Exception e) {
                    log.warn("Could not capture failure screenshot: {}", e.getMessage());
                }
            }
            log.error("Scenario FAILED: '{}' [screenshot={}]", scenario.getName(), screenshotPath);
            ExtentManager.logFail("Scenario failed: " + scenario.getName(), screenshotPath);
            return screenshotPath;
        }
        String sessionMeta = DriverFactory.hasDriver() && DriverFactory.getSessionInfo() != null
                ? "browser=" + DriverFactory.getSessionInfo().browser().getKey()
                        + ", session=" + DriverFactory.getSessionInfo().sessionId()
                : "apiOnly=true";
        log.info("Scenario PASSED: '{}' [{}]", scenario.getName(), sessionMeta);
        ExtentManager.logPass("Scenario passed [" + sessionMeta
                + ", setupMs=" + scenarioContext.getSetupDurationMs() + "]");
        return null;
    }

    private void recordResult(
            Scenario scenario, String screenshotPath, CleanupCoordinator.CleanupSummary cleanup) {
        ConfigReader config = ConfigReader.getInstance();
        String layer = scenario.getSourceTagNames().contains("@hybrid") ? "HYBRID" : "UI";
        String cleanupStatus = cleanup.attempted() == 0
                ? "NONE"
                : cleanup.hasFailures() ? "FAILED" : "CLEANED";
        ExecutionEventCollector.getInstance().record(new ScenarioResult(
                ExecutionEventCollector.cucumberStableId(scenario),
                scenario.getName(),
                layer,
                config.getBrowser().getKey(),
                config.getExecutionMode().getKey(),
                scenario.isFailed() ? "FAILED" : "PASSED",
                scenarioContext.getScenarioDurationMs(),
                null,
                null,
                screenshotPath,
                cleanupStatus));
    }

    @AfterAll
    public static void afterAll() {
        ExecutionEventCollector.getInstance().publishReports();
    }
}
