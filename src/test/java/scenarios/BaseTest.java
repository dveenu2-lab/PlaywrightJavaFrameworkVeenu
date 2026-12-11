package scenarios;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class BaseTest {
    Playwright playwright;
    Browser browser;
    Page page;
    String base_url;

    @BeforeMethod (alwaysRun = true)
    public void setup() throws IOException {
        Properties prop = new Properties();
        FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
        prop.load(fis);
       String browserName = prop.getProperty("browser");
        playwright = Playwright.create();
       if("firefox".equals(browserName)){
           browser = playwright.firefox().launch();
       }
       else if ("safari".equals(browserName)){
           browser = playwright.webkit().launch();
       }else{
           browser =  playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
//           browser =  playwright.chromium().launch();
       }
        page = browser.newPage();
//        page.setDefaultTimeout(8000); //Locators timeout globally changes
      base_url = prop.getProperty("baseurl");

//        PlaywrightAssertions.setDefaultAssertionTimeout(7000); //Now on all assertion will change to sec
    }
}
