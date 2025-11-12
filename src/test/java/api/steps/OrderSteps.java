package api.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderSteps {

    private static final String ORDERS_URL = "/api/orders";

    @Step("Создать заказ с авторизацией")
    public Response createOrderWithAuth(String accessToken, List<String> ingredients) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("ingredients", ingredients);

        return given()
                .header("Authorization", accessToken)
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post(ORDERS_URL);
    }

    @Step("Создать заказ без авторизации")
    public Response createOrderWithoutAuth(List<String> ingredients) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("ingredients", ingredients);

        return given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post(ORDERS_URL);
    }

    @Step("Получить заказы пользователя с авторизацией")
    public Response getUserOrdersWithAuth(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS_URL);
    }

    @Step("Получить заказы без авторизации")
    public Response getOrdersWithoutAuth() {
        return given()
                .when()
                .get(ORDERS_URL);
    }

    @Step("Создать заказ с ингредиентами (универсальный метод)")
    public Response createOrder(String accessToken, List<String> ingredients) {
        if (accessToken != null && !accessToken.isEmpty()) {
            return createOrderWithAuth(accessToken, ingredients);
        } else {
            return createOrderWithoutAuth(ingredients);
        }
    }

    @Step("Получить все заказы (универсальный метод)")
    public Response getOrders(String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            return getUserOrdersWithAuth(accessToken);
        } else {
            return getOrdersWithoutAuth();
        }
    }

}
