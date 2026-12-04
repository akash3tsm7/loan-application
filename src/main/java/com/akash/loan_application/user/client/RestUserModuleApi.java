package com.akash.loan_application.user.client;

import com.akash.loan_application.loan.exception.ApplicantNotFoundException;
import com.akash.loan_application.loan.exception.UserServiceUnavailableException;
import com.akash.loan_application.user.api.UserModuleApi;
import com.akash.loan_application.user.api.UserProfile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class RestUserModuleApi implements UserModuleApi {

    private final RestClient restClient;

    public RestUserModuleApi(RestClient userServiceRestClient) {
        this.restClient = userServiceRestClient;
    }

    @Override
    public UserProfile getUserProfile(Long userId) {

        try{
            return restClient.get().uri("/api/users/{id}/profile", userId).retrieve().body(UserProfile.class);
        }
        catch (HttpClientErrorException.NotFound ex) {
            throw new ApplicantNotFoundException("User not found with ID: " + userId);
        }
        catch(ResourceAccessException | HttpServerErrorException ex) {
            throw new UserServiceUnavailableException("User Service is currently unavailable.", ex);
        }
    }
}
