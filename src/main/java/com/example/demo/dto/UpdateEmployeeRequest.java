package com.example.demo.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEmployeeRequest {

    private String phone;
    private String designation;
    private Long departmentId;
    private Long managerId;
    private BigDecimal salary;
    private LocalDate joiningDate;
}