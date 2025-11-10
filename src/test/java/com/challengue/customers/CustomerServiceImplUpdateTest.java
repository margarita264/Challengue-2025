package com.challengue.customers;

import com.challengue.customers.domain.Customer;
import com.challengue.customers.exception.DuplicateResourceException;
import com.challengue.customers.repository.CustomerRepository;
import com.challengue.customers.service.dto.CustomerDto;
import com.challengue.customers.service.impl.CustomerServiceImpl;
import com.challengue.customers.service.mapper.CustomerMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceImplUpdateTest {

    @InjectMocks
    private CustomerServiceImpl customerServiceImpl;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    private Customer customer;
    private CustomerDto customerDto;

    @BeforeEach
    void setup() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John");
        customer.setLastName("Doe");
        customer.setCuit("20-12345678-9");
        customer.setCellPhone("12-3456789-0");
        customer.setEmail("john@example.com");

        customerDto = new CustomerDto();
        customerDto.setId(1L);
        customerDto.setName("John Updated");
        customerDto.setLastName("Doe Updated");
        customerDto.setCuit("20-12345678-9");
        customerDto.setCellPhone("0987654321");
        customerDto.setEmail("john.updated@example.com");
    }

    @Test
    void test_updateCustomer_successful() {
        // Mocks
        when(customerRepository.findById(customerDto.getId())).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        // Ejecutar método
        CustomerDto result = customerServiceImpl.updateCustomer(customerDto);

        // Verificar resultados
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("John Updated");
        assertThat(result.getEmail()).isEqualTo("john.updated@example.com");
        verify(customerRepository).save(customer);
    }

    @Test
    void test_updateCustomer_throwsIllegalArgumentException_whenIdIsNull() {
        customerDto.setId(null);

        assertThatThrownBy(() -> customerServiceImpl.updateCustomer(customerDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A valid customer ID is required");
    }

    @Test
    void test_updateCustomer_throwsEntityNotFoundException_whenCustomerDoesNotExist() {
        when(customerRepository.findById(customerDto.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerServiceImpl.updateCustomer(customerDto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Client whith ID " + customerDto.getId() + "does not exist");
    }

    @Test
    void test_updateCustomer_throwsDuplicateResourceException_whenCuitAlreadyExists() {
        Customer otherCustomer = new Customer();
        otherCustomer.setId(2L);
        otherCustomer.setCuit("20987654321");

        customerDto.setCuit("20987654321");

        when(customerRepository.findById(customerDto.getId())).thenReturn(Optional.of(customer));
        when(customerRepository.findByCuit(customerDto.getCuit())).thenReturn(Optional.of(otherCustomer));

        assertThatThrownBy(() -> customerServiceImpl.updateCustomer(customerDto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("The CUIT to be updated already exists");
    }

    @Test
    void test_updateCustomer_throwsDuplicateResourceException_whenEmailAlreadyExists() {
        Customer otherCustomer = new Customer();
        otherCustomer.setId(2L);
        otherCustomer.setEmail("existing@example.com");

        customerDto.setEmail("existing@example.com");

        when(customerRepository.findById(customerDto.getId())).thenReturn(Optional.of(customer));
        // No es necesario stub findByCuit si el CUIT no cambia
        when(customerRepository.findByEmail(customerDto.getEmail())).thenReturn(Optional.of(otherCustomer));

        assertThatThrownBy(() -> customerServiceImpl.updateCustomer(customerDto))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("The email to be updated already exists");
    }

    @Test
    void test_deleteCustomer_deletesCustomer_whenIdIsValid() {
        // Given
        Long id = 1L;
        when(customerRepository.existsById(id)).thenReturn(true);

        // When
        customerServiceImpl.deleteCustomer(id);

        // Then
        verify(customerRepository).existsById(id);
        verify(customerRepository).deleteById(id);
    }

    @Test
    void test_deleteCustomer_throwsIllegalArgumentException_whenIdIsNullOrNegative() {
        // Null ID
        assertThatThrownBy(() -> customerServiceImpl.deleteCustomer(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The customer ID must be a positive number.");

        // Negative ID
        assertThatThrownBy(() -> customerServiceImpl.deleteCustomer(-1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The customer ID must be a positive number.");
    }

    @Test
    void test_deleteCustomer_throwsEntityNotFoundException_whenCustomerDoesNotExist() {
        // Given
        Long id = 2L;
        when(customerRepository.existsById(id)).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> customerServiceImpl.deleteCustomer(id))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessage("Customer with ID " + id + " not found.");
    }

}

