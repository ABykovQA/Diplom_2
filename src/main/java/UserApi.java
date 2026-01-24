import io.qameta.allure.Step;
import io.restassured.response.Response;

public class UserApi extends BaseHttpClient{


    public final String createUser = "auth/register";

    public final String authUser = "auth/login";

    public final String deleteGetPatchUser = "auth/user";


    @Step("Создание нового пользователя")
    public Response createUser(User user) {
        Response response = doPostRequest(createUser, user);
        return response;
    }

    @Step("Авторизация пользователя")
    public Response authUser(User user){
        Response response = doPostRequest(authUser, user);
        return response;
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String token) {
        Response response = doDeleteRequest(deleteGetPatchUser, token);
        return response;
    }

    @Step("Получение данных о авторизованном пользователя")
    public Response getAuthUserInfo(String token){
        Response response = doGetAuthRequest(deleteGetPatchUser, token);
        return response;
    }

    @Step("Получение данных о не авторизованном пользователя")
    public Response getNoAuthUserInfo(){
        Response response = doGetRequest(deleteGetPatchUser);
        return response;
    }

    @Step("Изменение данных пользователя с авторизацией")
    public Response pathAuthUserInfo(User user, String token){
        Response response = doPatchAuthRequest(deleteGetPatchUser, user, token);
        return response;
    }

    @Step("Изменение данных пользователя без авторизации")
    public Response pathNoAuthUserInfo(User user){
        Response response = doPatchRequest(deleteGetPatchUser, user);
        return response;
    }
}
