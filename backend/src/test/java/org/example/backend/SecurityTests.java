package org.example.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

// Starts the real server with an in-memory database, so the Postgres data is never touched.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:securitytests",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SecurityTests {

    @Value("${local.server.port}")
    int port;

    // Each client has its own cookies, like a separate browser.
    HttpClient newBrowser() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    HttpResponse<String> send(HttpClient browser, String method, String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(json))
                .build();
        return browser.send(request, HttpResponse.BodyHandlers.ofString());
    }

    String credentials(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    HttpClient loggedInUser() throws Exception {
        HttpClient browser = newBrowser();
        String body = credentials("user-" + UUID.randomUUID(), "test-pass");
        assertEquals(201, send(browser, "POST", "/register", body).statusCode());
        assertEquals(200, send(browser, "POST", "/login", body).statusCode());
        return browser;
    }

    long idOf(HttpResponse<String> response) {
        Matcher matcher = Pattern.compile("\"id\":(\\d+)").matcher(response.body());
        assertTrue(matcher.find(), response.body());
        return Long.parseLong(matcher.group(1));
    }

    String log(long profileId) {
        return "{\"profileId\":" + profileId + ",\"dateOfLog\":\"2026-01-01\",\"timeOfLog\":\"10:00\",\"notes\":\"private\"}";
    }

    @Test
    void anonymousRequestsAreRefused() throws Exception {
        assertEquals(403, send(newBrowser(), "GET", "/profiles", "").statusCode());
    }

    @Test
    void badCredentialsAreRefused() throws Exception {
        HttpClient browser = newBrowser();
        assertEquals(400, send(browser, "POST", "/register", credentials("someone", "")).statusCode());
        assertEquals(201, send(browser, "POST", "/register", credentials("someone", "right")).statusCode());
        assertEquals(401, send(browser, "POST", "/login", credentials("someone", "wrong")).statusCode());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        HttpClient browser = loggedInUser();
        assertEquals(200, send(browser, "GET", "/profiles", "").statusCode());
        assertEquals(204, send(browser, "POST", "/logout", "").statusCode());
        assertEquals(403, send(browser, "GET", "/profiles", "").statusCode());
    }

    @Test
    void loginChangesTheSessionId() throws Exception {
        HttpClient browser = loggedInUser();
        CookieManager cookies = (CookieManager) browser.cookieHandler().orElseThrow();
        String before = cookies.getCookieStore().getCookies().toString();
        String body = credentials("user-" + UUID.randomUUID(), "test-pass");
        assertEquals(201, send(browser, "POST", "/register", body).statusCode());
        assertEquals(200, send(browser, "POST", "/login", body).statusCode());
        assertNotEquals(before, cookies.getCookieStore().getCookies().toString());
    }

    @Test
    void ownerCanUseTheirDataAndOthersCannot() throws Exception {
        HttpClient alice = loggedInUser();
        HttpClient bob = loggedInUser();

        HttpResponse<String> created = send(alice, "POST", "/profiles", "{\"firstName\":\"Ada\"}");
        assertEquals(201, created.statusCode());
        assertFalse(created.body().contains("password"), created.body());
        assertFalse(created.body().contains("user"), created.body());
        long profile = idOf(created);

        HttpResponse<String> createdLog = send(alice, "POST", "/logs", log(profile));
        assertEquals(201, createdLog.statusCode());
        long log = idOf(createdLog);
        HttpResponse<String> info = send(alice, "GET", "/profiles/" + profile + "/extraInfo", "");
        assertEquals(200, info.statusCode());
        long extraInfo = idOf(info);

        // Bob gets 404 everywhere, so he can't even tell that the data exists.
        assertEquals("[]", send(bob, "GET", "/profiles", "").body());
        assertEquals(404, send(bob, "PUT", "/profiles/" + profile, "{\"firstName\":\"Hacked\"}").statusCode());
        assertEquals(404, send(bob, "DELETE", "/profiles/" + profile, "").statusCode());
        assertEquals(404, send(bob, "GET", "/profiles/" + profile + "/logs", "").statusCode());
        assertEquals(404, send(bob, "POST", "/logs", log(profile)).statusCode());
        assertEquals(404, send(bob, "PUT", "/logs/" + log, log(profile)).statusCode());
        assertEquals(404, send(bob, "DELETE", "/logs/" + log, "").statusCode());
        assertEquals(404, send(bob, "GET", "/profiles/" + profile + "/extraInfo", "").statusCode());
        assertEquals(404, send(bob, "POST", "/extraInfo", "{\"profileId\":" + profile + "}").statusCode());
        assertEquals(404, send(bob, "PUT", "/extraInfo/" + extraInfo, "{}").statusCode());
        assertEquals(404, send(bob, "DELETE", "/extraInfo/" + extraInfo, "").statusCode());

        // Alice still has everything and can change it.
        assertTrue(send(alice, "GET", "/profiles", "").body().contains("Ada"));
        assertEquals(200, send(alice, "PUT", "/profiles/" + profile, "{\"firstName\":\"Ada2\"}").statusCode());
        assertEquals(200, send(alice, "PUT", "/logs/" + log, log(profile)).statusCode());
        assertEquals(200, send(alice, "PUT", "/extraInfo/" + extraInfo, "{\"keyTraits\":\"calm\"}").statusCode());
        assertEquals(204, send(alice, "DELETE", "/logs/" + log, "").statusCode());
        assertEquals(204, send(alice, "DELETE", "/extraInfo/" + extraInfo, "").statusCode());
    }
}
