package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class EventPage {
    Page page;
    private static final String event_Title = "Event title";

    public EventPage(Page page) {
        this.page = page;
    }

    public void navigateToEventPage(){
        page.getByTestId("nav-events").click();
    }

    public void createEvent(String title, String description,
                            String category, String city, String venue, String price, String date, String numberofseats) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Add New Event")).click();
    page.getByPlaceholder(event_Title).fill(title);
    page.getByPlaceholder("Describe the event…").fill(description);
    page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Category")).selectOption(category);
    page.getByLabel("City").fill(city);
    page.getByLabel("Venue").fill(venue);
    page.getByPlaceholder("0.00").fill(price);
    page.getByLabel("Event Date & Time").fill(date);
    page.getByPlaceholder("e.g. 500").fill(numberofseats);
//        page.locator("//input[@id='event-date-&-time']").fill("");
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+ Add Event")).click();
        assertThat(page.getByText("Event Created!")).isVisible();
}
    public Locator waitforEventCard(){
        Locator eventcards  = page.getByTestId("event-card");
        assertThat(eventcards.first()).isVisible();
        return eventcards;
    }

    public Locator findTargetCard(String title){
        Locator eventcards = waitforEventCard();
        Locator targetcard = eventcards.filter(new Locator.FilterOptions().setHasText(title));
        assertThat(targetcard).isVisible();
        return targetcard;
    }

    public int getSeatcount(Locator targetcard){
//        Locator targetcard = findTargetCard(title);
        String seatsText = targetcard.getByText("seats").innerText();
        int beforeBooking = Integer.parseInt(seatsText.split(" ")[0]);
        System.out.println("No.of seats before booking: " + beforeBooking);
        return beforeBooking;
    }

    public BookingPage navigateToBooking(Locator targetcard){
        Locator booknow = targetcard.getByTestId("book-now-btn");
        booknow.click();
        return new BookingPage(page);
    }
}
