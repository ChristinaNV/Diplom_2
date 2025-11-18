package api;

import com.github.javafaker.Faker;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import api.models.User;
import io.restassured.response.Response;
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
    protected static final String INGREDIENTS_URL = "/api/ingredients";

    // Экземпляры классов шагов для использования в тестах
    protected final UserSteps userSteps = new UserSteps();
    protected final OrderSteps orderSteps = new OrderSteps();
    protected final Faker faker = new Faker();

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
     * Генерация уникального email для тестов
     */
    protected String generateUniqueEmail() {
        return faker.internet().emailAddress();
    }

    /**
     * Генерация случайного имени
     */
    protected String generateRandomName() {
        return faker.name().firstName();
    }

    /**
     * Генерация случайного пароля
     */
    protected String generateRandomPassword() {
        return faker.internet().password(8, 12, true, true, true);
    }

    /**
     * Создание тестового пользователя и получение токена
     */
    protected Object[] createTestUser() {
        String email = generateUniqueEmail();
        String password = generateRandomPassword();
        String name = generateRandomName();

        User user = new User(email, password, name);

        userSteps.createUser(user);
        String accessToken = userSteps.getAccessToken(user);

        return new Object[]{user, accessToken};
    }

    /**
     * Получение валидных ингредиентов из API
     */
    protected List<String> getValidIngredients() {
        Response response = given()
                .when()
                .get(INGREDIENTS_URL);

        List<String> ingredients = response.jsonPath().getList("data._id");
        return ingredients.subList(0, Math.min(2, ingredients.size())); // Берем первые 2 ингредиента
    }

    /**
     * Получение всех доступных ингредиентов
     */
    protected List<String> getAllIngredients() {
        Response response = given()
                .when()
                .get(INGREDIENTS_URL);

        return response.jsonPath().getList("data._id");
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
        List<String> allIngredients = getAllIngredients();
        return Collections.singletonList(allIngredients.get(0));
    }

    /**
     * Получение нескольких ингредиентов для тестов
     */
    protected List<String> getMultipleIngredients() {
        List<String> allIngredients = getAllIngredients();
        return allIngredients.subList(0, Math.min(3, allIngredients.size()));
    }
}
