package com.hapifyme.api.client;

import com.hapifyme.api.models.LoginRequest;
import com.hapifyme.api.models.RegisterRequest;
import com.hapifyme.api.models.UpdateProfileRequest;
import com.hapifyme.api.utils.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Toate request-urile catre /user/*.php intr-un singur loc.
 * Testul doar apeleaza metode si valideaza — fara URL-uri sau headere duplicate.
 *
 * Autentificare (din Swagger, ambele pe headerul "Authorization"):
 *  - ApiKeyAuth -> Authorization: <api_key>          retrieve_token, get_profile, update_profile
 *  - bearerAuth -> Authorization: Bearer <jwt token>  delete_profile
 */
public class UserApiClient {

    private static final String AUTHORIZATION = "Authorization";

    private final RequestSpecification baseSpec;

    public UserApiClient() {
        this.baseSpec = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .build();
    }

    // ---------------- Create ----------------

    public Response register(RegisterRequest body) {
        return send(given(baseSpec)
                .body(body)
                .post(ConfigManager.endpoint("register")));
    }

    /** Folosit de ApiPoller pentru a astepta generarea token-ului de confirmare. */
    public Response retrieveToken(String apiKey, String usernameOrEmail) {
        return send(withApiKey(apiKey)
                .queryParam("username_or_email", usernameOrEmail)
                .get(ConfigManager.endpoint("retrieve.token")));
    }

    // ---------------- Confirm ----------------

    public Response confirmEmail(String confirmationToken) {
        return send(given(baseSpec)
                .queryParam("token", confirmationToken)
                .get(ConfigManager.endpoint("confirm.email")));
    }

    // ---------------- Authenticate ----------------

    public Response login(LoginRequest body) {
        return send(given(baseSpec)
                .body(body)
                .post(ConfigManager.endpoint("login")));
    }

    // ---------------- Read ----------------

    /** user_id este obligatoriu la get_profile. */
    public Response getProfile(String apiKey, String userId) {
        return send(withApiKey(apiKey)
                .queryParam("user_id", userId)
                .get(ConfigManager.endpoint("get.profile")));
    }

    // ---------------- Update ----------------

    /** API-ul cere obligatoriu first_name, last_name si email in body. */
    public Response updateProfile(String apiKey, UpdateProfileRequest body) {
        return send(withApiKey(apiKey)
                .body(body)
                .put(ConfigManager.endpoint("update.profile")));
    }

    // ---------------- Delete ----------------

    public Response deleteProfile(String bearerToken, String userId) {
        return send(withBearer(bearerToken)
                .queryParam("user_id", userId)
                .delete(ConfigManager.endpoint("delete.profile")));
    }

    // ---------------- Helpers ----------------

    /** ApiKeyAuth: cheia simpla, FARA prefixul "Bearer". */
    private RequestSpecification withApiKey(String apiKey) {
        return given(baseSpec).header(AUTHORIZATION, apiKey);
    }

    /** bearerAuth: token-ul JWT primit la login. */
    private RequestSpecification withBearer(String token) {
        return given(baseSpec).header(AUTHORIZATION, "Bearer " + token);
    }

    /** Logheaza status + body (fara headere, ca output-ul sa fie lizibil) si intoarce raspunsul. */
    private Response send(Response response) {
        ValidatableResponse then = response.then();
        then.log().status().log().body();
        return then.extract().response();
    }
}
