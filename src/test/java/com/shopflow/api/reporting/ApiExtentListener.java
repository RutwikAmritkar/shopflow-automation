package com.shopflow.api.reporting;

import com.shopflow.reporting.classification.ClassificationResult;
import com.shopflow.reporting.classification.FailureClassifier;
import com.shopflow.reporting.collectors.ExecutionEventCollector;
import com.shopflow.reporting.models.ScenarioResult;
import com.shopflow.utils.ExtentManager;
import com.shopflow.utils.SensitiveDataMasker;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;


/**
 * TestNG listener reporting standalone API test execution to ExtentReports and unified analytics.
 */
public class ApiExtentListener implements ITestListener, ISuiteListener {

    @Override
    public void onTestStart(ITestResult result) {
        ExtentManager.createTest("[API] " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        ExtentManager.logPass("API test passed in " + duration + " ms");
        record(result, "PASSED", null, null);
        ExtentManager.unloadTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable throwable = result.getThrowable();
        ClassificationResult classification = FailureClassifier.classify(throwable);
        String message = throwable != null
                ? SensitiveDataMasker.mask(throwable.getMessage())
                : "API test failed";
        ExtentManager.logFail("[" + classification.category() + "] " + message, null);
        record(result, "FAILED", classification, message);
        ExtentManager.unloadTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        record(result, "SKIPPED", null, null);
        ExtentManager.unloadTest();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExecutionEventCollector.getInstance().publishReports();
    }

    private void record(
            ITestResult result, String status, ClassificationResult classification, String message) {
        ExecutionEventCollector.getInstance().record(new ScenarioResult(
                ExecutionEventCollector.testngStableId(result),
                result.getMethod().getMethodName(),
                "API",
                "none",
                "api",
                status,
                result.getEndMillis() - result.getStartMillis(),
                classification != null ? classification.category() : null,
                message,
                null,
                "CLEANED"));
    }
}
