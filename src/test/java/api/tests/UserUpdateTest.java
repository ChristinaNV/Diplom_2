package api.tests;

import api.BaseTest;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.*;


public class UserUpdateTest extends BaseTest {

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение email с авторизацией")
    public void testUpdateEmailWithAuth() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        User updatedUser = new User(generateUniqueEmail(), user.getPassword(), user.getName());

        Response response = userSteps.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(updatedUser.getEmail().toLowerCase()))
                .body("user.name", equalTo(updatedUser.getName()));
    }

    @Test
    @DisplayName("Изменение имени с авторизацией")
    public void testUpdateNameWithAuth() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        User updatedUser = new User(user.getEmail(), user.getPassword(), "Updated Name");

        Response response = userSteps.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(updatedUser.getName()));
    }

    @Test
    @DisplayName("Изменение пароля с авторизацией")
    public void testUpdatePasswordWithAuth() {
        User user = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        userSteps.createUser(user);
        accessToken = userSteps.getAccessToken(user);

        User updatedUser = new User(user.getEmail(), "newpassword123", user.getName());

        Response response = userSteps.updateUser(accessToken, updatedUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(user.getEmail().toLowerCase()))
                .body("user.name", equalTo(user.getName()));
    }

    @Test
    @DisplayName("Изменение данных без авторизации")
    public void testUpdateUserWithoutAuth() {
        User updatedUser = new User(generateUniqueEmail(), generateRandomPassword(), generateRandomName());

        Response response = userSteps.updateUserWithoutAuth(updatedUser);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

}
