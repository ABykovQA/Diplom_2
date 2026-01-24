import io.qameta.allure.Step;
import io.restassured.response.Response;

public class OrderApi extends BaseHttpClient{

    public final String createOrder = "orders";

    @Step("Создание заказа с авторизацией")
    public Response createAuthOrder(Order order, String token){
        Response response = doPostAuthRequest(createOrder, order, token);
        return response;
    }

    @Step("Создание заказа без авторизации")
    public Response createNoAuthOrder(Order order){
        Response response = doPostRequest(createOrder, order);
        return response;
    }

    @Step("Получить заказы с авторизацией")
    public Response getAuthOrder(String token){
        Response response = doGetAuthRequest(createOrder, token);
        return response;
    }

    @Step("Получить заказы без авторизации")
    public Response getOrder(){
        Response response = doGetRequest(createOrder);
        return response;
    }
}
