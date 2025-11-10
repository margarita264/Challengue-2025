package com.challengue.customers.service.mapper;
import com.challengue.customers.domain.Customer;
import com.challengue.customers.service.dto.CustomerDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerMapper extends EntityMapper<CustomerDto, Customer> {
}


