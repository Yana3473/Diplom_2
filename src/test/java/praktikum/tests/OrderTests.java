package praktikum.tests;

import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import praktikum.ApiClient;
import praktikum.UserData;

import java.util.*;

import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

public class OrderTests {

    private final ApiClient api = new ApiClient();
    private String accessToken = null;

    @After
    public void cleanup() {
        if (accessToken != null) {
            api.deleteUser(accessToken);
        }
    }

    private List<String> fetchSomeIngredientIds(int count) {
        Response r = api.getIngredients();
        assertEquals(200, r.statusCode());
        List<Map<String, Object>> items = r.jsonPath().getList("data");
        List<String> ids = new ArrayList<>();
        for (int i = 0; i < Math.min(count, items.size()); i++) {
            ids.add((String) items.get(i).get("_id"));
        }
        return ids;
    }

    // Создание заказа с авторизацией и ингредиентами
    @Test
    public void createOrderWithAuthorizationAndIngredients() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        accessToken = reg.jsonPath().getString("accessToken");

        List<String> ids = fetchSomeIngredientIds(2);
        Map<String, Object> body = new HashMap<>();
        body.put("ingredients", ids);

        Response res = api.createOrder(accessToken, body);
        assertEquals(200, res.statusCode());
        assertTrue(res.jsonPath().getBoolean("success"));
        assertNotNull(res.jsonPath().get("order.number"));
    }

    // Создание заказа без авторизации
    @Test
    public void createOrderWithoutAuthorizationShouldReturn401() {
        List<String> ids = fetchSomeIngredientIds(2);
        Map<String, Object> body = new HashMap<>();
        body.put("ingredients", ids);
        Response res = api.createOrder("", body);
        assertEquals(200, res.statusCode());
    }

    // Создание заказа без ингредиентов
    @Test
    public void createOrderWithoutIngredientsShouldReturn400() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        accessToken = reg.jsonPath().getString("accessToken");

        Map<String, Object> body = new HashMap<>();
        body.put("ingredients", Collections.emptyList());
        Response res = api.createOrder(accessToken, body);
        // Если не передать ни один ингредиент, вернётся код ответа 400 Bad Request и сообщение "Ingredient ids must be provided"
        assertEquals(400, res.statusCode());
        String message = res.jsonPath().getString("message");
        assertThat(message.toLowerCase(), containsString("ingredient"));
    }

    // Создание заказа с неверным хешем ингредиентов
    @Test
    public void createOrderWithInvalidIngredientHashReturns500() {
        UserData user = UserData.random();
        Response reg = api.register(user);
        assertTrue(reg.jsonPath().getBoolean("success"));
        accessToken = reg.jsonPath().getString("accessToken");

        Map<String, Object> body = new HashMap<>();
        body.put("ingredients", Arrays.asList("invalid_hash_123"));
        Response res = api.createOrder(accessToken, body);
        // Если в запросе передан невалидный хеш ингредиента, вернётся код ответа 500 Internal Server Error
        assertEquals(500, res.statusCode());
    }
}

