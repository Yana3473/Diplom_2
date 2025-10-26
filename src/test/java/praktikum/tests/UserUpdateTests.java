package praktikum.tests;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import praktikum.ApiClient;
import praktikum.UserData;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

public class UserUpdateTests {

    private final ApiClient api = new ApiClient();
    private String accessToken = null;

    @After
    public void cleanup() {
        if (accessToken != null) {
            api.deleteUser(accessToken);
        }
    }

    // Изменение данных пользователя с авторизацией
    @Test
    public void updateWithAuthorization() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        accessToken = reg.jsonPath().getString("accessToken");

        Map<String, Object> updated = new HashMap<>();
        updated.put("name", "NewName" + System.currentTimeMillis());
        Response upd = api.updateUser(accessToken, updated);

        assertEquals(200, upd.statusCode());
        assertTrue(upd.jsonPath().getBoolean("success"));
        assertThat(upd.jsonPath().getString("user.name"), containsString("NewName"));
    }

    // Изменение данных пользователя без авторизации
    @Test
    public void updateWithoutAuthorizationReturnsError() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        accessToken = reg.jsonPath().getString("accessToken");

        Map<String, Object> updated = new HashMap<>();
        updated.put("name", "ShouldNotWork");

        Response res = api.updateUser("", updated);
        // Если выполнить запрос без авторизации, вернётся код ответа 401 Unauthorized и сообщение "You should be authorised"
        assertEquals(401, res.statusCode());
        String message = res.jsonPath().getString("message");
        assertThat(message.toLowerCase(), containsString("author"));
    }
}

