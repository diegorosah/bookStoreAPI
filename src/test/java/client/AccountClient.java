package client;

import static io.restassured.RestAssured.given;

import java.util.Map;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Cliente da API de contas da BookStore (ToolsQA).
 * Concentra os detalhes de HTTP para que os steps descrevam apenas o comportamento.
 */
public class AccountClient {

    private static final String DEFAULT_BASE_URI = "https://bookstore.toolsqa.com";

    private final RequestSpecification spec;

    public AccountClient() {
        String baseUri = System.getProperty("baseUri", DEFAULT_BASE_URI);
        this.spec = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setBasePath("/Account/v1")
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    public Response createUser(String userName, String password) {
        return given(spec)
                .body(credentials(userName, password))
                .post("/User");
    }

    public Response generateToken(String userName, String password) {
        return given(spec)
                .body(credentials(userName, password))
                .post("/GenerateToken");
    }

    public Response getUser(String userId, String token) {
        RequestSpecification request = given(spec);
        if (token != null) {
            request.auth().oauth2(token);
        }
        return request.get("/User/{id}", userId);
    }

    public Response deleteUser(String userId, String token) {
        return given(spec)
                .auth().oauth2(token)
                .delete("/User/{id}", userId);
    }

    private static Map<String, String> credentials(String userName, String password) {
        return Map.of("userName", userName, "password", password);
    }
}
