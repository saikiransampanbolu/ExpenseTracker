package com.expensetracker.support;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseApiTest {

    protected static AppFixture     app;
    protected static TestDataSeeder seeder;
    protected static Playwright     playwright;

    protected APIRequestContext api;

    @BeforeAll
    void startSuite() throws Exception {
        app       = new AppFixture();
        app.start();
        seeder    = new TestDataSeeder(app.dbPath());
        playwright = Playwright.create();
    }

    @AfterAll
    void stopSuite() {
        if (playwright != null) playwright.close();
        if (app != null)        app.stop();
    }

    @BeforeEach
    void setUpBase() {
        seeder.reset();
        seeder.seedBaseline();
        api = playwright.request().newContext(
                new APIRequest.NewContextOptions().setBaseURL(app.baseUrl()));
    }

    @AfterEach
    void tearDownBase() {
        if (api != null) api.dispose();
    }
}
