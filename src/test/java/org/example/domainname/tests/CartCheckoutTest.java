package org.example.domainname.tests;

import org.example.domainname.config.PlaywrightTest;
import org.example.domainname.data.TestUsers;
import org.example.domainname.pages.CartPage;
import org.example.domainname.pages.CheckoutPage;
import org.example.domainname.pages.InventoryPage;
import org.example.domainname.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CartCheckoutTest extends PlaywrightTest {
    private InventoryPage login() {
        LoginPage login = new LoginPage(page);
        login.open();
        login.login(TestUsers.STANDARD_USERNAME, TestUsers.PASSWORD);
        return new InventoryPage(page);
    }

    @Test(groups = {"smoke", "regression"})
    public void cartRetainsItemsAfterReloadAndSupportsRemoval() {
        InventoryPage inventory = login();
        inventory.addToCart("Sauce Labs Backpack");
        inventory.addToCart("Sauce Labs Bike Light");
        Assert.assertEquals(inventory.cartBadge().textContent(), "2");
        inventory.openCart();

        CartPage cart = new CartPage(page);
        Assert.assertEquals(cart.itemNames(),
                java.util.List.of("Sauce Labs Backpack", "Sauce Labs Bike Light"));
        cart.remove("Sauce Labs Backpack");
        Assert.assertEquals(cart.itemNames(), java.util.List.of("Sauce Labs Bike Light"));
    }

    @Test(groups = {"regression"})
    public void checkoutRequiresFirstName() {
        InventoryPage inventory = login();
        inventory.addToCart("Sauce Labs Backpack");
        inventory.openCart();
        new CartPage(page).checkout();

        CheckoutPage checkout = new CheckoutPage(page);
        checkout.continueToOverview();
        Assert.assertTrue(checkout.error().textContent().contains("First Name is required"));
    }

    @Test(groups = {"smoke", "regression"})
    public void completesCheckout() {
        InventoryPage inventory = login();
        inventory.addToCart("Sauce Labs Backpack");
        inventory.openCart();
        new CartPage(page).checkout();

        CheckoutPage checkout = new CheckoutPage(page);
        checkout.fillInformation("Ada", "Lovelace", "560001");
        checkout.continueToOverview();
        Assert.assertEquals(page.locator("[data-test='subtotal-label']").textContent(), "Item total: $29.99");
        Assert.assertEquals(page.locator("[data-test='tax-label']").textContent(), "Tax: $2.40");
        Assert.assertEquals(page.locator("[data-test='total-label']").textContent(), "Total: $32.39");
        checkout.finish();
        Assert.assertEquals(checkout.completeHeader().textContent(), "Thank you for your order!");
    }
}
