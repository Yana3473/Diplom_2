package praktikum.tests;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import praktikum.ApiClient;
import praktikum.UserData;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

public class OrdersRetrievalTests {

    private final ApiClient api = new ApiClient();
    private String accessToken = null;

    @After
    public void cleanup() {
        if (accessToken != null) {
            api.deleteUser(accessToken);
        }
    }

    // Получение заказов авторизованного пользователя
    @Test
    public void getUserOrdersAuthorized() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        accessToken = reg.jsonPath().getString("accessToken");

        Response res = api.getUserOrders(accessToken);
        assertEquals(200, res.statusCode());
        boolean success = res.jsonPath().getBoolean("success");
        assertTrue(success);
        assertNotNull(res.jsonPath().getList("orders"));
    }

    // Получение заказов неавторизованного пользователя
    @Test
    public void getUserOrdersWithoutAuthorization() {
        Response res = api.getUserOrders("");
        // Если выполнить запрос без авторизации, вернётся код ответа 401 Unauthorized и сообщение "You should be authorised"
        assertEquals(401, res.statusCode());
        String message = res.jsonPath().getString("message");
        assertThat(message.toLowerCase(), containsString("author"));
    }
}

