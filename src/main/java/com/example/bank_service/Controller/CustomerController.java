package com.example.bank_service.Controller;

import com.example.bank_service.DTO.request.CustomerCreationRequest;
import com.example.bank_service.DTO.request.CustomerPatchRequest;
import com.example.bank_service.DTO.response.ApiResponse;
import com.example.bank_service.DTO.response.CustomerResponse;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.Service.CustomerService;
import com.example.bank_service.enums.CustomerStatus;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerController {
    CustomerService customerService;

    @PostMapping
    public ApiResponse<CustomerResponse> addCustomer(@Valid @RequestBody CustomerCreationRequest request) {
        return ApiResponse.<CustomerResponse>builder()
                .result(customerService.createCustomer(request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteCustomer(@PathVariable String id) {
        return ApiResponse.<String>builder()
                .result(customerService.deleteCustomer(id))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> findCustomerById(@PathVariable String id) {
        return ApiResponse.<CustomerResponse>builder()
                .result(customerService.getCustomer(id))
                .build();
    }

    @GetMapping
    public ApiResponse<PageResponse<CustomerResponse>> searchCustomer(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<CustomerResponse>>builder()
                .result(customerService.searchCustomer(keyword, status, page, size))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<CustomerResponse> patchCustomerById(
            @PathVariable String id, @Valid @RequestBody CustomerPatchRequest request) {
        return ApiResponse.<CustomerResponse>builder()
                .result(customerService.patchCustomer(id, request))
                .build();
    }

    @GetMapping("/myInfo")
    public ApiResponse<CustomerResponse> getMyInfo() {
        return ApiResponse.<CustomerResponse>builder()
                .result(customerService.getMyInfo())
                .build();
    }
}
