package com.example.banking.service;

import com.example.banking.dto.CustomerRequest;
import com.example.banking.entity.Customer;
import com.example.banking.entity.CustomerIdType;
import com.example.banking.exception.ResourceNotFoundException;
import com.example.banking.repository.CustomerRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer create(CustomerRequest request) {
        Customer customer = new Customer(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phone(),
                request.idNumber(),
                request.idType(),
                request.dateOfBirth()
        );
        return customerRepository.save(customer);
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    public List<Customer> listAll() {
        return customerRepository.findAll();
    }

    public List<Customer> search(String q) {
        if (q == null) {
            return listAll();
        }

        String trimmed = q.trim();
        if (trimmed.isBlank()) {
            return listAll();
        }

        return customerRepository.searchByQ("%" + trimmed + "%");
    }

    public Customer update(Long id, CustomerRequest request) {
        Customer customer = getById(id);
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setIdNumber(request.idNumber());
        customer.setIdType(request.idType());
        customer.setDateOfBirth(request.dateOfBirth());
        return customerRepository.save(customer);
    }

    public void delete(Long id) {
        Customer customer = getById(id);
        customerRepository.delete(customer);
    }
}
