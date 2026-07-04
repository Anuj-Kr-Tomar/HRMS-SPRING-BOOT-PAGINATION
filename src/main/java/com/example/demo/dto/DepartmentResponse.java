package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DepartmentResponse {
	
    private Long id;
    private String name;
    private String description;
    private String location;
    private Long managerId;
    private String managerName;
    private int employeeCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
}