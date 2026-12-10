package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class BookingPage {
    Page page;
    public BookingPage(Page page) {
        this.page = page;

    }

    public String createBooking(int numberofTickets, String fullName, String email, String phNumber){
        for (int i=0; i<numberofTickets; i++){
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("+")).click();
        }
        page.getByLabel("Full Name").fill(fullName);
        page.getByLabel("Email").fill(email);
        page.getByLabel("Phone Number").fill(phNumber, new Locator.FillOptions().setTimeout(3000));
        page.locator("#confirm-booking").click();
        assertThat(page.getByText("Booking Confirmed!")).isVisible();
        return page.locator(".booking-ref ").innerText();
    }

    public  void navigateToViewMyBooking(){
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View My Bookings")).click();
    }

    public void verifyBookingReference(String bookingRef){
        assertThat(page.getByTestId("booking-card").getByText(bookingRef)).isVisible();
    }
}
