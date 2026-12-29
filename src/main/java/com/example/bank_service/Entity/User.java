package com.example.bank_service.Entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Set;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(unique = true, nullable = false)
    String userName;

    String password;

    @ManyToMany
    Set<Role> roles;

    @OneToOne(fetch = FetchType.LAZY)
    Customer customer;

    @Builder.Default
    LocalDate creatAt = LocalDate.now();
}
