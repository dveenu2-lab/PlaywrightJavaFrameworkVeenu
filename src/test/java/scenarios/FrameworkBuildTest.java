package scenarios;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

public class FrameworkBuildTest extends BaseTest{

    @Test (groups = {"smoke"}, description =  "Create event")

    public void DemoTest(){
        String title = "Playwright Session2";
        LoginPage loginPage = new LoginPage(page, base_url);
        loginPage.login();
        EventPage eventPage = new EventPage(page);
        eventPage.navigateToEventPage();
        eventPage.createEvent(title,
                "Learning Playwright session",
                "Workshop",
                "Chennai",
                "Chennai",
                "100.00",
                "2026-12-27T19:35",
                "500");
        eventPage.navigateToEventPage();
//        page.waitForLoadState(LoadState.NETWORKIDLE);
        Locator targetcardBefore = eventPage.findTargetCard(title);
        int beforeBooking = eventPage.getSeatcount(targetcardBefore);
        eventPage.navigateToBooking(targetcardBefore);
        BookingPage bookingPage = new BookingPage(page);
        int numberofTickets = 5;
        String bookingRef = bookingPage.createBooking(numberofTickets, "Test","test@x.com", "6543217800" );
        bookingPage.navigateToViewMyBooking();
        bookingPage.verifyBookingReference(bookingRef);
        eventPage.navigateToEventPage();
        page.waitForTimeout(10000);
        page.waitForLoadState(LoadState.NETWORKIDLE);
        Locator targetcardAfter = eventPage.findTargetCard(title);
        int afterBooking =  eventPage.getSeatcount(targetcardAfter);
        Assert.assertEquals(afterBooking , (beforeBooking-(numberofTickets+1)));
    }
}