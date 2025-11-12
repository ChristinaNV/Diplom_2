package api.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import api.models.User;

import static io.restassured.RestAssured.given;

public class UserSteps {

    private static final String CREATE_USER_URL = "/api/auth/register";
    private static final String LOGIN_USER_URL = "/api/auth/login";
    private static final String USER_URL = "/api/auth/user";

    @Step("Создать пользователя")
    public Response createUser(User user) {
        String userJson = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\", \"name\": \"%s\"}",
                user.getEmail(), user.getPassword(), user.getName()
        );

        return given()
                .contentType("application/json")
                .body(userJson)
                .when()
                .post(CREATE_USER_URL);
    }

    @Step("Логин пользователя")
    public Response loginUser(String email, String password) {
        String loginJson = String.format("{\"email\": \"%s\", \"password\": \"%s\"}", email, password);

        return given()
                .contentType("application/json")
                .body(loginJson)
                .when()
                .post(LOGIN_USER_URL);
    }

    @Step("Логин пользователя с объектом User")
    public Response loginUser(User user) {
        return loginUser(user.getEmail(), user.getPassword());
    }

    @Step("Получить access token")
    public String getAccessToken(String email, String password) {
        return loginUser(email, password)
                .then()
                .extract()
                .path("accessToken");
    }

    @Step("Получить access token по объекту User")
    public String getAccessToken(User user) {
        return getAccessToken(user.getEmail(), user.getPassword());
    }

    @Step("Удалить пользователя")
    public void deleteUser(String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            given()
                    .header("Authorization", accessToken)
                    .when()
                    .delete(USER_URL)
                    .then()
                    .statusCode(202);
        }
    }

    @Step("Обновить данные пользователя с авторизацией")
    public Response updateUser(String accessToken, User user) {
        String userJson = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\", \"name\": \"%s\"}",
                user.getEmail(), user.getPassword(), user.getName()
        );

        return given()
                .header("Authorization", accessToken)
                .contentType("application/json")
                .body(userJson)
                .when()
                .patch(USER_URL);
    }

    @Step("Обновить данные пользователя без авторизации")
    public Response updateUserWithoutAuth(User user) {
        String userJson = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\", \"name\": \"%s\"}",
                user.getEmail(), user.getPassword(), user.getName()
        );

        return given()
                .contentType("application/json")
                .body(userJson)
                .when()
                .patch(USER_URL);
    }

    @Step("Получить данные пользователя")
    public Response getUserInfo(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(USER_URL);
    }
}
