package com.example.bank_service.Repository;

import com.example.bank_service.Entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, String> {
    @Query(
            """
select t from Transaction t
LEFT JOIN t.fromAccount fa
left join t.toAccount ta
WHERE fa.accNum = :accNum
or ta.accNum = :accNum
""")
    Page<Transaction> searchTransaction(@Param("accNum") String accNum, Pageable pageable);
}
