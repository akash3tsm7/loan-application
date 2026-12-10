package com.akash.loan_application.client.impl;

import com.akash.loan_application.dto.UserProfile;
import com.akash.loan_application.exception.ApplicantNotFoundException;
import com.akash.loan_application.exception.UserServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Plain unit test of the REST adapter: user-service is faked with MockRestServiceServer, no network. */
class RestUserModuleApiTest {

    private MockRestServiceServer server;
    private RestUserModuleApi api;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://user-service");
        server = MockRestServiceServer.bindTo(builder).build();
        api = new RestUserModuleApi(builder.build());
    }

    @Test
    void returnsProfileOn200() {
        server.expect(requestTo("http://user-service/api/users/1/profile"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"userId\":1,\"age\":25,\"monthlyIncome\":50000.00}", MediaType.APPLICATION_JSON));

        UserProfile profile = api.getUserProfile(1L);

        assertEquals(1L, profile.userId());
        assertEquals(25, profile.age());
        assertEquals(0, new BigDecimal("50000").compareTo(profile.monthlyIncome()));
        server.verify();
    }

    @Test
    void mapsHttp404ToApplicantNotFound() {
        server.expect(requestTo("http://user-service/api/users/99/profile"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(ApplicantNotFoundException.class, () -> api.getUserProfile(99L));
    }

    @Test
    void mapsHttp500ToServiceUnavailable() {
        server.expect(requestTo("http://user-service/api/users/1/profile")).andRespond(withServerError());

        assertThrows(UserServiceUnavailableException.class, () -> api.getUserProfile(1L));
    }

    @Test
    void mapsOtherClientErrorsToServiceUnavailable() {
        server.expect(requestTo("http://user-service/api/users/1/profile"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        assertThrows(UserServiceUnavailableException.class, () -> api.getUserProfile(1L));
    }

    @Test
    void mapsConnectionFailureToServiceUnavailable() {
        server.expect(requestTo("http://user-service/api/users/1/profile"))
                .andRespond(withException(new IOException("Connection refused")));

        assertThrows(UserServiceUnavailableException.class, () -> api.getUserProfile(1L));
    }
}
