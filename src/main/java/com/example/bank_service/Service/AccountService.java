package com.example.bank_service.Service;

import com.example.bank_service.DTO.request.AccountCreationRequest;
import com.example.bank_service.DTO.request.AccountPatchRequest;
import com.example.bank_service.DTO.response.AccountResponse;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.Entity.Account;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Repository.AccountRepository;
import com.example.bank_service.Repository.CustomerRepository;
import com.example.bank_service.Repository.UserRepository;
import com.example.bank_service.enums.AccountStatus;
import com.example.bank_service.mapper.AccountMapper;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountService {
    AccountRepository accountRepository;
    AccountMapper accountMapper;
    CustomerRepository customerRepository;
    UserRepository userRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse createAccount(AccountCreationRequest accountCreationRequest) {
        var customer = customerRepository
                .findById(accountCreationRequest.customerId())
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));
        var account = accountMapper.toAccount(accountCreationRequest);
        account.setCustomer(customer);
        try {
            return accountMapper.toAccountResponse(accountRepository.save(account));
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.ACCOUNT_EXISTED);
        }
    }

    private Account findAccount(String id) {
        return accountRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse getAccount(String id) {
        return accountMapper.toAccountResponse(findAccount(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<AccountResponse> searchAccount(String keyword, AccountStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        String cleanKeyword = (keyword == null || keyword.isBlank() ? null : keyword.trim());
        Pageable pageable =
                PageRequest.of(safePage, safeSize, Sort.by("creatAt").descending());
        var pageData = accountRepository.searchAccount(status, cleanKeyword, pageable);
        var data = pageData.getContent().stream()
                .map(accountMapper::toAccountResponse)
                .toList();
        return new PageResponse<>(
                pageData.getNumber(), pageData.getSize(), pageData.getTotalPages(), pageData.getTotalElements(), data);
    }

    public List<AccountResponse> getMyAccount() {
        var context = SecurityContextHolder.getContext();
        var userName = Optional.ofNullable(context.getAuthentication())
                .map(Authentication::getName)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        var user =
                userRepository.findByUserName(userName).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getCustomer() == null) {
            return List.of();
        }
        return accountRepository.findByCustomerId(user.getCustomer().getId()).stream()
                .map(accountMapper::toAccountResponse)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse pathAccount(String id, AccountPatchRequest accountPatchRequest) {
        Account account = findAccount(id);
        accountMapper.patchAccount(account, accountPatchRequest);
        return accountMapper.toAccountResponse(accountRepository.save(account));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public String deleteAccount(String id) {
        Account account = findAccount(id);
        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);
        return "Xoa thanh cong";
    }
}
