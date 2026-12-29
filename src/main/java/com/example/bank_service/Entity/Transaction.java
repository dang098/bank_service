package com.example.bank_service.Entity;

import com.example.bank_service.enums.TransactionStatus;
import com.example.bank_service.enums.TransactionType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;

    @Column(unique = true, nullable = false)
    String refCode;

    @Enumerated(EnumType.STRING)
    TransactionType transactionType;

    @Column(nullable = false)
    BigDecimal amount;

    @Enumerated(EnumType.STRING)
    TransactionStatus status;

    String description;

    @Builder.Default
    LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    Account fromAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    Account toAccount;
}
