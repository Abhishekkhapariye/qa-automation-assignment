package org.example.domainname.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;
import java.util.stream.Collectors;

public class InventoryPage {
    private final Page page;

    public InventoryPage(Page page) {
        this.page = page;
    }

    public Locator title() {
        return page.locator("[data-test='title']");
    }

    public Locator sort() {
        return page.locator("[data-test='product-sort-container']");
    }

    public Locator cartBadge() {
        return page.locator("[data-test='shopping-cart-badge']");
    }

    public void sortBy(String option) {
        sort().selectOption(option);
    }

    public List<String> productNames() {
        return page.locator("[data-test='inventory-item-name']").allTextContents();
    }

    public List<Double> productPrices() {
        return page.locator("[data-test='inventory-item-price']").allTextContents().stream()
                .map(price -> Double.parseDouble(price.replace("$", "")))
                .collect(Collectors.toList());
    }

    public void addToCart(String productName) {
        Locator product = page.locator("[data-test='inventory-item']")
                .filter(new Locator.FilterOptions().setHas(
                        page.getByText(productName, new Page.GetByTextOptions().setExact(true))));
        product.getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Add to cart")).click();
    }

    public void openCart() {
        page.locator("[data-test='shopping-cart-link']").click();
        page.waitForURL("**/cart.html");
    }
}
