package api.tests;

import api.BaseTest;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.*;

public class UserCreationTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        userSteps.deleteUser(accessToken);
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void testCreateUniqueUser() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());
        Response response = userSteps.createUser(user);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        accessToken = response.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void testCreateDuplicateUser() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        Response firstResponse = userSteps.createUser(user);
        accessToken = firstResponse.jsonPath().getString("accessToken");

        Response secondResponse = userSteps.createUser(user);

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void testCreateUserWithoutEmail() {
        User user = new User("", generateRandomPassword(), generateRandomName());

        Response response = userSteps.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    public void testCreateUserWithoutPassword() {
        User user = new User(generateUniqueEmail(), "", generateRandomName());
        Response response = userSteps.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    public void testCreateUserWithoutName() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), "");

        Response response = userSteps.createUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

}
