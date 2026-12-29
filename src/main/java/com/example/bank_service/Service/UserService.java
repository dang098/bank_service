package com.example.bank_service.Service;

import com.example.bank_service.DTO.request.UserCreationRequest;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.DTO.response.UserResponse;
import com.example.bank_service.Entity.User;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Repository.CustomerRepository;
import com.example.bank_service.Repository.RoleRepository;
import com.example.bank_service.Repository.UserRepository;
import com.example.bank_service.enums.PredefinedRole;
import com.example.bank_service.mapper.UserMapper;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;
    CustomerRepository customerRepository;

    public UserResponse createUser(UserCreationRequest request) {
        var user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        var userRole = roleRepository.findById(PredefinedRole.USER_ROLE).orElseThrow();
        user.setRoles(new HashSet<>(Set.of(userRole)));
        if (request.customerId() != null && !request.customerId().isBlank()) {
            var customer = customerRepository
                    .findById(request.customerId())
                    .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));
            user.setCustomer(customer);
        }
        try {
            return userMapper.toUserResponse(userRepository.save(user));
        } catch (DataIntegrityViolationException e) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }
    }

    private User findUser(String id) {
        return userRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUser(String id) {
        return userMapper.toUserResponse(findUser(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserResponse> searchUser(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        String cleanKeyword = (keyword == null || keyword.isBlank() ? null : keyword.trim());
        Pageable pageable =
                PageRequest.of(safePage, safeSize, Sort.by("creatAt").descending());
        var pageData = userRepository.searchUser(cleanKeyword, pageable);
        var data =
                pageData.getContent().stream().map(userMapper::toUserResponse).toList();
        return new PageResponse<>(
                pageData.getNumber(), pageData.getSize(), pageData.getTotalPages(), pageData.getTotalElements(), data);
    }

    public UserResponse getMyInfo() {
        var userName = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getName)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        var user =
                userRepository.findByUserName(userName).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toUserResponse(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(String id) {
        User user = findUser(id);
        userRepository.delete(user);
        return "Xoa thanh cong";
    }
}
