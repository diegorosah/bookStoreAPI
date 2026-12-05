package runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = { "steps" },
        plugin = {
                "pretty",
                "html:target/cucumber-report/index.html",
                "junit:target/cucumber-junit.xml"
        })
public class BookstoreTest extends AbstractTestNGCucumberTests {
}
