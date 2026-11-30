package com.hapifyme.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Raspunsul de la POST /user/register.php (201).
 * Username-ul e generat de server din nume (ex: "ion_pop") — il folosim la login.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegisterResponse extends ApiResponse {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("api_key")
    private String apiKey;

    @JsonProperty("username")
    private String username;

    @JsonProperty("confirmation_token")
    private String confirmationToken;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getConfirmationToken() { return confirmationToken; }
    public void setConfirmationToken(String confirmationToken) { this.confirmationToken = confirmationToken; }
}
