package com.sip.ams;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sip.ams.entities.ERole;
import com.sip.ams.entities.Role;
import com.sip.ams.entities.User;
import com.sip.ams.repositories.RoleRepository;
import com.sip.ams.repositories.UserRepository;

@SpringBootApplication
public class AmsSesameApplication {

	public static void main(String[] args) {
		SpringApplication.run(AmsSesameApplication.class, args);
	}

	@Bean
	CommandLineRunner init(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			// Create roles if they don't exist
			for (ERole roleEnum : ERole.values()) {
				if (roleRepository.findByName(roleEnum).isEmpty()) {
					Role role = new Role(roleEnum);
					roleRepository.save(role);
					System.out.println("Created role: " + roleEnum);
				}
			}

			// Create superadmin user if it doesn't exist
			if (!userRepository.existsByUsername("superadmin")) {
				User superadmin = new User();
				superadmin.setUsername("superadmin");
				superadmin.setEmail("superadmin@ams.com");
				superadmin.setPassword(passwordEncoder.encode("superadmin123"));
				superadmin.setFirstName("Super");
				superadmin.setLastName("Admin");
				superadmin.setCompanyName("AMS");
				superadmin.setPhoneNumber("+1234567890");
				superadmin.setCountry("Global");

				// Assign SUPER_ADMIN role
				Set<Role> roles = new HashSet<>();
				Role superAdminRole = roleRepository.findByName(ERole.SUPER_ADMIN)
						.orElseThrow(() -> new RuntimeException("Error: Role SUPER_ADMIN not found."));
				roles.add(superAdminRole);
				superadmin.setRoles(roles);

				userRepository.save(superadmin);
				System.out.println("✓ Superadmin user created successfully!");
				System.out.println("  Username: superadmin");
				System.out.println("  Password: superadmin123");
				System.out.println("  Email: superadmin@ams.com");
			} else {
				System.out.println("Superadmin user already exists.");
			}
		};
	}

}
