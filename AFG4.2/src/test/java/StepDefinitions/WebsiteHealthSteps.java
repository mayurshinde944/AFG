package StepDefinitions;

import Health.WebsiteHealthRunner;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class WebsiteHealthSteps {
	@Given("the website is launched")
    public void the_website_is_launched() {
        
    }

    @Then("I validate website health")
    public void validateWebsiteHealth() {

        WebsiteHealthRunner runner = new WebsiteHealthRunner();
        runner.startHealthCheck();
    }
}
