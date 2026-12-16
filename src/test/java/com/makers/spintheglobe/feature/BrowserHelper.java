package com.makers.spintheglobe.feature;

import com.microsoft.playwright.*;

public class BrowserHelper {

    Playwright playwright;
    Browser browser;
    Page page;
    int port;

    public BrowserHelper(int port) {
        this.port = port;
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
        page = browser.newPage();
    }

    public Page page() {
        return page;
    }

    public void visit(String path) {
        page.navigate("http://localhost:" + port + path);
    }

    public void close() {
        browser.close();
        playwright.close();
    }
    }
