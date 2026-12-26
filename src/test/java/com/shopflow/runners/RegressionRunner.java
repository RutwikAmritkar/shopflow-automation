package com.shopflow.runners;

import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.shopflow.steps", "com.shopflow.hooks"},
        tags = "@regression",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/regression-cucumber.html",
                "json:target/cucumber-reports/regression-cucumber.json",
                "junit:target/cucumber-reports/regression-cucumber.xml"
        },
        monochrome = true
)
public class RegressionRunner extends TestRunner {
}
