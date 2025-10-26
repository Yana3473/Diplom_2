package praktikum.tests;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import praktikum.ApiClient;
import praktikum.UserData;
import com.github.javafaker.Faker;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

public class LoginTests {

    private final ApiClient api = new ApiClient();
    private final Faker faker = new Faker();
    private String accessTokenToCleanup = null;

    @After
    public void cleanup() {
        if (accessTokenToCleanup != null) {
            api.deleteUser(accessTokenToCleanup);
        }
    }

    // Логин под существующим пользователем
    @Test
    public void loginExistingUser() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        String token = reg.jsonPath().getString("accessToken");
        accessTokenToCleanup = token;

        Response login = api.login(user.getEmail(), user.getPassword());
        assertEquals(200, login.statusCode());
        assertTrue(login.jsonPath().getBoolean("success"));
        String access = login.jsonPath().getString("accessToken");
        assertNotNull(access);
        assertThat(access.toLowerCase(), containsString("bearer"));
    }

    // Логин с неверным логином и паролем
    @Test
    public void loginWrongCredentials() {
        String fakeEmail = faker.internet().emailAddress();
        String fakePassword = faker.internet().password(6, 10);
        Response login = api.login(fakeEmail, fakePassword);
        // Если логин или пароль неверные, или нет одного из полей, вернётся код ответа 401 Unauthorized и сообщение "email or password are incorrect"
        assertEquals(401, login.statusCode());
        String message = login.jsonPath().getString("message");
        assertThat(message.toLowerCase(), containsString("email"));
    }
}
