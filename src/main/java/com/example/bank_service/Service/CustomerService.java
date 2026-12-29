package com.example.bank_service.Service;

import com.example.bank_service.DTO.request.CustomerCreationRequest;
import com.example.bank_service.DTO.request.CustomerPatchRequest;
import com.example.bank_service.DTO.response.CustomerResponse;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.Entity.Customer;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Repository.CustomerRepository;
import com.example.bank_service.Repository.UserRepository;
import com.example.bank_service.enums.CustomerStatus;
import com.example.bank_service.mapper.CustomerMapper;
import java.util.Optional;
import java.util.UUID;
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
public class CustomerService {
    CustomerRepository customerRepository;
    CustomerMapper customerMapper;
    UserRepository userRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponse createCustomer(CustomerCreationRequest request) {
        var customer = customerMapper.toCustomer(request);
        customer.setCifNumber(
                "CIF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        try {
            return customerMapper.toCustomerResponse(customerRepository.save(customer));
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.CUSTOMER_EXISTED);
        }
    }

    private Customer findCustomer(String id) {
        return customerRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponse getCustomer(String id) {
        return customerMapper.toCustomerResponse(findCustomer(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<CustomerResponse> searchCustomer(String keyword, CustomerStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        String cleanKeyword = (keyword == null || keyword.isBlank() ? null : keyword.trim());
        Pageable pageable =
                PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());
        var pageData = customerRepository.searchCustomer(status, cleanKeyword, pageable);
        var data = pageData.getContent().stream()
                .map(customerMapper::toCustomerResponse)
                .toList();
        return new PageResponse<>(
                pageData.getNumber(), pageData.getSize(), pageData.getTotalPages(), pageData.getTotalElements(), data);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponse patchCustomer(String id, CustomerPatchRequest request) {
        Customer customer = findCustomer(id);
        customerMapper.patchCustomer(customer, request);
        try {
            return customerMapper.toCustomerResponse(customerRepository.save(customer));
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.CUSTOMER_EXISTED);
        }
    }

    public CustomerResponse getMyInfo() {
        var context = SecurityContextHolder.getContext();
        var userName = Optional.ofNullable(context.getAuthentication())
                .map(Authentication::getName)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        var user =
                userRepository.findByUserName(userName).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getCustomer() == null) {
            throw new AppException(ErrorCode.CUSTOMER_NOT_FOUND);
        }
        return customerMapper.toCustomerResponse(user.getCustomer());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCustomer(String id) {
        Customer customer = findCustomer(id);
        customer.setStatus(CustomerStatus.INACTIVE);
        customerRepository.save(customer);
        return "Xoa thanh cong";
    }
}
