package com.akash.loan_application;

import com.akash.loan_application.client.UserModuleApi;
import com.akash.loan_application.dto.UserProfile;
import com.akash.loan_application.exception.ApplicantNotFoundException;
import com.akash.loan_application.exception.UserServiceUnavailableException;
import com.akash.loan_application.repository.LoanApplicationRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full integration test: real controller, validation, service, JPA and H2.
 * Only the remote user-service (UserModuleApi) is replaced with a mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoanFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoanApplicationRepository loanRepository;

    @MockitoBean
    private UserModuleApi userModuleApi;

    @BeforeEach
    void cleanDb() {
        loanRepository.deleteAll();
    }

    private long createLoan(long userId, String amount) throws Exception {
        String body = mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + userId + ",\"loanAmount\":" + amount + ",\"loanType\":\"PERSONAL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        Number id = JsonPath.read(body, "$.id");
        return id.longValue();
    }

    @Test
    void createThenEvaluate_approved() throws Exception {
        when(userModuleApi.getUserProfile(1L)).thenReturn(new UserProfile(1L, 25, new BigDecimal("50000")));

        long id = createLoan(1L, "500000");

        mockMvc.perform(post("/api/loans/" + id + "/evaluate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/loans/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void createThenEvaluate_rejectedWhenAboveLimit() throws Exception {
        when(userModuleApi.getUserProfile(2L)).thenReturn(new UserProfile(2L, 30, new BigDecimal("20000")));

        long id = createLoan(2L, "500000");   // limit is 400000

        mockMvc.perform(post("/api/loans/" + id + "/evaluate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(false))
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void evaluateTwice_secondCallIs409() throws Exception {
        when(userModuleApi.getUserProfile(1L)).thenReturn(new UserProfile(1L, 25, new BigDecimal("50000")));
        long id = createLoan(1L, "1000");

        mockMvc.perform(post("/api/loans/" + id + "/evaluate")).andExpect(status().isOk());
        mockMvc.perform(post("/api/loans/" + id + "/evaluate")).andExpect(status().isConflict());
    }

    @Test
    void unknownUser_returns404_andNothingIsSaved() throws Exception {
        when(userModuleApi.getUserProfile(99L)).thenThrow(new ApplicantNotFoundException("User not found with ID: 99"));

        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":99,\"loanAmount\":1000,\"loanType\":\"HOME\"}"))
                .andExpect(status().isNotFound());

        assertEquals(0, loanRepository.count());
    }

    @Test
    void userServiceDown_returns503_andNothingIsSaved() throws Exception {
        when(userModuleApi.getUserProfile(1L)).thenThrow(new UserServiceUnavailableException("down", null));

        mockMvc.perform(post("/api/loans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1,\"loanAmount\":1000,\"loanType\":\"HOME\"}"))
                .andExpect(status().isServiceUnavailable());

        assertEquals(0, loanRepository.count());
    }

    @Test
    void getLoan_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/loans/123456")).andExpect(status().isNotFound());
    }
}
