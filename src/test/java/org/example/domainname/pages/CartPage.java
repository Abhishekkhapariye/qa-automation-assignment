package org.example.domainname.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

public class CartPage {
    private final Page page;

    public CartPage(Page page) {
        this.page = page;
    }

    private Locator names() {
        return page.locator("[data-test='inventory-item-name']:visible");
    }

    public List<String> itemNames() {
        return names().allTextContents();
    }

    public void remove(String productName) {
        Locator productNameLocator = names().filter(
                new Locator.FilterOptions().setHasText(productName));
        Locator item = productNameLocator.locator(
                "xpath=ancestor::*[.//button[normalize-space()='Remove']][1]");
        item.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Remove")).click();
    }

    public void checkout() {
        page.locator("[data-test='checkout']").click();
    }
}
