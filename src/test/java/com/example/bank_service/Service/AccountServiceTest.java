package com.example.bank_service.Service;

import com.example.bank_service.DTO.request.AccountCreationRequest;
import com.example.bank_service.DTO.response.AccountResponse;
import com.example.bank_service.Entity.Account;
import com.example.bank_service.Entity.Customer;
import com.example.bank_service.Entity.User;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Repository.AccountRepository;
import com.example.bank_service.Repository.CustomerRepository;
import com.example.bank_service.Repository.UserRepository;
import com.example.bank_service.enums.AccountStatus;
import com.example.bank_service.mapper.AccountMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private AccountRepository repository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    private Customer customer;
    private User user;
    private Account account;
    private AccountCreationRequest request;
    private AccountResponse response;

    @BeforeEach
    void initData() {
        customer = Customer.builder()
                .id("cust-1")
                .cifNumber("CIF0001")
                .ownerName("dang")
                .phone("0900000001")
                .email("ledang186@gmail.com")
                .nationalId("001200000001")
                .dob(LocalDate.of(2000, 2, 2))
                .build();
        user = User.builder()
                .id("user-1")
                .userName("dang")
                .password("encoded")
                .customer(customer)
                .build();
        request = new AccountCreationRequest("12345678", "cust-1");
        account = Account.builder()
                .id("acc123456")
                .accNum("12345678")
                .balance(BigDecimal.valueOf(100000))
                .status(AccountStatus.ACTIVE)
                .customer(customer)
                .build();
        response = new AccountResponse(
                "acc123456",
                "12345678",
                BigDecimal.valueOf(100000),
                AccountStatus.ACTIVE,
                LocalDate.now(),
                "cust-1");
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createAccount_validRequest_success() {
        // Given
        Mockito.when(customerRepository.findById("cust-1")).thenReturn(Optional.of(customer));
        Mockito.when(accountMapper.toAccount(request)).thenReturn(account);
        Mockito.when(repository.save(account)).thenReturn(account);
        Mockito.when(accountMapper.toAccountResponse(account)).thenReturn(response);
        // When
        var result = accountService.createAccount(request);
        // Then
        Assertions.assertThat(result.id()).isEqualTo("acc123456");
        Assertions.assertThat(result.accNum()).isEqualTo("12345678");
        Assertions.assertThat(result.customerId()).isEqualTo("cust-1");
        Assertions.assertThat(account.getCustomer()).isEqualTo(customer);
    }

    @Test
    void createAccount_customerNotFound_fail() {
        // Given
        Mockito.when(customerRepository.findById("cust-1")).thenReturn(Optional.empty());
        // When
        var exception = org.junit.jupiter.api.Assertions.assertThrows(
                AppException.class, () -> accountService.createAccount(request));
        // Then
        Assertions.assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.CUSTOMER_NOT_FOUND);
    }

    @Test
    void createAccount_accountExisted_fail() {
        // Given
        Mockito.when(customerRepository.findById("cust-1")).thenReturn(Optional.of(customer));
        Mockito.when(accountMapper.toAccount(request)).thenReturn(account);
        Mockito.when(repository.save(account))
                .thenThrow(new DataIntegrityViolationException(ErrorCode.ACCOUNT_EXISTED.getMessage()));
        // When
        var exception = org.junit.jupiter.api.Assertions.assertThrows(
                AppException.class, () -> accountService.createAccount(request));
        // Then
        Assertions.assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_EXISTED);
    }

    @Test
    void getMyAccount_valid_success() {
        // Given
        var auth = new UsernamePasswordAuthenticationToken("dang", null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        Mockito.when(userRepository.findByUserName("dang")).thenReturn(Optional.of(user));
        Mockito.when(repository.findByCustomerId("cust-1")).thenReturn(List.of(account));
        Mockito.when(accountMapper.toAccountResponse(account)).thenReturn(response);
        // When
        var result = accountService.getMyAccount();
        // Then
        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.getFirst().id()).isEqualTo("acc123456");
        Assertions.assertThat(result.getFirst().accNum()).isEqualTo("12345678");
    }

    @Test
    void getMyAccount_userWithoutCustomer_returnsEmptyList() {
        // Given
        var auth = new UsernamePasswordAuthenticationToken("admin", null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        var userWithoutCustomer = User.builder().id("u-admin").userName("admin").build();

        Mockito.when(userRepository.findByUserName("admin")).thenReturn(Optional.of(userWithoutCustomer));
        // When
        var result = accountService.getMyAccount();
        // Then
        Assertions.assertThat(result).isEmpty();
    }

    @Test
    void getMyAccount_userNotFound_fail() {
        // Given
        var auth = new UsernamePasswordAuthenticationToken("dang", null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        Mockito.when(userRepository.findByUserName("dang")).thenReturn(Optional.empty());
        // When
        var exception =
                org.junit.jupiter.api.Assertions.assertThrows(AppException.class, () -> accountService.getMyAccount());
        // Then
        Assertions.assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void getAccount_validId_success() {
        // Given
        Mockito.when(repository.findById("acc123456")).thenReturn(Optional.of(account));
        Mockito.when(accountMapper.toAccountResponse(account)).thenReturn(response);
        // When
        var result = accountService.getAccount("acc123456");
        // Then
        Assertions.assertThat(result.id()).isEqualTo("acc123456");
        Assertions.assertThat(result.accNum()).isEqualTo("12345678");
    }

    @Test
    void getAccount_invalidId_fail() {
        // Given
        Mockito.when(repository.findById("acc12345")).thenReturn(Optional.empty());
        // When
        var ex = org.junit.jupiter.api.Assertions.assertThrows(
                AppException.class, () -> accountService.getAccount("acc12345"));
        // Then
        Assertions.assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND);
    }

    @Test
    void searchAccount_success() {
        // Given
        Mockito.when(repository.searchAccount(
                        ArgumentMatchers.isNull(), ArgumentMatchers.isNull(), ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(account)));
        Mockito.when(accountMapper.toAccountResponse(account)).thenReturn(response);
        // When
        var result = accountService.searchAccount(null, null, 0, 10);
        // Then
        Assertions.assertThat(result.data()).hasSize(1);
        Assertions.assertThat(result.data().getFirst().id()).isEqualTo("acc123456");
        Assertions.assertThat(result.data().getFirst().accNum()).isEqualTo("12345678");
    }
}
