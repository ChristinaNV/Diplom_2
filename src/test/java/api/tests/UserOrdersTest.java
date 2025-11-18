package api.tests;

import api.BaseTest;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class UserOrdersTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void testGetUserOrdersWithAuth() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        orderSteps.createOrderWithAuth(accessToken, getValidIngredients());

        Response response = orderSteps.getUserOrdersWithAuth(accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("total", greaterThanOrEqualTo(0))
                .body("totalToday", greaterThanOrEqualTo(0));
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    public void testGetUserOrdersWithoutAuth() {
        Response response = orderSteps.getOrdersWithoutAuth();

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

}
