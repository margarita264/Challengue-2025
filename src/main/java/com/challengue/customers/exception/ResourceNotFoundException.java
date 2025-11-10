package com.challengue.customers.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a requested resource (like a customer) is not found.
 *
 * <p>This exception triggers an HTTP 404 (Not Found) response when thrown
 * from a Spring controller.</p>
 *
 * @author Margarita
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

