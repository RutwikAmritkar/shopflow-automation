package com.shopflow.runners;

import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.shopflow.steps", "com.shopflow.hooks"},
        tags = "@smoke",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/smoke-cucumber.html",
                "json:target/cucumber-reports/smoke-cucumber.json",
                "junit:target/cucumber-reports/smoke-cucumber.xml"
        },
        monochrome = true
)
public class SmokeRunner extends TestRunner {
}
