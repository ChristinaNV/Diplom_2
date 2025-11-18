package api.tests;

import api.BaseTest;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class UserLoginTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    public void testLoginWithExistingUser() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        Response response = userSteps.loginUser(user.getEmail(), user.getPassword());

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void testLoginWithWrongEmail() {
        Response response = userSteps.loginUser("wrong_email@test.ru", "password123");

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void testLoginWithWrongPassword() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        Response response = userSteps.loginUser(user.getEmail(), "wrong_password");

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

}
