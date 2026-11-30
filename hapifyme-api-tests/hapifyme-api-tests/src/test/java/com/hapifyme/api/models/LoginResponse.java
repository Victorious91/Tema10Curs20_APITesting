package com.hapifyme.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Raspunsul de la POST /user/login.php — contine Bearer token-ul (JWT). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse extends ApiResponse {

    @JsonProperty("token")
    private String token;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
