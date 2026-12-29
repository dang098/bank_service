package com.example.bank_service.Controller;

import com.example.bank_service.DTO.request.AccountCreationRequest;
import com.example.bank_service.DTO.request.AuthenticationRequest;
import com.example.bank_service.Entity.Customer;
import com.example.bank_service.Repository.AccountRepository;
import com.example.bank_service.Repository.CustomerRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class AccountControllerIntegrationTest {
    @Container
    @ServiceConnection
    static MySQLContainer mySQLContainer = new MySQLContainer("mysql:latest");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    private String adminToken;
    private Customer savedCustomer;

    @BeforeEach
    void initData() throws Exception {
        accountRepository.deleteAll();
        customerRepository.deleteAll();

        savedCustomer = customerRepository.save(Customer.builder()
                .cifNumber("CIF0001")
                .ownerName("dang")
                .dob(LocalDate.of(2000, 2, 2))
                .phone("0900000001")
                .email("ledang186@gmail.com")
                .nationalId("001200000001")
                .build());

        var loginBody = objectMapper.writeValueAsString(new AuthenticationRequest("admin", "admin"));
        var loginResponse = mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(loginBody))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        adminToken = objectMapper.readTree(loginResponse).get("result").get("token").asText();
    }

    @Test
    void createAccount_validRequest_success() throws Exception {
        // Given
        var request = new AccountCreationRequest("12345678", savedCustomer.getId());
        String content = objectMapper.writeValueAsString(request);
        // When
        mockMvc.perform(MockMvcRequestBuilders.post("/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(content))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.accNum").value("12345678"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.customerId").value(savedCustomer.getId()));
    }

    @Test
    void createAccount_invalidAccnum_fail() throws Exception {
        // Given
        var invalidRequest = new AccountCreationRequest("1", savedCustomer.getId());
        String content = objectMapper.writeValueAsString(invalidRequest);
        // When
        mockMvc.perform(MockMvcRequestBuilders.post("/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(content))
                // Then
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1003))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("So tai khoan phai tu 6 den 20 ky tu"));
    }
}
