package api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import api.models.User;
import org.junit.BeforeClass;
import api.steps.OrderSteps;
import api.steps.UserSteps;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.given;

public class BaseTest {

    // Базовые URL и endpoints
    protected static final String BASE_URL = "https://stellarburgers.education-services.ru";
    protected static final String CREATE_USER_URL = "/api/auth/register";
    protected static final String LOGIN_USER_URL = "/api/auth/login";
    protected static final String USER_URL = "/api/auth/user";
    protected static final String ORDERS_URL = "/api/orders";

    // Экземпляры классов шагов для использования в тестах
    protected final UserSteps userSteps = new UserSteps();
    protected final OrderSteps orderSteps = new OrderSteps();

    @BeforeClass
    public static void setUp() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.filters(
                new RequestLoggingFilter(),
                new ResponseLoggingFilter(),
                new AllureRestAssured()
        );
    }

    /**
     * Универсальный метод для получения access token
     */
    protected String getAccessToken(String email, String password) {
        return given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"email\": \"%s\", \"password\": \"%s\"}", email, password))
                .when()
                .post(LOGIN_USER_URL)
                .then()
                .extract()
                .path("accessToken");
    }

    /**
     * Универсальный метод для удаления пользователя
     */
    protected void deleteUser(String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            given()
                    .header("Authorization", accessToken)
                    .when()
                    .delete(USER_URL)
                    .then()
                    .statusCode(202);
        }
    }

    /**
     * Генерация уникального email для тестов
     */
    protected String generateUniqueEmail() {
        return "test_user_" + System.currentTimeMillis() + "@test.ru";
    }

    /**
     * Создание тестового пользователя и получение токена
     */
    protected Object[] createTestUser() {
        String email = generateUniqueEmail();
        String password = "password123";
        String name = "Test User";

        User user = new User(email, password, name);

        userSteps.createUser(user);
        String accessToken = userSteps.getAccessToken(user);

        return new Object[]{user, accessToken};
    }

    /**
     * Получение валидных ингредиентов для тестов
     */
    protected List<String> getValidIngredients() {
        return Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f");
    }

    /**
     * Получение невалидных ингредиентов для тестов
     */
    protected List<String> getInvalidIngredients() {
        return Arrays.asList("invalid_hash_123", "invalid_hash_456");
    }

    /**
     * Получение пустых ингредиентов для тестов
     */
    protected List<String> getEmptyIngredients() {
        return Collections.emptyList();
    }

    /**
     * Получение одного валидного ингредиента для тестов
     */
    protected List<String> getSingleIngredient() {
        return Collections.singletonList("61c0c5a71d1f82001bdaaa6d");
    }

    /**
     * Получение нескольких ингредиентов для тестов
     */
    protected List<String> getMultipleIngredients() {
        return Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f", "61c0c5a71d1f82001bdaaa72");
    }

}
