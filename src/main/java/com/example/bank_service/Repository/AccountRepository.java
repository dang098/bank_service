package com.example.bank_service.Repository;

import com.example.bank_service.Entity.Account;
import com.example.bank_service.enums.AccountStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountRepository extends JpaRepository<Account, String> {
    @Query(
            """
SELECT a FROM Account a
WHERE (:status IS NULL OR a.status = :status)
AND (:keyword IS NULL
OR (a.accNum) LIKE CONCAT('%',:keyword,'%')
OR LOWER(a.customer.ownerName) LIKE LOWER(CONCAT('%',:keyword,'%')))
""")
    Page<Account> searchAccount(
            @Param("status") AccountStatus status, @Param("keyword") String keyword, Pageable pageable);

    boolean existsByAccNum(String accNum);

    Optional<Account> findByAccNum(String accNum);

    List<Account> findByCustomerId(String customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accNum=:accNum")
    Optional<Account> findByAccNumWithLock(@Param("accNum") String accNum);
}
