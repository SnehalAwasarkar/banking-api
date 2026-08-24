package com.example.banking.repository;

import com.example.banking.entity.Customer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT c FROM Customer c WHERE "
            + "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :pattern, '%')) ESCAPE '\\' OR "
            + "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :pattern, '%')) ESCAPE '\\' OR "
            + "LOWER(CONCAT(c.firstName, ' ', c.lastName)) LIKE LOWER(CONCAT('%', :pattern, '%')) ESCAPE '\\' OR "
            + "LOWER(c.email) LIKE LOWER(CONCAT('%', :pattern, '%')) ESCAPE '\\'")
    List<Customer> searchByTerm(@Param("pattern") String pattern);
}
