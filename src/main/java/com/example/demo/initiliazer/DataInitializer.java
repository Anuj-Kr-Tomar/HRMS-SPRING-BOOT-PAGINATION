package com.example.demo.initiliazer;

import com.example.demo.entity.Role;
import com.example.demo.entity.RoleName;
import com.example.demo.entity.User;
import com.example.demo.repo.RoleRepository;
import com.example.demo.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Create roles if not exist
        Role adminRole = roleRepository.findByRolename(RoleName.ROLE_ADMIN)
                .orElseGet(() -> {
                    System.out.println("Creating ROLE_ADMIN");
                    return roleRepository.save(Role.builder().rolename(RoleName.ROLE_ADMIN).build());
                });

        Role hrRole = roleRepository.findByRolename(RoleName.ROLE_HR)
                .orElseGet(() -> {
                    System.out.println(" Creating ROLE_HR");
                    return roleRepository.save(Role.builder().rolename(RoleName.ROLE_HR).build());
                });

        Role employeeRole = roleRepository.findByRolename(RoleName.ROLE_EMPLOYEE)
                .orElseGet(() -> {
                    System.out.println(" Creating ROLE_EMPLOYEE");
                    return roleRepository.save(Role.builder().rolename(RoleName.ROLE_EMPLOYEE).build());
                });

        // Create Admin User
        if (!userRepository.existsByEmail("admin@ems.com")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@ems.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .enabled(true)
                    .roles(Set.of(adminRole))
                    .build();
            userRepository.save(admin);
            System.out.println("Admin created: admin@ems.com / admin123");
        }

        // Create HR User
        if (!userRepository.existsByEmail("hr@ems.com")) {
            User hrUser = User.builder()
                    .username("hr_user")
                    .email("hr@ems.com")
                    .passwordHash(passwordEncoder.encode("hr123"))
                    .enabled(true)
                    .roles(Set.of(hrRole))
                    .build();
            userRepository.save(hrUser);
            System.out.println("HR created: hr@ems.com / hr123");
        }

        // Create Employee User
        if (!userRepository.existsByEmail("employee@ems.com")) {
            User employee = User.builder()
                    .username("employee")
                    .email("employee@ems.com")
                    .passwordHash(passwordEncoder.encode("emp123"))
                    .enabled(true)
                    .roles(Set.of(employeeRole))
                    .build();
            userRepository.save(employee);
            System.out.println("Employee created: employee@ems.com / emp123");
        }

        System.out.println("\n All test users created successfully!\n");
        System.out.println(" Test Credentials:");
        System.out.println("   Admin:    admin@ems.com    / admin123");
        System.out.println("   HR:       hr@ems.com       / hr123");
        System.out.println("   Employee: employee@ems.com / emp123\n");
    }
}