package com.example.hooks;

import com.example.config.TestConfig;
import com.example.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    @Before
    public void startBrowser(Scenario scenario) {
        scenario.log("env=" + TestConfig.environment() + ", url=" + TestConfig.baseUrl()
                + ", browser=" + TestConfig.browser() + ", headless=" + TestConfig.headless());
        DriverFactory.start();
    }

    @After
    public void stopBrowser(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverFactory.isStarted()) {
                byte[] png = ((TakesScreenshot) DriverFactory.get()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "failure");
            }
        } finally {
            DriverFactory.stop();
        }
    }
}
