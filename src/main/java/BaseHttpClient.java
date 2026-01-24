import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class BaseHttpClient {
    private RequestSpecification baseRequestSpec = new RequestSpecBuilder()
            .setBaseUri(URL.HOST)
            .addHeader("Content-Type", "application/json")
            .setRelaxedHTTPSValidation()
            .addFilter(new RequestLoggingFilter())
            .addFilter(new ResponseLoggingFilter())
            .addFilter(new ErrorLoggingFilter())
            .build();

    protected Response doGetRequest(String path){
        return given()
                .spec(baseRequestSpec)
                .get(path)
                .thenReturn();
    }

    protected Response doGetAuthRequest(String path, String authToken){
        return given()
                .spec(baseRequestSpec)
                .header("Authorization", authToken)
                .get(path)
                .thenReturn();
    }

    protected Response doPostRequest(String path, Object body){
        return given()
                .spec(baseRequestSpec)
                .body(body)
                .post(path)
                .thenReturn();
    }

    protected Response doPostAuthRequest(String path, Object body, String authToken){
        return given()
                .spec(baseRequestSpec)
                .header("Authorization", authToken)
                .body(body)
                .post(path)
                .thenReturn();
    }

    protected Response doPatchAuthRequest(String path, Object body, String authToken){
        return given()
                .spec(baseRequestSpec)
                .header("Authorization", authToken)
                .body(body)
                .patch(path)
                .thenReturn();
    }

    protected Response doPatchRequest(String path, Object body){
        return given()
                .spec(baseRequestSpec)
                .body(body)
                .patch(path)
                .thenReturn();
    }

    protected Response doDeleteRequest(String path, String authToken){
        return given()
                .spec(baseRequestSpec)
                .header("Authorization", authToken)
                .delete(path)
                .thenReturn();
    }
}
