package com.example.bank_service.Controller;

import com.example.bank_service.DTO.request.AccountCreationRequest;
import com.example.bank_service.DTO.request.AccountPatchRequest;
import com.example.bank_service.DTO.response.AccountResponse;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Service.AccountService;
import com.example.bank_service.enums.AccountStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(AccountController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AccountControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AccountService accountService;

    private AccountCreationRequest request;
    private AccountResponse response;

    @BeforeEach
    void initData() {
        request = new AccountCreationRequest("12345678", "cust-1");
        response = new AccountResponse(
                "acc123456",
                "12345678",
                BigDecimal.valueOf(100000),
                AccountStatus.ACTIVE,
                LocalDate.now(),
                "cust-1");
    }

    @Test
    void addAccount_validRequest_success() throws Exception {
        // Given
        String content = objectMapper.writeValueAsString(request);
        Mockito.when(accountService.createAccount(ArgumentMatchers.any())).thenReturn(response);
        // When
        mockMvc.perform(MockMvcRequestBuilders.post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(content))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.id").value("acc123456"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.accNum").value("12345678"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.status").value("ACTIVE"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.customerId").value("cust-1"));
    }

    @Test
    void createAccount_invalidAccnum_fail() throws Exception {
        // Given
        var invalidRequest = new AccountCreationRequest("1", "cust-1");
        String content = objectMapper.writeValueAsString(invalidRequest);
        // When
        mockMvc.perform(MockMvcRequestBuilders.post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(content))
                // Then
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1003))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("So tai khoan phai tu 6 den 20 ky tu"));
    }

    @Test
    void searchAccount_success() throws Exception {
        // Given
        var pageResponse = new PageResponse<>(0, 10, 1, 1, List.of(response));
        Mockito.when(accountService.searchAccount(
                        ArgumentMatchers.any(),
                        ArgumentMatchers.any(),
                        ArgumentMatchers.anyInt(),
                        ArgumentMatchers.anyInt()))
                .thenReturn(pageResponse);
        // When
        mockMvc.perform(MockMvcRequestBuilders.get("/accounts"))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.data.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("result.data[0].id").value("acc123456"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.data[0].accNum").value("12345678"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.data[0].customerId").value("cust-1"));
    }

    @Test
    void findAccountById_validId_success() throws Exception {
        // Given
        String id = response.id();
        Mockito.when(accountService.getAccount(id)).thenReturn(response);
        // When
        mockMvc.perform(MockMvcRequestBuilders.get("/accounts/{id}", id))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.id").value("acc123456"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.accNum").value("12345678"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.customerId").value("cust-1"));
    }

    @Test
    void findAccountById_notFound_fail() throws Exception {
        // Given
        String id = "123";
        Mockito.when(accountService.getAccount(id)).thenThrow(new AppException(ErrorCode.ACCOUNT_NOT_FOUND));
        // When
        mockMvc.perform(MockMvcRequestBuilders.get("/accounts/{id}", id))
                // Then
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1002))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Khong tim thay tai khoan"));
    }

    @Test
    void deleteAccount_validId_success() throws Exception {
        // Given
        String id = response.id();
        Mockito.when(accountService.deleteAccount(id)).thenReturn("Xoa thanh cong");
        // When
        mockMvc.perform(MockMvcRequestBuilders.delete("/accounts/{id}", id))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result").value("Xoa thanh cong"));
    }

    @Test
    void deleteAccount_invalidId_fail() throws Exception {
        // Given
        String id = "123";
        Mockito.when(accountService.deleteAccount(id)).thenThrow(new AppException(ErrorCode.ACCOUNT_NOT_FOUND));
        // When
        mockMvc.perform(MockMvcRequestBuilders.delete("/accounts/{id}", id))
                // Then
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1002))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Khong tim thay tai khoan"));
    }

    @Test
    void getMyAccount_success() throws Exception {
        // Given
        Mockito.when(accountService.getMyAccount()).thenReturn(List.of(response));
        // When
        mockMvc.perform(MockMvcRequestBuilders.get("/accounts/myAccount"))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result[0].id").value("acc123456"))
                .andExpect(MockMvcResultMatchers.jsonPath("result[0].accNum").value("12345678"))
                .andExpect(MockMvcResultMatchers.jsonPath("result[0].customerId").value("cust-1"));
    }

    @Test
    void patchAccountById_validRequest_success() throws Exception {
        // Given
        var patchRequest = new AccountPatchRequest(AccountStatus.LOCKED);
        var newResponse = new AccountResponse(
                "acc123456",
                "12345678",
                BigDecimal.valueOf(100000),
                AccountStatus.LOCKED,
                LocalDate.now(),
                "cust-1");
        String content = objectMapper.writeValueAsString(patchRequest);
        String id = response.id();
        Mockito.when(accountService.pathAccount(id, patchRequest)).thenReturn(newResponse);
        // When
        mockMvc.perform(MockMvcRequestBuilders.patch("/accounts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(content))
                // Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.id").value("acc123456"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.accNum").value("12345678"))
                .andExpect(MockMvcResultMatchers.jsonPath("result.balance").value(100000))
                .andExpect(MockMvcResultMatchers.jsonPath("result.status").value("LOCKED"));
    }
}
