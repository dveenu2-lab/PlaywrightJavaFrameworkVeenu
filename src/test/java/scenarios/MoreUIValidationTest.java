package scenarios;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

public class MoreUIValidationTest {
    Playwright playwright;
    Browser browser;
    BrowserContext context;
    Page page;

    @BeforeMethod
    public void setup(){
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));

        //incognito window
        context = browser.newContext();
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));
        page = context.newPage();
        page.navigate("https://rahulshettyacademy.com/loginpagePractise/");
    }

    @AfterMethod
    public void tearDown(){
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("trace.zip")));
    }

    @Test
    public void childWindowHandle(){

        Locator link = page.locator(".blinkingText");
        //new page initiation should happen before clicking
        Page newPage = context.waitForPage(() -> link.first().click());
        newPage.waitForLoadState();
        String messageText = newPage.locator(".red").textContent();
        String emailId = messageText.split("at ")[1].split(" ")[0];
        System.out.println(emailId);
        page.getByLabel("Username").fill(emailId);
        String input = page.getByLabel("Username").inputValue();
        page.screenshot();
    }

    @Test
    public void uiControls(){
        Locator radioUser = page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName("User"));
                radioUser.click();
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();
        Assert.assertTrue(radioUser.isChecked());
        Locator checkoutTerms = page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("I Agree to the "));
        checkoutTerms.click();
        Assert.assertTrue(checkoutTerms.isChecked());
        page.getByRole(AriaRole.COMBOBOX).selectOption("Teacher");
    }
}