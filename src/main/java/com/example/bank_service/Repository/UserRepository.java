package com.example.bank_service.Repository;

import com.example.bank_service.Entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, String> {
    @Query(
            """
SELECT u FROM User u
LEFT join u.customer c
WHERE (:keyword IS NULL
OR LOWER(u.userName) LIKE LOWER(CONCAT('%',:keyword,'%'))
OR LOWER(c.ownerName) LIKE LOWER(CONCAT('%',:keyword,'%')))
""")
    Page<User> searchUser(@Param("keyword") String keyword, Pageable pageable);

    Optional<User> findByUserName(String userName);

    boolean existsByUserName(String userName);
}
