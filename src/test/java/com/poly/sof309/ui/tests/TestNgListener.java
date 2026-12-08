package com.poly.sof309.ui.tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestNgListener implements ITestListener {

    private static final Logger LOGGER = Logger.getLogger(TestNgListener.class.getName());
    private static final Path SCREENSHOTS_DIRECTORY = Paths.get(
            System.getProperty("testng.screenshots.dir", "screenshots"));

    @Override
    public void onTestFailure(ITestResult result) {
        Object testInstance = result.getInstance();
        if (!(testInstance instanceof BaseTest)) {
            LOGGER.warning("Cannot capture screenshot: failed test does not extend BaseTest.");
            return;
        }

        BaseTest baseTest = (BaseTest) testInstance;
        if (baseTest.driver == null) {
            LOGGER.warning("Cannot capture screenshot: WebDriver is not available for "
                    + result.getName() + ".");
            return;
        }

        try {
            Files.createDirectories(SCREENSHOTS_DIRECTORY);
            String safeTestName = result.getMethod().getMethodName()
                    .replaceAll("[^A-Za-z0-9._-]", "_");
            Path screenshot = SCREENSHOTS_DIRECTORY.resolve(
                    safeTestName + "_" + System.currentTimeMillis() + ".png");
            byte[] image = ((TakesScreenshot) baseTest.driver).getScreenshotAs(OutputType.BYTES);
            Files.write(screenshot, image);
            LOGGER.info("Failure screenshot saved to " + screenshot.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Unable to save failure screenshot for "
                    + result.getName() + ".", e);
        }
    }
}
