package com.example.banking.repository;

import com.example.banking.entity.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
            SELECT c
            FROM Customer c
            WHERE (
                c.firstName IS NOT NULL AND c.firstName ILIKE :pattern
            )
            OR (
                c.lastName IS NOT NULL AND c.lastName ILIKE :pattern
            )
            OR (
                c.email IS NOT NULL AND c.email ILIKE :pattern
            )
            OR (
                c.firstName IS NOT NULL AND c.lastName IS NOT NULL AND
                (FUNCTION('trim', c.firstName) || ' ' || FUNCTION('trim', c.lastName)) ILIKE :pattern
            )
            ORDER BY c.id
            """)
    List<Customer> searchByQ(@Param("pattern") String pattern);
}
