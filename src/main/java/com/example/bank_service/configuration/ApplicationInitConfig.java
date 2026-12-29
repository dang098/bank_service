package com.example.bank_service.configuration;

import com.example.bank_service.Entity.Role;
import com.example.bank_service.Entity.User;
import com.example.bank_service.Repository.RoleRepository;
import com.example.bank_service.Repository.UserRepository;
import com.example.bank_service.enums.PredefinedRole;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ApplicationInitConfig {

    PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository) {
        return args -> {
            roleRepository
                    .findById(PredefinedRole.USER_ROLE)
                    .orElseGet(() -> roleRepository.save(Role.builder()
                            .name(PredefinedRole.USER_ROLE)
                            .description("User_role")
                            .build()));
            var adminRole = roleRepository
                    .findById(PredefinedRole.ADMIN_ROLE)
                    .orElseGet(() -> roleRepository.save(Role.builder()
                            .name(PredefinedRole.ADMIN_ROLE)
                            .description("Admin_role")
                            .build()));

            if (!userRepository.existsByUserName("admin")) {
                User user = User.builder()
                        .userName("admin")
                        .password(passwordEncoder.encode("admin"))
                        .roles(new HashSet<>(Set.of(adminRole)))
                        .build();
                userRepository.save(user);
            }
        };
    }
}
