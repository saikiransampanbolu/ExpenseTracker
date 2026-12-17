package com.expensetracker.support;

import com.expensetracker.pages.ExpenseListPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseUiTest {

    protected static AppFixture    app;
    protected static TestDataSeeder seeder;
    protected static Playwright    playwright;
    protected static Browser       browser;

    protected Page            page;
    protected ExpenseListPage listPage;

    @BeforeAll
    void startSuite() throws Exception {
        app       = new AppFixture();
        app.start();
        seeder    = new TestDataSeeder(app.dbPath());
        playwright = Playwright.create();
        browser    = playwright.chromium().launch();
    }

    @AfterAll
    void stopSuite() {
        if (browser != null)    browser.close();
        if (playwright != null) playwright.close();
        if (app != null)        app.stop();
    }

    @BeforeEach
    void setUpBase() {
        seeder.reset();
        seeder.seedBaseline();
        page     = browser.newPage();
        listPage = new ExpenseListPage(page, app.baseUrl());
        listPage.navigate();
    }

    @AfterEach
    void tearDownBase() {
        if (page != null) page.close();
    }
}
