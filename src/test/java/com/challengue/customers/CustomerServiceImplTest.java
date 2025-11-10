package com.challengue.customers;

import com.challengue.customers.domain.Customer;
import com.challengue.customers.exception.ResourceNotFoundException;
import com.challengue.customers.repository.CustomerRepository;
import com.challengue.customers.service.dto.CustomerDto;
import com.challengue.customers.service.impl.CustomerServiceImpl;
import com.challengue.customers.service.mapper.CustomerMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplTest {

    @InjectMocks
    private CustomerServiceImpl customerServiceImpl;

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private CustomerRepository customerRepository;

    private Customer customer;
    private CustomerDto customerDto;

    @BeforeEach
    void setup() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John");

        customerDto = new CustomerDto();
        customerDto.setId(1L);
        customerDto.setName("John");


        customerDto = new CustomerDto();
        customerDto.setId(1L);
        customerDto.setName("John");
        customerDto.setLastName("Doe");
        customerDto.setCuit("20-12345678-9");
        customerDto.setCellPhone("1234567890");
        customerDto.setEmail("john@example.com");

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John");
        customer.setLastName("Doe");
        customer.setCuit("20-12345678-9");
        customer.setCellPhone("1234567890");
        customer.setEmail("john@example.com");
    }

    @Test
    public void test_returns_paginated_customers_when_valid_pageable_provided() {
        Pageable pageable = PageRequest.of(0, 10);
        Customer customer1 = new Customer();
        customer1.setId(1L);
        customer1.setName("John");
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Jane");
        List<Customer> customers = Arrays.asList(customer1, customer2);
        Page<Customer> customerPage = new PageImpl<>(customers, pageable, 2);

        CustomerDto customerDto1 = new CustomerDto();
        customerDto1.setId(1L);
        customerDto1.setName("John");
        CustomerDto customerDto2 = new CustomerDto();
        customerDto2.setId(2L);
        customerDto2.setName("Jane");

        when(customerRepository.findAll(pageable)).thenReturn(customerPage);
        when(customerMapper.toDto(customer1)).thenReturn(customerDto1);
        when(customerMapper.toDto(customer2)).thenReturn(customerDto2);

        Page<CustomerDto> result = customerServiceImpl.getAllCustomers(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getName()).isEqualTo("John");
        assertThat(result.getContent().get(1).getName()).isEqualTo("Jane");
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(customerRepository).findAll(pageable);
    }

    @Test
    public void test_handles_null_pageable_parameter_gracefully() {
        Pageable nullPageable = null;
        List<Customer> customers = List.of(customer);
        Page<Customer> customerPage = new PageImpl<>(customers);

        when(customerRepository.findAll(nullPageable)).thenReturn(customerPage);
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        Page<CustomerDto> result = customerServiceImpl.getAllCustomers(nullPageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("John");
        verify(customerRepository).findAll(nullPageable);
    }

    @Test
    public void test_getCustomerById_returnsCustomerDto_whenCustomerExists() {

        Long id = 1L;
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        CustomerDto result = customerServiceImpl.getCustomerById(id);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John");
    }

    @Test
    public void test_getCustomerById_throwsResourceNotFoundException_whenCustomerDoesNotExist() {
        Long id = 2L;
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerServiceImpl.getCustomerById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer not found with ID: " + id);
    }

    @Test
    public void test_getCustomerById_throwsIllegalArgumentException_whenIdIsNull() {
        Long id = null;

        assertThatThrownBy(() -> customerServiceImpl.getCustomerById(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The ID must be a positive number");
    }

    @Test
    public void test_getCustomerById_throwsIllegalArgumentException_whenIdIsZeroOrNegative() {
        Long id = 0L;

        assertThatThrownBy(() -> customerServiceImpl.getCustomerById(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The ID must be a positive number");
    }

    @Test
    void test_createCustomer_successful() {
        // Mocks
        when(customerRepository.findByCuit(customerDto.getCuit())).thenReturn(Optional.empty());
        when(customerRepository.findByEmail(customerDto.getEmail())).thenReturn(Optional.empty());
        when(customerMapper.toEntity(customerDto)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        // Ejecutar método
        CustomerDto result = customerServiceImpl.createCustomer(customerDto);

        // Verificar resultados
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("John");
        verify(customerRepository).save(customer);
    }

    @Test
    void test_createCustomer_throwsIllegalArgumentException_whenRequiredFieldsMissing() {
        CustomerDto invalidDto = new CustomerDto(); // todos los campos null

        assertThatThrownBy(() -> customerServiceImpl.createCustomer(invalidDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("All required fields (name, last name, CUIT, phone, and email) must be provided.");
    }

    @Test
    void test_createCustomer_throwsIllegalArgumentException_whenCuitDuplicate() {
        when(customerRepository.findByCuit(customerDto.getCuit())).thenReturn(Optional.of(customer));

        assertThatThrownBy(() -> customerServiceImpl.createCustomer(customerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The CUIT is already registered.");
    }

    @Test
    void test_createCustomer_throwsIllegalArgumentException_whenEmailDuplicate() {
        when(customerRepository.findByCuit(customerDto.getCuit())).thenReturn(Optional.empty());
        when(customerRepository.findByEmail(customerDto.getEmail())).thenReturn(Optional.of(customer));

        assertThatThrownBy(() -> customerServiceImpl.createCustomer(customerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The email is already registered.");
    }


}
