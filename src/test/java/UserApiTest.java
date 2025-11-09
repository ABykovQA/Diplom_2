import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.DisplayName;

import static org.hamcrest.Matchers.equalTo;

public class UserApiTest {

    User user;

    User userNew;

    User testUser;

    private String token;

    private String tokenNew;


    @Before
    public void setUp(){
        user = new User("mishanya@yandex.ru", "password","mishanya");
        userNew = new User("Aleshka@yandextest.ru", "passwordnew","Aleshka");
        testUser = new User("test-data@yandex.ru","password", "Username");
    }

    @Test
    @DisplayName("Создание пользователя все поля")
    @Description("Создаем 1 пользователя, проверяем ответ")
    public void createUserTest() {
        UserApi userApi = new UserApi();
        Response response = userApi.createUser(user);
        response.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание 2-х одинаковых пользователей")
    @Description("Создаем дубликат пользователя, проверяем ответ")
    public void createDoubleUserTest() {
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.createUser(user);
        response.then().assertThat().statusCode(403).and().body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя незаполненное 1 поле")
    @Description("Поле password оставляем пустым")
    public void createUserNoPassTest() {
        UserApi userApi = new UserApi();
        User userNoPass = new User("mishanya@yandex.ru", "","mishanya");
        Response response = userApi.createUser(userNoPass);
        response.then().assertThat().statusCode(403).and().body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Авторизация все поля")
    @Description("Авторизация со всеми обязательными полями")
    public void authUserTest() {
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        response.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Авторизация c неверным логином")
    @Description("Авторизация c неверным логином")
    public void authFakeLoginTest(){
        UserApi userApi = new UserApi();
        User fakeUser = new User("fakemishanya@yandex.ru", "password");
        userApi.createUser(user);
        Response response = userApi.authUser(fakeUser);
        response.then().assertThat().statusCode(401).and().body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Удаление пользователя")
    public void deleteUserTest() {
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");
        Response responseDelete = userApi.deleteUser(token);
        responseDelete.then().assertThat().statusCode(202).and().body("message", equalTo("User successfully removed"));
    }

//    Следующий тест для самоуспокоения, если лишнее удалю
    @Test
    @DisplayName("Запрос данных пользователя c авторизацией")
    @Description("Авторизация и запрос данных")
    public void getUserInfoTest(){
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");
        Response responseGet = userApi.getAuthUserInfo(token);
        responseGet.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

//    Следующий тест для самоуспокоения, если лишнее удалю
    @Test
    @DisplayName("Запрос данных пользователя без авторизацией")
    @Description("запрос данных")
    public void getNoAuthUserInfoTest(){
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response responseGet = userApi.getNoAuthUserInfo();
        responseGet.then().assertThat().statusCode(401).and().body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение данных пользователя с авторизацией")
    @Description("Изменяем все поля")
    public void patchAllUserInfoTest(){
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");
        Response responsePatch = userApi.pathAuthUserInfo(userNew, token);
        responsePatch.then().assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Изменение данных пользователя сущ.email")
    @Description("Изменяем все поля, пользователь с таким email существует")
    public void patchAllUserInfoBadEmailTest(){
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");
        Response responsePatch = userApi.pathAuthUserInfo(testUser, token);
        responsePatch.then().assertThat().statusCode(403).and().body("message", equalTo("User with such email already exists"));
    }

    @Test
    @DisplayName("Изменение данных пользователя без авторизации")
    @Description("Изменяем все поля без авторизации")
    public void patchAllUserInfoNoAuthTest(){
        UserApi userApi = new UserApi();
        userApi.createUser(user);
        Response response = userApi.authUser(user);
        token = response.jsonPath().getString("accessToken");
        Response responsePatch = userApi.pathNoAuthUserInfo(userNew);
        responsePatch.then().assertThat().statusCode(401).and().body("message", equalTo("You should be authorised"));
    }

    @After
    public void tearDown(){
        UserApi userApi = new UserApi();
        Response response = userApi.authUser(user);
        Response responseNew = userApi.authUser(userNew);
        token = response.jsonPath().getString("accessToken");
        tokenNew = responseNew.jsonPath().getString("accessToken");
        if(token != null) {
            userApi.deleteUser(token);
        } else if(tokenNew != null){
            userApi.deleteUser(tokenNew);
        } else {
        }
    }
}