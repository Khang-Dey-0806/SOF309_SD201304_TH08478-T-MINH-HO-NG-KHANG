package com.poly.sof309.ui.tests;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

public abstract class TestNgBaseTest extends BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void configureTestApplication() {
        BaseTest.beforeAllTests();
    }

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        super.setUp();
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        super.tearDown();
    }
}
