package com.example.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

/** Tags are not set here: they come from -Dtags (see pom.xml). */
@CucumberOptions(
        features = "classpath:features",
        glue = {"com.example.steps", "com.example.hooks"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "junit:target/cucumber-reports/cucumber.xml",
                "io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm"
        })
public class TestRunner extends AbstractTestNGCucumberTests {

    /** Runs scenarios in parallel; -Dthreads sets how many at once. */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        return super.scenarios(context);
    }
}
