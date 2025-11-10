package com.challengue.customers.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The name is required")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Last name is required")
    @Column(nullable = false, length = 100)
    private String lastName;

    @NotNull(message = "Date of birth is required")
    @Column(nullable = false)
    private LocalDate dateBirth;

    @NotBlank(message = "The CUIT is required")
    @Pattern(regexp = "^\\d{2}-\\d{8}-\\d{1}$", message = "The CUIT format must be: XX-XXXXXXXX-X")
    @Column(nullable = false, length = 13, unique = true)
    private String cuit;

    @Column(length = 255)
    private String address;

    @NotBlank(message = "The phone is required.")
    @Pattern(regexp = "^\\+?[0-9\\-\\s()]{10,}$", message = "The phone number format is invalid.")
    @Column(nullable = false, length = 20)
    private String cellPhone;

    @NotBlank(message = "The email is required.")
    @Email(message = "The email format is invalid")
    @Column(nullable = false, length = 255, unique = true)
    private String email;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDate createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
    }
}
