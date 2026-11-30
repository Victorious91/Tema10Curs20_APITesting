package com.hapifyme.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Raspunsul de la GET /user/retrieve_token.php. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenResponse extends ApiResponse {

    @JsonProperty("confirmation_token")
    private String confirmationToken;

    public String getConfirmationToken() { return confirmationToken; }
    public void setConfirmationToken(String confirmationToken) { this.confirmationToken = confirmationToken; }
}
