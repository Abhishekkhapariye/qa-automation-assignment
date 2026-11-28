package org.example.domainname.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Map;

public class BookingApiTest {
    private Playwright playwright;
    private APIRequestContext request;

    @BeforeMethod(alwaysRun = true)
    public void createRequestContext() {
        playwright = Playwright.create();
        request = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL("https://restful-booker.herokuapp.com")
                .setExtraHTTPHeaders(Map.of("Accept", "application/json")));
    }

    @AfterMethod(alwaysRun = true)
    public void closeRequestContext() {
        if (request != null) request.dispose();
        if (playwright != null) playwright.close();
    }

    @Test(groups = {"smoke", "regression"})
    public void bookingSupportsCreateReadUpdatePatchAndDelete() {
        String token = authenticate();
        int bookingId = createBooking("Ada", "Lovelace", 111);
        try {
            APIResponse response = request.get("/booking/" + bookingId);
            Assert.assertEquals(response.status(), 200);
            Assert.assertEquals(json(response.text()).get("firstname").getAsString(), "Ada");

            response = request.put("/booking/" + bookingId, RequestOptions.create()
                    .setHeader("Cookie", "token=" + token)
                    .setHeader("Accept", "application/json")
                    .setData(booking("Grace", "Hopper", 222)));
            Assert.assertEquals(response.status(), 200);
            Assert.assertEquals(json(response.text()).get("firstname").getAsString(), "Grace");

            response = request.patch("/booking/" + bookingId, RequestOptions.create()
                    .setHeader("Cookie", "token=" + token)
                    .setHeader("Accept", "application/json")
                    .setData(Map.of("firstname", "Katherine", "depositpaid", false)));
            Assert.assertEquals(response.status(), 200);
            JsonObject patched = json(response.text());
            Assert.assertEquals(patched.get("firstname").getAsString(), "Katherine");
            Assert.assertFalse(patched.get("depositpaid").getAsBoolean());

            response = request.delete("/booking/" + bookingId,
                    RequestOptions.create().setHeader("Cookie", "token=" + token));
            Assert.assertEquals(response.status(), 201);
            Assert.assertEquals(request.get("/booking/" + bookingId).status(), 404);
        } finally {
            if (request.get("/booking/" + bookingId).status() != 404) {
                request.delete("/booking/" + bookingId,
                        RequestOptions.create().setHeader("Cookie", "token=" + token));
            }
        }
    }

    @Test(groups = {"regression"})
    public void unknownBookingReturnsNotFound() {
        Assert.assertEquals(request.get("/booking/0").status(), 404);
    }

    @Test(groups = {"regression"})
    public void updateWithoutAuthenticationIsForbidden() {
        int bookingId = createBooking("Temporary", "User", 50);
        try {
            APIResponse response = request.put("/booking/" + bookingId,
                    RequestOptions.create().setData(booking("Updated", "User", 60)));
            Assert.assertTrue(response.status() == 401 || response.status() == 403,
                    "Unauthenticated update should be rejected");
        } finally {
            String token = authenticate();
            request.delete("/booking/" + bookingId,
                    RequestOptions.create().setHeader("Cookie", "token=" + token));
        }
    }

    private int createBooking(String firstName, String lastName, int price) {
        APIResponse response = request.post("/booking", RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setData(booking(firstName, lastName, price)));
        Assert.assertEquals(response.status(), 200);
        return json(response.text()).get("bookingid").getAsInt();
    }

    private String authenticate() {
        APIResponse response = request.post("/auth", RequestOptions.create()
                .setHeader("Content-Type", "application/json")
                .setData(Map.of("username", "admin", "password", "password123")));
        Assert.assertEquals(response.status(), 200);
        return json(response.text()).get("token").getAsString();
    }

    private Map<String, Object> booking(String firstName, String lastName, int price) {
        return Map.of(
                "firstname", firstName,
                "lastname", lastName,
                "totalprice", price,
                "depositpaid", true,
                "bookingdates", Map.of("checkin", "2026-12-01", "checkout", "2026-12-05"),
                "additionalneeds", "Breakfast");
    }

    private JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }
}
