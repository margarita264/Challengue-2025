package com.challengue.customers.service;

import com.challengue.customers.service.dto.CustomerDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {
    Page<CustomerDto> getAllCustomers(Pageable pageable);

    CustomerDto getCustomerById(Long id);

    Page<CustomerDto> searchCustomerByName(String name, Pageable pageable);

    CustomerDto createCustomer(CustomerDto customerDto);

    CustomerDto updateCustomer(CustomerDto customerDetails);

    void deleteCustomer(Long id);
}
