package runner;

import org.testng.TestNG;
import java.util.Collections;

public class TestRunner {
    public static void main(String[] args) {
        String suiteFile = "TestNG.xml";

        if (args.length > 0) {
            suiteFile = args[0];
        }

        java.io.File file = new java.io.File(suiteFile);
        if (!file.exists()) {
            System.err.println("CRITICAL ERROR: Suite file '" + suiteFile + "' not found!");
            System.err.println("Please ensure '" + suiteFile + "' is in the same directory as the JAR.");
            System.exit(1);
        }

        TestNG testng = new TestNG();
        testng.setTestSuites(Collections.singletonList(suiteFile));
        testng.run();
    }
}