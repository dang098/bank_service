package com.example.bank_service.Controller;

import com.example.bank_service.DTO.request.DepositWithdrawRequest;
import com.example.bank_service.DTO.request.TransferRequest;
import com.example.bank_service.DTO.response.ApiResponse;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.DTO.response.TransactionResponse;
import com.example.bank_service.Service.TransactionService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransactionController {
    TransactionService transactionService;

    @PostMapping("/deposit")
    public ApiResponse<TransactionResponse> deposit(@Valid @RequestBody DepositWithdrawRequest request) {
        return ApiResponse.<TransactionResponse>builder()
                .result(transactionService.deposit(request))
                .build();
    }

    @PostMapping("/withdraw")
    public ApiResponse<TransactionResponse> withdraw(@Valid @RequestBody DepositWithdrawRequest request) {
        return ApiResponse.<TransactionResponse>builder()
                .result(transactionService.withdraw(request))
                .build();
    }

    @PostMapping("/transfer")
    public ApiResponse<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {
        return ApiResponse.<TransactionResponse>builder()
                .result(transactionService.transfer(request))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<TransactionResponse>> searchHistory(
            @RequestParam String accNum,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<TransactionResponse>>builder()
                .result(transactionService.history(accNum, page, size))
                .build();
    }
}
