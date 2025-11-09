import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.*;

public class OrderApiTest {

    User user;

    UserApi userApi;

    Order order;

    Order fakeOrder;

    Order nullOrder;

    String token;

    List<String> ingredients;

    List<String> fakeIngredients;

    List<String> nullIngredients;

    @Before
    public void setUp() {
        ingredients = Arrays.asList("61c0c5a71d1f82001bdaaa6f", "61c0c5a71d1f82001bdaaa72", "61c0c5a71d1f82001bdaaa6c");
        fakeIngredients = Arrays.asList("FAKE", "FAKE", "FAKE");
        nullIngredients = Arrays.asList();
        order = new Order(ingredients);
        fakeOrder = new Order(fakeIngredients);
        nullOrder = new Order(nullIngredients);
        user = new User("mishanya@yandex.ru", "password","mishanya");
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");

    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("Создаем реальный заказ")
    public void createAuthOrderTest() {
        OrderApi orderApi = new OrderApi();
        Response response = orderApi.createAuthOrder(order,token);
        response.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентами")
    @Description("Создаем null заказ")
    public void createAuthNullOrderTest() {
        OrderApi orderApi = new OrderApi();
        Response response = orderApi.createAuthOrder(nullOrder,token);
        response.then().assertThat().statusCode(400).and().body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией fake ингредиентами")
    @Description("хэш ингридиентов указаны неверно")
    public void createAuthFakeOrderTest() {
        OrderApi orderApi = new OrderApi();
        Response response = orderApi.createAuthOrder(fakeOrder,token);
        response.then().assertThat().statusCode(500);
    }

    /*Вот тут прям мега вопрос к разработчикам. С точки зрения теста всё ок.
    Ответ соответствует примеру документации. Показывает только 1 ингридиент.
            Но с точки зрения пользователя доставки это бред.
    С другой стороны хочешь полный функционал регайся */
    @Test
    @DisplayName("Создание заказа без авторизации, но c ингредиентами")
    public void createNoAuthOrderTest() {
        OrderApi orderApi = new OrderApi();
        Response response = orderApi.createNoAuthOrder(order);
        response.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Получение списка заказов конкретного auth пользователя")
    @Description("Создаем 2 заказа b ")
    public void getAuthOrder() {
        OrderApi orderApi = new OrderApi();
        orderApi.createAuthOrder(order, token);
        orderApi.createAuthOrder(order, token);
        Response response = orderApi.getAuthOrder(token);
        response.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Получение списка заказов неавторизованный пользователь")
    @Description("Создаем 2 заказа")
    public void getOrder() {
        OrderApi orderApi = new OrderApi();
        orderApi.createAuthOrder(order, token);
        orderApi.createAuthOrder(order, token);
        Response response = orderApi.getOrder();
        response.then().assertThat().statusCode(401).and().body("message", equalTo( "You should be authorised"));
    }

    @After
    public void tearDown(){
        UserApi userApi = new UserApi();
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");
        if(token != null) {
            userApi.deleteUser(token);
        }
    }
}