package com.hapifyme.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Body pentru PUT /user/update_profile.php.
 * API-ul cere OBLIGATORIU first_name, last_name si email
 * (altfel raspunde: "First name, last name, and email are required.").
 */
public class UpdateProfileRequest {

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    @JsonProperty("email")
    private String email;

    public UpdateProfileRequest() {
    }

    public UpdateProfileRequest(String userId, String firstName, String lastName, String email) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
