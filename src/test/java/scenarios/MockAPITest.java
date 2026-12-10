package scenarios;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class MockAPITest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod (alwaysRun = true)
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
//        page.setDefaultTimeout(8000); //Locators timeout globally changes
        page.navigate("https://eventhub.rahulshettyacademy.com");
//        PlaywrightAssertions.setDefaultAssertionTimeout(7000); //Now on all assertion will change to sec
    }


    @Test(groups = {"smoke"}, description = "sandbox banner is shown when 6 events are returned")
    public void DemoTest() {

        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
        // page.getByLabel("Email").fill("rahulShetty@yahoo.com");
        page.getByPlaceholder("you@email.com").fill("d.veenu2@gmail.com");
        page.getByLabel("Password").fill("Icecream@1234");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        Locator browseEvent = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"));
        assertThat(browseEvent).isVisible();

        //Step1  - route.fulfill
        page.route("**/api/events**", route ->
                route.fulfill(new Route.FulfillOptions().setPath(Paths.get("src/main/resources/events_6.json"))));
        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        page.waitForTimeout(7000);
        Locator eventcard = page.getByTestId("event-card");
        assertThat(eventcard.first()).isVisible();

        Assert.assertEquals(eventcard.count(), 6);
        assertThat(page.locator(".mx-1").first()).isVisible();

        page.route("**/api/events**", route ->
                route.fulfill(new Route.FulfillOptions().setPath(Paths.get("src/main/resources/events_4.json"))));
        page.navigate("https://eventhub.rahulshettyacademy.com/events");
        Locator eventcard4 = page.getByTestId("event-card");
        assertThat(eventcard4.first()).isVisible();

        Assert.assertEquals(eventcard4.count(), 4);
        assertThat(page.locator(".mx-1").first()).isHidden();
    }


    @Test
    public void routeResume(){
        page.getByPlaceholder("you@email.com").fill("d.veenu2@gmail.com");
        page.getByLabel("Password").fill("Icecream@1234");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        Locator browseEvent = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"));
        assertThat(browseEvent).isVisible();
        //route.resume
        page.getByTestId("nav-bookings").click();
        assertThat(page.getByTestId("booking-card").first()).isVisible();
        page.route("**/api/bookings**", route -> route.resume(
                new Route.ResumeOptions().setUrl("https://api.eventhub.rahulshettyacademy.com/api/bookings/72116")
        ));
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View Details")).first().click();
        assertThat(page.getByText("Booking not found")).isVisible();
    }
}