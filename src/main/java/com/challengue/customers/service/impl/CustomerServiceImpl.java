package com.challengue.customers.service.impl;

import com.challengue.customers.domain.Customer;
import com.challengue.customers.exception.DuplicateResourceException;
import com.challengue.customers.exception.ResourceNotFoundException;
import com.challengue.customers.repository.CustomerRepository;
import com.challengue.customers.service.CustomerService;
import com.challengue.customers.service.dto.CustomerDto;
import com.challengue.customers.service.mapper.CustomerMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomerServiceImpl implements CustomerService {

    public static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    /**
     * Retrieves a paginated list of all customers in the system.
     * <p>
     * This method fetches customer entities from the database using pagination
     * and converts them into {@link CustomerDto} objects through the {@link CustomerMapper}.
     * The pagination information such as page number, size, and sorting can be
     * provided through the {@link Pageable} parameter.
     * </p>
     *
     * @param pageable an instance of {@link Pageable} that defines pagination and sorting parameters.
     * @return a {@link Page} of {@link CustomerDto} representing the paginated list of customers.
     * @author mzerpa
     */
    @Override
    public Page<CustomerDto> getAllCustomers(Pageable pageable) {
        log.info("Getting all the customers (paginated)");
        return customerRepository.findAll(pageable)
                .map(customerMapper::toDto);
    }


    /**
     * Retrieves a customer by its ID.
     * <p>
     * If the provided ID is invalid or the customer does not exist in the database,
     * an exception will be thrown.
     * </p>
     *
     * @param id the unique identifier of the customer to retrieve.
     * @return a {@link CustomerDto} representing the found customer.
     * @throws IllegalArgumentException  if the provided ID is null or not positive.
     * @throws ResourceNotFoundException if no customer is found with the given ID.
     * @author mzerpa
     */
    @Override
    public CustomerDto getCustomerById(Long id) {
        log.info("Searching for customer with ID: {}", id);

        if (id == null || id <= 0) {
            log.warn("Invalid ID provided: {}", id);
            throw new IllegalArgumentException("The ID must be a positive number");
        }

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        return customerMapper.toDto(customer);
    }

    /**
     * Searches customers by name with pagination support.
     *
     * <p>Returns a paginated list of customers whose names contain the provided text.
     * Throws an exception if the name is null or empty.</p>
     *
     * @param name     the text to search for in customer names
     * @param pageable pagination information (page number, size, sort)
     * @return a paginated list of matching customers
     * @throws IllegalArgumentException if the search name is empty or null
     * @author mzerpa
     */
    @Override
    public Page<CustomerDto> searchCustomerByName(String name, Pageable pageable) {
        log.info("Searching for customers by name: {}", name);

        if (name == null || name.trim().isEmpty()) {
            log.warn("Search attempted with an empty name");
            throw new IllegalArgumentException("The search name cannot be empty");
        }

        return customerRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(customerMapper::toDto);
    }


    /**
     * Creates a new customer in the system after validating business rules.
     *
     * <p>This method performs the following validations before persisting the entity:
     * <ul>
     *   <li>Required fields (name, last name, CUIT, phone, and email) must not be empty.</li>
     *   <li>CUIT and email must be unique in the database.</li>
     *   <li>CUIT and email formats are validated at the DTO level using annotations.</li>
     * </ul>
     *
     * @param customerDto the {@link CustomerDto} containing the customer information to be created.
     * @return a {@link CustomerDto} representing the saved customer with its generated ID.
     * @throws IllegalArgumentException if any required field is missing or if CUIT/email already exist.
     * @author mzerpa
     */
    @Override
    public CustomerDto createCustomer(CustomerDto customerDto) {
        log.info("Creating new customer with email: {}", customerDto.getEmail());

        if (customerDto.getName() == null || customerDto.getName().trim().isEmpty() ||
                customerDto.getLastName() == null || customerDto.getLastName().trim().isEmpty() ||
                customerDto.getCuit() == null || customerDto.getCuit().trim().isEmpty() ||
                customerDto.getCellPhone() == null || customerDto.getCellPhone().trim().isEmpty() ||
                customerDto.getEmail() == null || customerDto.getEmail().trim().isEmpty()) {

            log.warn("Attempt to create customer with missing required fields: {}", customerDto);
            throw new IllegalArgumentException("All required fields (name, last name, CUIT, phone, and email) must be provided.");
        }

        if (customerRepository.findByCuit(customerDto.getCuit()).isPresent()) {
            log.warn("Attempt to create customer with duplicate CUIT: {}", customerDto.getCuit());
            throw new IllegalArgumentException("The CUIT is already registered.");
        }

        if (customerRepository.findByEmail(customerDto.getEmail()).isPresent()) {
            log.warn("Attempt to create customer with duplicate email: {}", customerDto.getEmail());
            throw new IllegalArgumentException("The email is already registered.");
        }

        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer successfully created with ID: {}", savedCustomer.getId());

        return customerMapper.toDto(savedCustomer);
    }

    /**
     * Updates an existing customer with the provided details.
     *
     * @param customerDetails DTO containing updated customer information.
     * @return Updated {@link CustomerDto}.
     * @throws EntityNotFoundException    if the customer with the given ID does not exist.
     * @throws IllegalArgumentException   if the ID is null.
     * @throws DuplicateResourceException if the CUIT or email already exist in another customer.
     * @author mzerpa
     */
    @Override
    public CustomerDto updateCustomer(CustomerDto customerDetails) {
        log.info("Updating client with ID: {}", customerDetails.getId());

        if (customerDetails.getId() == null) {
            log.warn("Invalid ID when updating customer", customerDetails);
            throw new IllegalArgumentException("A valid customer ID is required");
        }

        Optional<Customer> clienteOptional = customerRepository.findById(customerDetails.getId());
        if (clienteOptional.isEmpty()) {
            log.warn("Client ID does not exist: {}", customerDetails.getId());
            throw new EntityNotFoundException("Client whith ID " + customerDetails.getId() + "does not exist");
        }

        Customer cliente = clienteOptional.get();

        if (!cliente.getCuit().equals(customerDetails.getCuit()) &&
                customerRepository.findByCuit(customerDetails.getCuit()).isPresent()) {
            log.warn("The CUIT to be updated already exists: {}", customerDetails.getCuit());
            throw new DuplicateResourceException("The CUIT to be updated already exists: " + customerDetails.getCuit());
        }

        if (!cliente.getEmail().equals(customerDetails.getEmail()) &&
                customerRepository.findByEmail(customerDetails.getEmail()).isPresent()) {
            log.warn("The email to be updated already exists: {}", customerDetails.getEmail());
            throw new DuplicateResourceException("The email to be updated already exists: " + customerDetails.getEmail());
        }

        cliente.setName(customerDetails.getName());
        cliente.setLastName(customerDetails.getLastName());
        cliente.setDateBirth(customerDetails.getDateBirth());
        cliente.setCuit(customerDetails.getCuit());
        cliente.setAddress(customerDetails.getAddress());
        cliente.setCellPhone(customerDetails.getCellPhone());
        cliente.setEmail(customerDetails.getEmail());

        Customer clienteActualizado = customerRepository.save(cliente);
        log.info("Client successfully updated with ID: {}", clienteActualizado.getId());
        return customerMapper.toDto(clienteActualizado);
    }

    /**
     * Deletes a customer by its ID.
     *
     * @param id the unique identifier of the customer to delete
     * @throws IllegalArgumentException if the ID is null or not positive
     * @throws EntityNotFoundException  if no customer exists with the given ID
     * @author mzerpa
     */
    @Override
    public void deleteCustomer(Long id) {
        log.info("Deleting customer with ID: {}", id);

        if (id == null || id <= 0) {
            log.warn("Invalid ID for deletion: {}", id);
            throw new IllegalArgumentException("The customer ID must be a positive number.");
        }

        if (!customerRepository.existsById(id)) {
            log.warn("Attempt to delete non-existent customer with ID: {}", id);
            throw new EntityNotFoundException("Customer with ID " + id + " not found.");
        }

        customerRepository.deleteById(id);
        log.info("Customer successfully deleted with ID: {}", id);
    }

}