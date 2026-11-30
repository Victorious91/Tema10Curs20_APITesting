package com.hapifyme.api.tests;

import com.hapifyme.api.client.UserApiClient;
import com.hapifyme.api.models.ApiResponse;
import com.hapifyme.api.models.LoginRequest;
import com.hapifyme.api.models.LoginResponse;
import com.hapifyme.api.models.ProfileResponse;
import com.hapifyme.api.models.RegisterRequest;
import com.hapifyme.api.models.RegisterResponse;
import com.hapifyme.api.models.TokenResponse;
import com.hapifyme.api.models.UpdateProfileRequest;
import com.hapifyme.api.utils.ApiPoller;
import com.hapifyme.api.utils.DataGenerator;
import io.restassured.response.Response;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * Test E2E pe ciclul de viata al unui utilizator hapifyMe:
 * Register -> (Awaitility) Token -> Confirm -> Login -> Get Profile -> Update -> Delete -> Negative checks.
 *
 * Pasii sunt inlantuiti cu dependsOnMethods: daca un pas pica, urmatorii sunt marcati SKIPPED,
 * nu FAILED, ca sa vezi imediat unde e problema reala.
 *
 * Atentie: API-ul raspunde uneori cu HTTP 200 si la erori (ex: "User not found."), de aceea
 * validam mereu si campul "status" din body, nu doar status code-ul.
 */
public class UserLifecycleTest {

    private static final String SUCCESS = "success";
    private static final String ERROR = "error";

    private UserApiClient api;

    // Date generate la inceput — unice la fiecare rulare
    private String email;
    private String password;
    private String firstName;
    private String lastName;

    // Date extrase din raspunsuri si folosite in pasii urmatori
    private String username;
    private String userId;
    private String apiKey;
    private String confirmationToken;
    private String bearerToken;

    private boolean userDeleted = false;

    @BeforeClass
    public void setUp() {
        api = new UserApiClient();

        email = DataGenerator.uniqueEmail();
        password = DataGenerator.password();
        firstName = DataGenerator.firstName();
        lastName = DataGenerator.lastName();
    }

    // ===================== 1. CREATE =====================

    @Test(description = "POST /user/register.php -> 201, extrage api_key, user_id si username")
    public void step01_registerUser() {
        Response response = api.register(new RegisterRequest(email, password, firstName, lastName));

        assertEquals(response.statusCode(), 201, "Status la register");
        RegisterResponse body = response.as(RegisterResponse.class);
        assertEquals(body.getStatus(), SUCCESS, "Campul status la register");

        userId = body.getUserId();
        apiKey = body.getApiKey();
        username = body.getUsername(); // generat de server din nume, ex: "ion_pop"

        assertNotNull(userId, "user_id");
        assertNotNull(apiKey, "api_key");
        assertNotNull(username, "username");
    }

    @Test(dependsOnMethods = "step01_registerUser",
            description = "Awaitility: asteapta confirmation_token pe /user/retrieve_token.php")
    public void step02_waitForConfirmationToken() {
        Response response = ApiPoller.pollUntil(
                "confirmation_token pentru " + username,
                () -> api.retrieveToken(apiKey, username),
                r -> r.statusCode() == 200 && r.as(TokenResponse.class).getConfirmationToken() != null
        );

        confirmationToken = response.as(TokenResponse.class).getConfirmationToken();
        assertNotNull(confirmationToken, "confirmation_token");
    }

    // ===================== 2. CONFIRM =====================

    @Test(dependsOnMethods = "step02_waitForConfirmationToken",
            description = "GET /user/confirm_email.php?token=... -> cont activat")
    public void step03_confirmEmail() {
        Response response = api.confirmEmail(confirmationToken);

        assertSuccess(response, 200, "confirm_email");
    }

    // ===================== 3. AUTHENTICATE =====================

    @Test(dependsOnMethods = "step03_confirmEmail",
            description = "POST /user/login.php cu username (nu email) -> Bearer token")
    public void step04_login() {
        Response response = api.login(new LoginRequest(username, password));

        assertSuccess(response, 200, "login");
        bearerToken = response.as(LoginResponse.class).getToken();
        assertNotNull(bearerToken, "Bearer token");
    }

    // ===================== 4. READ & VALIDATE =====================

    @Test(dependsOnMethods = "step04_login",
            description = "GET /user/get_profile.php?user_id=... -> datele corespund cu register")
    public void step05_getProfileAndValidate() {
        Response response = api.getProfile(apiKey, userId);

        assertSuccess(response, 200, "get_profile");
        ProfileResponse profile = profileFrom(response);

        assertEquals(profile.getId(), userId, "user_id din profil");
        assertEquals(profile.getEmail(), email, "Email din profil");
        assertEquals(profile.getFirstName(), firstName, "Prenume din profil");
        assertEquals(profile.getLastName(), lastName, "Nume din profil");
    }

    // ===================== 5. UPDATE =====================

    @Test(dependsOnMethods = "step05_getProfileAndValidate",
            description = "PUT /user/update_profile.php -> 200, prenumele se schimba")
    public void step06_updateProfile() {
        String updatedFirstName = DataGenerator.firstName() + "Updated";

        Response response = api.updateProfile(apiKey,
                new UpdateProfileRequest(userId, updatedFirstName, lastName, email));

        assertSuccess(response, 200, "update_profile");

        // Verificare suplimentara: modificarea chiar s-a salvat
        ProfileResponse profile = profileFrom(api.getProfile(apiKey, userId));
        assertEquals(profile.getFirstName(), updatedFirstName, "Prenume dupa update");
        assertEquals(profile.getLastName(), lastName, "Numele nu trebuia sa se schimbe");
    }

    // ===================== 6. DELETE =====================

    @Test(dependsOnMethods = "step06_updateProfile",
            description = "DELETE /user/delete_profile.php cu Bearer token -> 200")
    public void step07_deleteProfile() {
        Response response = api.deleteProfile(bearerToken, userId);

        assertSuccess(response, 200, "delete_profile");
        userDeleted = true;
    }

    @Test(dependsOnMethods = "step07_deleteProfile",
            description = "Negative: get_profile dupa delete -> status=error, 'User not found.' (HTTP 200)")
    public void step08_profileNotFoundAfterDelete() {
        Response response = api.getProfile(apiKey, userId);

        // API-ul clasic intoarce HTTP 200 si la aceasta eroare
        assertEquals(response.statusCode(), 200, "HTTP status la get_profile dupa delete");
        ApiResponse body = response.as(ApiResponse.class);
        assertEquals(body.getStatus(), ERROR, "Campul status");
        assertEquals(body.getMessage(), "User not found.", "Mesajul de eroare");
    }

    @Test(dependsOnMethods = "step07_deleteProfile",
            description = "Negative (optional): login dupa delete -> 401")
    public void step09_loginFailsAfterDelete() {
        Response response = api.login(new LoginRequest(username, password));

        assertEquals(response.statusCode(), 401, "Status la login dupa delete");
        assertEquals(response.as(ApiResponse.class).getStatus(), ERROR, "Campul status");
    }

    // ===================== CLEANUP =====================

    /**
     * Plasa de siguranta: daca testul a picat intre login si delete, stergem userul
     * ca sa nu ramana date de test in sistem (testele trebuie sa fie independente).
     */
    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        if (!userDeleted && bearerToken != null && userId != null) {
            api.deleteProfile(bearerToken, userId);
        }
    }

    // ===================== Helpers =====================

    /** Profilul vine in obiectul "user": {"status":"success","user":{...}}. */
    private static ProfileResponse profileFrom(Response response) {
        return response.jsonPath().getObject("user", ProfileResponse.class);
    }

    /** Verifica status code-ul SI campul "status" din body (API-ul da 200 si la unele erori). */
    private static void assertSuccess(Response response, int expectedStatusCode, String step) {
        assertEquals(response.statusCode(), expectedStatusCode, "HTTP status la " + step);
        assertEquals(response.as(ApiResponse.class).getStatus(), SUCCESS,
                "Campul status la " + step + ". Raspuns: " + response.asString());
    }
}
