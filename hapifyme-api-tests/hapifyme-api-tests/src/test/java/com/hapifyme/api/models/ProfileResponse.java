package com.hapifyme.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Obiectul "user" din GET /user/get_profile.php:
 * {"status":"success","user":{"id":"275","first_name":"...","last_name":"...", ...}}
 * Se deserializeaza cu response.jsonPath().getObject("user", ProfileResponse.class).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProfileResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    @JsonProperty("signup_date")
    private String signupDate;

    @JsonProperty("profile_pic")
    private String profilePic;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getSignupDate() { return signupDate; }
    public void setSignupDate(String signupDate) { this.signupDate = signupDate; }

    public String getProfilePic() { return profilePic; }
    public void setProfilePic(String profilePic) { this.profilePic = profilePic; }
}
