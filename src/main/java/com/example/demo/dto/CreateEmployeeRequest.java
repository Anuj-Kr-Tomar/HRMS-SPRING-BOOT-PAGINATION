package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmployeeRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank @Email
    private String email;

    private String phone;
    private LocalDate dateOfBirth;
    private String gender;

    @NotNull
    private LocalDate joiningDate;

    @NotNull
    private Long departmentId;

    private String designation;
    private Long managerId;

    @NotNull @Positive
    private BigDecimal salary;
}