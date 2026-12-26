package com.shopflow.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.shopflow.config.ConfigReader;

/**
 * Thread-safe ExtentReports lifecycle manager.
 */
public final class ExtentManager {

    private static final ExtentReports EXTENT = createInstance();
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    private static ExtentReports createInstance() {
        String reportPath = ConfigReader.getInstance().getReportPath();
        ExtentSparkReporter reporter = new ExtentSparkReporter(reportPath);
        reporter.config().setReportName("ShopFlow Automation Report");
        reporter.config().setDocumentTitle("ShopFlow Test Execution Results");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(reporter);
        extent.setSystemInfo("Browser", ConfigReader.getInstance().getBrowser().getKey());
        extent.setSystemInfo("Execution Mode", ConfigReader.getInstance().getExecutionMode().getKey());
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        return extent;
    }

    public static void createTest(String name) {
        TEST.set(EXTENT.createTest(name));
    }

    public static void logPass(String message) {
        ExtentTest current = TEST.get();
        if (current != null) {
            current.pass(message);
        }
    }

    public static void logFail(String message, String screenshotPath) {
        ExtentTest current = TEST.get();
        if (current == null) {
            return;
        }
        if (screenshotPath != null && !screenshotPath.isBlank()) {
            current.fail(message, MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
        } else {
            current.fail(message);
        }
    }

    public static void unloadTest() {
        TEST.remove();
    }

    public static void flushReport() {
        EXTENT.flush();
    }
}
