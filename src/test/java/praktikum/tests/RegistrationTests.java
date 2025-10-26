package praktikum.tests;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import praktikum.ApiClient;
import praktikum.UserData;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

public class RegistrationTests {

    private final ApiClient api = new ApiClient();
    private String accessTokenToCleanup = null;

    @After
    public void cleanup() {
        if (accessTokenToCleanup != null) {
            api.deleteUser(accessTokenToCleanup);
        }
    }

    // Создание уникального пользователя
    @Test
    public void createUniqueUser() {
        UserData user = UserData.random();
        Response res = api.register(user);
        // ожидаем success true и accessToken
        assertEquals(200, res.statusCode());
        boolean success = res.jsonPath().getBoolean("success");
        assertTrue("В ответе ожидаем true", success);
        String token = res.jsonPath().getString("accessToken");
        assertNotNull("accessToken пустой", token);
        accessTokenToCleanup = token;
    }

    // Создание пользователя, который уже зарегистрирован
    @Test
    public void createExistingUser() {
        UserData user = UserData.random();
        // Первичная регистрация
        Response first = api.register(user);
        assertTrue(first.jsonPath().getBoolean("success"));
        String token = first.jsonPath().getString("accessToken");
        accessTokenToCleanup = token;

        // Повторная регистрация
        Response second = api.register(user);
        assertEquals(403, second.statusCode());
        boolean success = second.jsonPath().getBoolean("success");
        String message = second.jsonPath().getString("message");
        assertThat(message.toLowerCase(), containsString("user"));
    }

    // Создание пользователя без одного из обязательных полей
    @Test
    public void createUserMissingField() {
        // Пользователь без имени
        UserData user = UserData.random();

        Response res = api.register(new UserData(user.getEmail(), user.getPassword(), ""));
        assertEquals(403, res.statusCode());
        String message = res.jsonPath().getString("message");
        assertThat(message.toLowerCase(), containsString("required"));
    }
}

