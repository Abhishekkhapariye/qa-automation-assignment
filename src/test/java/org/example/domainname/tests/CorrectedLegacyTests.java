package org.example.domainname.tests;

import org.example.domainname.config.PlaywrightTest;
import org.example.domainname.data.TestUsers;
import org.example.domainname.pages.CartPage;
import org.example.domainname.pages.InventoryPage;
import org.example.domainname.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CorrectedLegacyTests extends PlaywrightTest {
    private InventoryPage login() {
        LoginPage login = new LoginPage(page);
        login.open();
        login.login(TestUsers.STANDARD_USERNAME, TestUsers.PASSWORD);
        return new InventoryPage(page);
    }

    @Test(groups = {"legacy", "smoke"})
    public void loginIsAwaitedAndVerifiedByDestination() {
        login();
        Assert.assertTrue(page.url().contains("inventory.html"));
        Assert.assertEquals(page.locator("[data-test='title']").textContent(), "Products");
    }

    @Test(groups = {"legacy", "regression"})
    public void cartBadgeReflectsActualAdditionWithoutSharedMutableCounter() {
        InventoryPage inventory = login();
        inventory.addToCart("Sauce Labs Backpack");
        Assert.assertEquals(inventory.cartBadge().textContent(), "1");
    }

    @Test(groups = {"legacy", "regression"})
    public void cartContainsExactlyTwoAddedItems() {
        InventoryPage inventory = login();
        inventory.addToCart("Sauce Labs Backpack");
        inventory.addToCart("Sauce Labs Bike Light");
        inventory.openCart();
        Assert.assertEquals(new CartPage(page).itemNames(),
                List.of("Sauce Labs Backpack", "Sauce Labs Bike Light"));
    }

    @Test(groups = {"legacy", "regression"})
    public void sortAssertionChecksAscendingPrices() {
        InventoryPage inventory = login();
        inventory.sortBy("lohi");
        List<Double> actual = inventory.productPrices();
        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        Assert.assertEquals(actual, expected);
    }
}
