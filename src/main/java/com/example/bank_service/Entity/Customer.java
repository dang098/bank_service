package com.example.bank_service.Entity;

import com.example.bank_service.enums.CustomerStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(unique = true, nullable = false)
    String cifNumber;

    String ownerName;
    LocalDate dob;

    @Column(unique = true, nullable = false)
    String phone;

    @Column(unique = true, nullable = false)
    String email;

    @Column(unique = true, nullable = false)
    String nationalId;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    CustomerStatus status = CustomerStatus.ACTIVE;

    @Builder.Default
    LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "customer")
    List<Account> accountList;
}
