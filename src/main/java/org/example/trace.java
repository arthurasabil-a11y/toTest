package org.example;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.*;
import java.nio.file.Paths;

public class trace {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch();
            BrowserContext context = browser.newContext();

// Start tracing before creating / navigating a page.
            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true));

            Page page = context.newPage();

            try {
                page.navigate("https://playwright.dev");
            } finally {
                // Ensure tracing stops even if navigation fails
                context.tracing().stop(new Tracing.StopOptions()
                        .setPath(Paths.get("trace.zip")));
                browser.close();
            }

            System.out.println("Trace saved to: " + Paths.get("trace.zip").toAbsolutePath());
            System.out.println(Paths.get("trace.zip").toAbsolutePath());
        }
    }
}
