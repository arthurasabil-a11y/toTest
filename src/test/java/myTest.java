import com.microsoft.playwright.*;
import com.microsoft.playwright.junit.Options;
import com.microsoft.playwright.junit.OptionsFactory;
import com.microsoft.playwright.junit.UsePlaywright;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@UsePlaywright(MyTest.CustomOptions.class)
public class MyTest {

    public static class CustomOptions implements OptionsFactory {
        @Override
        public Options getOptions() {
            return new Options()
                    .setHeadless(false)
                    .setContextOption(new Browser.NewContextOptions()
                            .setBaseURL("https://github.com"))
                    .setApiRequestOptions(new APIRequest.NewContextOptions()
                            .setBaseURL("https://playwright.dev"));
        }
    }

    @Test
    public void testWithCustomOptions(Page page, APIRequestContext request) {
        page.navigate("/");
        assertThat(page).hasURL(Pattern.compile("github"));

        APIResponse response = request.get("/");
        assertTrue(response.text().contains("Playwright"));
    }

    @Nested
    @UsePlaywright
    class Test1 {
        @Test
        void shouldClickButton(Page page) {
            page.navigate("data:text/html,<script>var result;</script><button onclick='result=\"Clicked\"'>Go</button>");
            page.locator("button").click();
            assertEquals("Clicked", page.evaluate("result"));
        }

        @Test
        void shouldCheckTheBox(Page page) {
            page.setContent("<input id='checkbox' type='checkbox'></input>");
            page.locator("input").check();
            assertEquals(true, page.evaluate("window['checkbox'].checked"));
        }

        @Test
        void shouldSearchWiki(Page page) {
            page.navigate("https://www.wikipedia.org/");
            page.locator("input[name=\"search\"]").click();
            page.locator("input[name=\"search\"]").fill("playwright");
            page.locator("input[name=\"search\"]").press("Enter");
            assertThat(page).hasURL("https://en.wikipedia.org/wiki/Playwright");
        }
    }

    @Nested
    @UsePlaywright
    class Test2 {
        @Test
        void shouldReturnInnerHTML(Page page) {
            page.setContent("<div>hello</div>");
            assertEquals("hello", page.innerHTML("css=div"));
        }

        @Test
        void shouldClickButton(Page page) {
            Page popup = page.waitForPopup(() -> {
                page.evaluate("window.open('about:blank');");
            });
            assertEquals("about:blank", popup.url());
        }
    }
}
