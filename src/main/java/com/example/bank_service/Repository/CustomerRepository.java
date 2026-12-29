package com.example.bank_service.Repository;

import com.example.bank_service.Entity.Customer;
import com.example.bank_service.enums.CustomerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    @Query(
            """
SELECT c FROM Customer c
WHERE (:status IS NULL OR c.status = :status)
AND (:keyword IS NULL
OR LOWER(c.ownerName) LIKE LOWER(CONCAT('%',:keyword,'%'))
OR c.phone LIKE CONCAT('%',:keyword,'%')
OR c.cifNumber LIKE CONCAT('%',:keyword,'%'))
""")
    Page<Customer> searchCustomer(
            @Param("status") CustomerStatus status, @Param("keyword") String keyword, Pageable pageable);
}
