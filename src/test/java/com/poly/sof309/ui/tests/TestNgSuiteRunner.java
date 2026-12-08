package com.poly.sof309.ui.tests;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;

import org.testng.TestNG;

public final class TestNgSuiteRunner {

    private TestNgSuiteRunner() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Expected the path to testng.xml.");
        }

        Path suitePath = Paths.get(args[0]).toAbsolutePath();
        System.setProperty(
                "testng.screenshots.dir",
                suitePath.getParent().resolve("screenshots").toString());

        TestNG testNg = new TestNG();
        testNg.setTestSuites(Collections.singletonList(suitePath.toString()));
        testNg.run();

        if (testNg.getStatus() != 0) {
            throw new IllegalStateException("TestNG suite failed with status " + testNg.getStatus() + ".");
        }
    }
}
