package api.tests;

import api.BaseTest;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class OrderCreationTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и с ингредиентами")
    public void testCreateOrderWithAuthAndIngredients() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        Response response = orderSteps.createOrderWithAuth(accessToken, getValidIngredients());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("order._id", notNullValue())
                .body("name", notNullValue())
                .body("order.ingredients", not(empty()));
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    public void testCreateOrderWithoutAuthWithIngredients() {
        Response response = orderSteps.createOrderWithoutAuth(getValidIngredients());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("name", notNullValue())
                .body("order.ingredients", not(empty()));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентов")
    public void testCreateOrderWithAuthWithoutIngredients() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        Response response = orderSteps.createOrderWithAuth(accessToken, getEmptyIngredients());

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации без ингредиентов")
    public void testCreateOrderWithoutAuthWithoutIngredients() {
        Response response = orderSteps.createOrderWithoutAuth(getEmptyIngredients());

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void testCreateOrderWithInvalidIngredientHash() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        Response response = orderSteps.createOrderWithAuth(accessToken, getInvalidIngredients());

        response.then()
                .statusCode(500);
    }
}
