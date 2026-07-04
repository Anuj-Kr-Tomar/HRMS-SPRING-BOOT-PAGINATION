# Human Resource Management System (HRMS)

A Human Resource Management System built using Spring Boot that provides secure REST APIs for managing employees, departments, and users. Authentication is handled using JWT, while authorization is enforced through Spring Security with role-based access control.

This project follows a layered architecture (Controller → Service → Repository → Database) and demonstrates clean API development using Spring Boot.

---

## Tech Stack

- Java 
- Spring Boot
- Spring Security
- Spring Data JPA (Hibernate)
- MySQL
- JWT Authentication
- Maven
- Lombok
- Jakarta Validation
- OpenAPI / Swagger

---

# Features

## Authentication

- User Login
- JWT Token Generation
- Password Encryption using BCrypt
- JWT Request Filter
- Stateless Authentication
- Custom UserDetailsService

---

## User Management

- Register New User (Admin Only)
- Assign Roles During Registration
- Duplicate Username Validation
- Duplicate Email Validation

---

## Employee Management

- Add Employee
- Update Employee
- View Employee by ID
- View All Employees
- Search Employee by Name or Email
- Filter Employees by Department
- Filter Employees by Employment Status
- Soft Delete Employee (Status changes to TERMINATED)
- Pagination Support

---

## Department Management

- Create Department
- Update Department
- Delete Department
- Search Department
- Assign Department Manager
- Prevent Department Deletion if Employees Exist

---

## Security

The application uses Spring Security with JWT authentication.

Supported Roles:

- ROLE_ADMIN
- ROLE_HR
- ROLE_EMPLOYEE

Access to APIs is controlled using `@PreAuthorize`.

---

# Project Structure

```
src
└── main
    ├── java
    │
    └── com.example.demo
        │
        ├── HrmsApplication.java
        │
        ├── config
        │   ├── JwtAuthFilter.java
        │   ├── JwtConfig.java
        │   ├── OpenApiConfig.java
        │   └── SecurityConfig.java
        │
        ├── Controller
        │   ├── AuthController.java
        │   ├── DepartmentController.java
        │   ├── EmployeeController.java
        │   └── PageController.java
        │
        ├── dto
        │   ├── AuthResponse.java
        │   ├── LoginRequest.java
        │   ├── RegisterRequest.java
        │   ├── CreateEmployeeRequest.java
        │   ├── UpdateEmployeeRequest.java
        │   ├── EmployeeResponse.java
        │   ├── DepartmentRequest.java
        │   └── DepartmentResponse.java
        │
        ├── entity
        │   ├── User.java
        │   ├── Role.java
        │   ├── RoleName.java
        │   ├── Employee.java
        │   ├── Department.java
        │   └── EmploymentStatus.java
        │
        ├── Exception
        │   ├── DuplicateResourceException.java
        │   ├── ResourceNotFoundException.java
        │   └── GlobalExceptionHandler.java
        │
        ├── initializer
        │   └── DataInitializer.java
        │
        ├── repo
        │   ├── UserRepository.java
        │   ├── RoleRepository.java
        │   ├── EmployeeRepository.java
        │   └── DepartmentRepository.java
        │
        └── service
            ├── AuthService.java
            ├── CustomUserDetailsService.java
            ├── EmployeeService.java
            └── DepartmentService.java
```

---

# REST API

## Authentication

| Method | Endpoint | Access |
|---------|----------|--------|
| POST | `/api/auth/login` | Public |
| POST | `/api/auth/register` | ADMIN |

---

## Employee APIs

| Method | Endpoint | Access |
|---------|----------|--------|
| POST | `/api/employees` | ADMIN, HR |
| GET | `/api/employees` | ADMIN, HR, EMPLOYEE |
| GET | `/api/employees/{id}` | ADMIN, HR, EMPLOYEE |
| PUT | `/api/employees/{id}` | ADMIN, HR |
| DELETE | `/api/employees/{id}` | ADMIN, HR |

---

## Department APIs

| Method | Endpoint | Access |
|---------|----------|--------|
| POST | `/api/departments` | ADMIN, HR |
| GET | `/api/departments` | ADMIN, HR, EMPLOYEE |
| GET | `/api/departments/{id}` | ADMIN, HR, EMPLOYEE |
| PUT | `/api/departments/{id}` | ADMIN, HR |
| DELETE | `/api/departments/{id}` | ADMIN |

---

# Running the Project

### Clone Repository

```bash
git clone https://github.com/yourusername/hrms.git
```

### Move into Project

```bash
cd hrms
```

### Configure Database

Update `application.properties`.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hrms
spring.datasource.username=root
spring.datasource.password=yourpassword
```

### Install Dependencies

```bash
mvn clean install
```

### Start Application

```bash
mvn spring-boot:run
```

Application runs at:

```
http://localhost:8080
```

---

# Authentication

After login, the server returns a JWT token.

Include it in every protected request.

```
Authorization: Bearer <JWT_TOKEN>
```

---

# Exception Handling

Global exception handling is implemented using `@ControllerAdvice`.

Custom exceptions include:

- ResourceNotFoundException
- DuplicateResourceException

Validation errors and authentication failures are also handled with meaningful responses.

---

# Data Initialization

On application startup, default roles are inserted automatically.

- ROLE_ADMIN
- ROLE_HR
- ROLE_EMPLOYEE

---

# Logging

SLF4J logging is used throughout the service layer to record:

- Login attempts
- User registration
- Employee operations
- Department operations
- Validation failures
- Exceptions

---

# Future Enhancements

Some features planned for future versions:

- Attendance Management
- Leave Management
- Payroll Module
- Employee Profile Upload
- Password Reset
- Refresh Tokens
- Unit & Integration Testing
- Docker Support

---

# Author

**Anuj Tomar**

This project was developed to strengthen practical knowledge of Spring Boot, Spring Security, JWT Authentication, REST API development, and layered application architecture.
