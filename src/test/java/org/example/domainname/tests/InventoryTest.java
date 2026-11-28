package org.example.domainname.tests;

import org.example.domainname.config.PlaywrightTest;
import org.example.domainname.data.TestUsers;
import org.example.domainname.pages.InventoryPage;
import org.example.domainname.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryTest extends PlaywrightTest {
    private InventoryPage loginAndOpenInventory() {
        LoginPage login = new LoginPage(page);
        login.open();
        login.login(TestUsers.STANDARD_USERNAME, TestUsers.PASSWORD);
        return new InventoryPage(page);
    }

    @Test(groups = {"smoke", "regression"})
    public void sortsProductsByPriceAscending() {
        InventoryPage inventory = loginAndOpenInventory();
        inventory.sortBy("lohi");

        List<Double> actual = inventory.productPrices();
        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        Assert.assertEquals(actual, expected, "Product prices should be ordered low to high");
    }

    @Test(groups = {"regression"})
    public void sortsProductNamesDescending() {
        InventoryPage inventory = loginAndOpenInventory();
        inventory.sortBy("za");

        List<String> actual = inventory.productNames();
        List<String> expected = new ArrayList<>(actual);
        expected.sort(Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        Assert.assertEquals(actual, expected, "Product names should be ordered Z to A");
    }
}
