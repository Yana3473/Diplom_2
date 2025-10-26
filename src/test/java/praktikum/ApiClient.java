package praktikum;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

//Базовый URI и общие методы.

public class ApiClient {

    static {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    @Step("Регистрация пользователя: {user.email}")
    public Response register(UserData user) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", user.getEmail());
        body.put("password", user.getPassword());
        body.put("name", user.getName());

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post("/api/auth/register")
                .andReturn();
    }

    @Step("Авторизация пользователя: {email}")
    public Response login(String email, String password) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        return given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post("/api/auth/login")
                .andReturn();
    }

    @Step("Удаление пользователя по токену")
    public Response deleteUser(String accessToken) {
        if (accessToken == null) {
            return null;
        }
        return given()
                .header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user")
                .andReturn();
    }

    @Step("Обновление данных пользователя")
    public Response updateUser(String accessToken, Map<String, Object> updateFields) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(updateFields)
                .when()
                .patch("/api/auth/user")
                .andReturn();
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get("/api/ingredients")
                .andReturn();
    }

    @Step("Создание заказа")
    public Response createOrder(String accessToken, Object body) {
        if (accessToken != null) {
            return given()
                    .header("Content-type", "application/json")
                    .header("Authorization", accessToken)
                    .body(body)
                    .when()
                    .post("/api/orders")
                    .andReturn();
        } else {
            return given()
                    .header("Content-type", "application/json")
                    .body(body)
                    .when()
                    .post("/api/orders")
                    .andReturn();
        }
    }

    @Step("Получение заказов пользователя")
    public Response getUserOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get("/api/orders")
                .andReturn();
    }
}
