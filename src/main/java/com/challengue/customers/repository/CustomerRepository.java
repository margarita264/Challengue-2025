package com.challengue.customers.repository;
import com.challengue.customers.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCuit(String cuit);

    Optional<Customer> findByEmail(String email);

    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);

}