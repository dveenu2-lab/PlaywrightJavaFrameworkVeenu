package scenarios;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.LoadState;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BasicsTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod
    public void setup()
    {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
//        page.setDefaultTimeout(8000); //Locators timeout globally changes
        page.navigate("https://eventhub.rahulshettyacademy.com");
//        PlaywrightAssertions.setDefaultAssertionTimeout(7000); //Now on all assertion will change to sec
    }


    @Test (description =  "Create event")
    public void DemoTest(){

        System.out.println(page.title());
        assertThat(page).hasTitle("EventHub — Discover & Book Events");
       // page.getByLabel("Email").fill("rahulShetty@yahoo.com");
        page.getByPlaceholder("you@email.com").fill("d.veenu2@gmail.com");
        page.getByLabel("Password").fill("Icecream@1234");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
        Locator browseEvent = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Browse Events →"));
        assertThat(browseEvent).isVisible();
        page.getByTestId("nav-events").click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add New Event")).click();
        page.getByPlaceholder("Event title").fill("Playwright Session2");
        page.getByPlaceholder("Describe the event…").fill("Learning Playwright session");
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Category")).selectOption("Workshop");
        page.getByLabel("City").fill("Chennai");
        page.getByLabel("Venue").fill("Chennai");
        page.getByPlaceholder("0.00").fill("100.00");
        page.getByLabel("Event Date & Time").fill("2026-11-27T19:35");
        page.getByPlaceholder("e.g. 500").fill("50" +
                "0");
//        page.locator("//input[@id='event-date-&-time']").fill("");
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+ Add Event")).click();

        assertThat(page.getByText("Event Created!")).isVisible();
        page.getByTestId("nav-events").click();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        Locator eventcards  = page.getByTestId("event-card");
        System.out.println(eventcards.count());
        Locator targetcard = eventcards.filter(new Locator.FilterOptions().setHasText("Playwright Session2"));
        assertThat(targetcard).isVisible();
        String seatsText = targetcard.getByText("seats").innerText();
        System.out.println(seatsText);
        int beforeBooking = Integer.parseInt(seatsText.split(" ")[0]);
        System.out.println("No.ofseats before booking: " + beforeBooking);
        Locator booknow = targetcard.getByTestId("book-now-btn");
        booknow.click();
        int tickets = 5;
        for (int i=0; i<tickets; i++){
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+")).click();
        }
        page.getByLabel("Full Name").fill("Test");
        page.getByLabel("Email").fill("test@x.com");
        page.getByLabel("Phone Number").fill("6543217800", new Locator.FillOptions().setTimeout(3000));
        page.locator("#confirm-booking").click();
//        page.getByLabel("Confirm Booking").click();
        assertThat(page.getByText("Booking Confirmed!")).isVisible();
        String bookingRef = page.locator(".booking-ref ").innerText();
        System.out.println(bookingRef);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View My Bookings")).click();
//        page.getByLabel("View My Bookings").click();
        assertThat(page.getByTestId("booking-card").getByText(bookingRef)).isVisible();
        page.getByTestId("nav-events").click();
        page.waitForTimeout(10000);
        Locator eventcardsafter  = page.getByTestId("event-card");

        System.out.println(eventcards.count());
        Locator targetcardafter = eventcardsafter.filter(new Locator.FilterOptions().setHasText("Playwright Session2"));
        String seatTextafter = targetcardafter.getByText("seats").innerText();
        System.out.println(seatTextafter);
        int afterBooking = Integer.parseInt(seatTextafter.split(" ")[0]);
        System.out.println("No.ofseats after booking: " + afterBooking);
        Assert.assertEquals(afterBooking , (beforeBooking-(tickets+1)));
    }

}