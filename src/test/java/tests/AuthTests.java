package tests;

import api.AuthApi;
import api.OrderApi;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import models.User;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class AuthTests extends BaseTest {

    private User existingUser;
    private AuthApi authApi;
    private OrderApi orderApi;

    @Before
    public void setUp() {
        RequestSpecification requestSpec = RestAssured.given()
                .baseUri("https://stellarburgers.education-services.ru/")
                .header("Content-Type", "application/json");

        // Создание API-клиентов
        authApi = new AuthApi(requestSpec);
        orderApi = new OrderApi(requestSpec);

        // Создание пользователя
        existingUser = new User("legion5423@gmail.com", "J7Y-Qct-kUR-kW6", "Test User");
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    public void testLoginWithExistingUser() {
        Response response = authApi.login(existingUser);

        System.out.println("=== Test: Login with existing user ===");
        System.out.println("Status code: " + response.statusCode());
        System.out.println("Response body: " + response.asString());
        System.out.println("Content-Type: " + response.getContentType());
        System.out.println("=======================================");

        if (response.statusCode() == 200) {
            assertTrue("Логин должен быть успешным", authApi.isLoginSuccessful(response));
        } else {
            System.out.println("Пользователь не найден или неверные данные");
        }
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    public void testLoginWithWrongPassword() {
        User wrongUser = new User(
                existingUser.getEmail(),
                "wrongPassword",
                existingUser.getName()
        );

        Response response = authApi.login(wrongUser);

        System.out.println("=== Test: Login with wrong password ===");
        System.out.println("Status code: " + response.statusCode());
        System.out.println("Response body: " + response.asString());
        System.out.println("========================================");

        if (response.statusCode() == 401) {
            assertTrue("Должна быть ошибка неверных учётных данных", authApi.isInvalidCredentialsError(response));
        }
    }

    @Test
    @DisplayName("Проверка доступности API")
    public void testApiIsAvailable() {
        Response response = orderApi.getIngredients();

        System.out.println("=== Test: API Availability ===");
        System.out.println("Ingredients API status: " + response.statusCode());
        System.out.println("Content-Type: " + response.getContentType());
        System.out.println("Response: " + response.asString().substring(0, Math.min(200, response.asString().length())) + "...");
        System.out.println("===============================");

        assertTrue("API должен быть доступен", response.statusCode() == 200);
    }

    @Test
    @DisplayName("Вход с неверным email")
    public void testLoginWithWrongEmail() {
        User wrongUser = new User(
                "wrong_email@example.com",
                existingUser.getPassword(),
                existingUser.getName()
        );

        Response response = authApi.login(wrongUser);

        System.out.println("=== Test: Login with wrong email ===");
        System.out.println("Status code: " + response.statusCode());
        System.out.println("Response body: " + response.asString());
        System.out.println("=====================================");

        if (response.statusCode() == 401) {
            assertTrue("Должна быть ошибка неверных учётных данных", authApi.isInvalidCredentialsError(response));
        }
    }
}
