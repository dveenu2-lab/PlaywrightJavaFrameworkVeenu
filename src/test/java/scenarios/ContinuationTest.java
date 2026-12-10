package scenarios;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ContinuationTest {
    Playwright playwright;
    Browser browser;
    Page page;

    @BeforeMethod
    public void setup(){
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
        page = browser.newPage();
        page.navigate("https://rahulshettyacademy.com/AutomationPractise/");
    }

    @Test
    public void popupValidations(){
       assertThat( page.getByPlaceholder("Hide/Show Example")).isVisible();
       page.locator("#hide-textbox").click();
        assertThat( page.getByPlaceholder("Hide/Show Example")).isHidden();
        page.onDialog(dialog -> dialog.accept());
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Alert")).click();
        page.waitForTimeout(3000);

        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Mouse Hover")).hover();
        page.waitForTimeout(3000);
//        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Top")).click();
      FrameLocator frameLocator =  page.frameLocator("#courses-iframe");
      frameLocator.getByRole(AriaRole.LINK, new FrameLocator.GetByRoleOptions().setName("Learning Paths")).click();
      String text = frameLocator.locator(".inner-box h1").textContent();
      System.out.println(text);
    }

    @Test
    public void screenshotTest(){
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pagescreenshot.png")));
        Locator displayEditbox = page.getByPlaceholder("Hide/Show Example");
        displayEditbox.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("editbox.png")));
        page.locator("#hide-textbox").click();
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("afterHide.png")));
    }
}