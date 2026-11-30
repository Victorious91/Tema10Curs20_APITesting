package com.hapifyme.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Body pentru POST /user/login.php.
 * Atentie: API-ul clasic accepta doar username-ul, nu email-ul.
 */
public class LoginRequest {

    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
