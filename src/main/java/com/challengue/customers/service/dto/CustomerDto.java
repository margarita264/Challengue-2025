package com.challengue.customers.service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    private Long id;
    private String name;
    private String lastName;
    private LocalDate dateBirth;
    private String cuit;
    private String address;
    private String cellPhone;
    private String email;
    private LocalDate createdAt;
}
