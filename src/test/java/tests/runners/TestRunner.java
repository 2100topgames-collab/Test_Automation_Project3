package tests.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/java/tests/features",
        glue = "tests.stepdefinitions",
        plugin = { "pretty", "html:target/cucumber-reports.html" },
        monochrome = true,



        tags = "@test3"


)
public class TestRunner {
}