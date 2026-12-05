package com.akash.loan_application.user.client;

import com.akash.loan_application.user.api.UserModuleApi;
import com.akash.loan_application.user.api.UserProfile;
import com.akash.loan_application.user.exception.ApplicantNotFoundException;
import com.akash.loan_application.user.exception.UserServiceUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RestUserModuleApi implements UserModuleApi {

    private final RestClient restClient;

    public RestUserModuleApi(RestClient userServiceRestClient) {
        this.restClient = userServiceRestClient;
    }

    @Override
    public UserProfile getUserProfile(Long userId) {
        try {
            UserProfile profile = restClient.get()
                    .uri("/api/users/{id}/profile", userId)
                    .retrieve()
                    .body(UserProfile.class);

            if (profile == null) {
                throw new UserServiceUnavailableException("User Service returned an empty response.", null);
            }
            return profile;
        }
        catch (HttpClientErrorException.NotFound ex) {
            throw new ApplicantNotFoundException("User not found with ID: " + userId);
        }
        catch (RestClientException ex) {   // timeouts, connection refused, 5xx, other 4xx, bad body
            throw new UserServiceUnavailableException("User Service is currently unavailable.", ex);
        }
    }
}