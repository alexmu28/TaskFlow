package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.*;

import com.taskflow.backend.model.User;
import com.taskflow.backend.model.UserRole;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.service.AccountCredentialsService;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:taskflow_security;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.devtools.restart.enabled=false"
})
class SessionSecurityTest {
    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired AccountCredentialsService credentials;

    HttpClient client;

    @BeforeEach
    void setup() {
        client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    }

    HttpResponse<String> send(String path, String method, String body, String csrf) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (csrf != null) builder.header("X-CSRF-TOKEN", csrf);
        if (body != null) {
            builder.header("Content-Type", path.endsWith("/login")
                    ? "application/x-www-form-urlencoded" : "application/json");
        }
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    String csrf() throws Exception {
        var response = send("/api/auth/csrf", "GET", null, null);
        assertEquals(200, response.statusCode());
        var matcher = Pattern.compile("\\\"token\\\":\\\"([^\\\"]+)\\\"").matcher(response.body());
        assertTrue(matcher.find());
        return matcher.group(1);
    }

    String encoded(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Test
    void adminNeedsSessionAndCsrfAndLogoutEndsSession() throws Exception {
        assertEquals(401, send("/api/tasks", "GET", null, null).statusCode());
        User admin = new User("Admin de prueba");
        admin.setRole(UserRole.ADMIN);
        admin = users.save(admin);
        credentials.registerCredentials(admin.getId(), "admin-test@example.com", "contraseña-segura-prueba");

        String loginBody = "username=" + encoded("admin-test@example.com") + "&password=" + encoded("contraseña-segura-prueba");
        assertEquals(401, send("/api/auth/login", "POST", loginBody, null).statusCode());
        String wrongLogin = "username=" + encoded("admin-test@example.com") + "&password=" + encoded("contraseña-incorrecta");
        assertEquals(401, send("/api/auth/login", "POST", wrongLogin, csrf()).statusCode());
        assertEquals(204, send("/api/auth/login", "POST", loginBody, csrf()).statusCode());
        assertEquals(200, send("/api/auth/me", "GET", null, null).statusCode());
        assertEquals(200, send("/api/tasks", "GET", null, null).statusCode());
        var corsRequest = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/users"))
                .header("Origin", "http://localhost:5173").GET().build();
        var corsResponse = client.send(corsRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, corsResponse.statusCode());
        assertEquals("http://localhost:5173", corsResponse.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
        assertEquals("true", corsResponse.headers().firstValue("Access-Control-Allow-Credentials").orElse(""));
        var preflight = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/tasks"))
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type,x-csrf-token")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build();
        var preflightResponse = client.send(preflight, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, preflightResponse.statusCode());
        assertEquals("true", preflightResponse.headers().firstValue("Access-Control-Allow-Credentials").orElse(""));
        assertEquals(403, send("/api/users", "POST", "{\"name\":\"Prueba\"}", null).statusCode());
        assertEquals(200, send("/api/users", "POST", "{\"name\":\"Prueba\"}", csrf()).statusCode());
        assertEquals(204, send("/api/auth/logout", "POST", "", csrf()).statusCode());
        assertEquals(401, send("/api/tasks", "GET", null, null).statusCode());
    }

    @Test
    void ordinaryUserCannotAccessAdminData() throws Exception {
        User user = users.save(new User("Usuario de prueba"));
        credentials.registerCredentials(user.getId(), "user-test@example.com", "contraseña-segura-prueba");
        String loginBody = "username=" + encoded("user-test@example.com") + "&password=" + encoded("contraseña-segura-prueba");
        assertEquals(204, send("/api/auth/login", "POST", loginBody, csrf()).statusCode());
        assertEquals(200, send("/api/auth/me", "GET", null, null).statusCode());
        assertEquals(403, send("/api/tasks", "GET", null, null).statusCode());
    }
}
