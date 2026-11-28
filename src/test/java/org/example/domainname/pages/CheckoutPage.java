package org.example.domainname.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutPage {
    private final Page page;

    public CheckoutPage(Page page) {
        this.page = page;
    }

    public Locator firstName() {
        return page.locator("[data-test='firstName']");
    }

    public Locator lastName() {
        return page.locator("[data-test='lastName']");
    }

    public Locator postalCode() {
        return page.locator("[data-test='postalCode']");
    }

    public Locator error() {
        return page.locator("[data-test='error']");
    }

    public Locator completeHeader() {
        return page.locator("[data-test='complete-header']");
    }

    public void continueToOverview() {
        page.locator("[data-test='continue']").click();
    }

    public void fillInformation(String first, String last, String postal) {
        firstName().fill(first);
        lastName().fill(last);
        postalCode().fill(postal);
    }

    public void finish() {
        page.locator("[data-test='finish']").click();
    }
}
