package com.example.bank_service.Controller;

import com.example.bank_service.DTO.request.AccountCreationRequest;
import com.example.bank_service.DTO.request.AccountPatchRequest;
import com.example.bank_service.DTO.response.AccountResponse;
import com.example.bank_service.DTO.response.ApiResponse;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.Service.AccountService;
import com.example.bank_service.enums.AccountStatus;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AccountController {
    AccountService accountService;

    @PostMapping
    public ApiResponse<AccountResponse> addAccount(@Valid @RequestBody AccountCreationRequest accountCreationRequest) {
        return ApiResponse.<AccountResponse>builder()
                .result(accountService.createAccount(accountCreationRequest))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteAccount(@PathVariable String id) {
        return ApiResponse.<String>builder()
                .result(accountService.deleteAccount(id))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<AccountResponse>> searchAccount(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<AccountResponse>>builder()
                .result(accountService.searchAccount(keyword, status, page, size))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<AccountResponse> findAccountById(@PathVariable String id) {
        return ApiResponse.<AccountResponse>builder()
                .result(accountService.getAccount(id))
                .build();
    }

    @GetMapping("/myAccount")
    public ApiResponse<List<AccountResponse>> getMyAccount() {
        return ApiResponse.<List<AccountResponse>>builder()
                .result(accountService.getMyAccount())
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<AccountResponse> patchAccountById(
            @PathVariable String id, @Valid @RequestBody AccountPatchRequest accountPatchRequest) {
        return ApiResponse.<AccountResponse>builder()
                .result(accountService.pathAccount(id, accountPatchRequest))
                .build();
    }
}
