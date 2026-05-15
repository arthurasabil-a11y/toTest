import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@UsePlaywright
public class TestExample {
    // Shared between all tests in this class.
    static Playwright playwright;
    static Browser browser;

    // Subclasses will inherit PER_CLASS behavior.
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class TestFixtures {
        // Shared between all tests in the class.
        Playwright playwright;
        Browser browser;

        @BeforeAll
        void launchBrowser() {
            System.out.println(Thread.currentThread().getName() + " => " + getClass().getSimpleName());
            playwright = Playwright.create();
            browser = playwright.chromium().launch();
        }

        @AfterAll
        void closeBrowser() {
            playwright.close();
        }

        // New instance for each test method.
        BrowserContext context;
        Page page;

        @BeforeEach
        void createContextAndPage() {
            System.out.println(Thread.currentThread().getName() + " => " + getClass().getSimpleName());
            context = browser.newContext();
            page = context.newPage();
        }

        @AfterEach
        void closeContext() {
            context.close();
        }
    }

    class Test1 extends TestFixtures {
        @Test
        void shouldClickButton() {
            System.out.println(Thread.currentThread().getName() + " => " + getClass().getSimpleName());
            page.navigate("data:text/html,<script>var result;</script><button onclick='result=\"Clicked\"'>Go</button>");
            page.locator("button").click();
            assertEquals("Clicked", page.evaluate("result"));
        }

        @Test
        void shouldCheckTheBox() {
            System.out.println(Thread.currentThread().getName() + " => " + getClass().getSimpleName());
            page.setContent("<input id='checkbox' type='checkbox'></input>");
            page.locator("input").check();
            assertTrue((Boolean) page.evaluate("() => window['checkbox'].checked"));
        }

        @Test
        void shouldSearchWiki() {
            page.navigate("https://www.wikipedia.org/");
            page.locator("input[name=\"search\"]").click();
            page.locator("input[name=\"search\"]").fill("playwright");
            page.locator("input[name=\"search\"]").press("Enter");
            assertEquals("https://en.wikipedia.org/wiki/Playwright", page.url());
        }
    }

    class Test2 extends TestFixtures {
        @Test
        void shouldReturnInnerHTML() {
            page.setContent("<div>hello</div>");
            assertEquals("hello", page.innerHTML("css=div"));
        }

        @Test
        void shouldClickButton() {
            Page popup = page.waitForPopup(() -> {
                page.evaluate("window.open('about:blank');");
            });
            assertEquals("about:blank", popup.url());
        }
    }
}