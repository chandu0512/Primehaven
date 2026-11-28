package com.primehaven.auth.config;

import com.primehaven.auth.model.Role;
import com.primehaven.auth.model.User;
import com.primehaven.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                logger.info("Database is empty. Seeding initial users for PrimeHaven Real Estate...");

                // 1. Admin
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@primehaven.com");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setFullName("PrimeHaven Administrator");
                admin.setPhoneNumber("+1-800-555-0100");
                admin.setRole(Role.ROLE_ADMIN);
                userRepository.save(admin);

                // 2. Listing Agent
                User agent = new User();
                agent.setUsername("agent_sarah");
                agent.setEmail("sarah.jenkins@primehaven.com");
                agent.setPassword(passwordEncoder.encode("Agent@123"));
                agent.setFullName("Sarah Jenkins (Senior Broker)");
                agent.setPhoneNumber("+1-800-555-0199");
                agent.setRole(Role.ROLE_AGENT);
                userRepository.save(agent);

                // 3. Prospective Client
                User client = new User();
                client.setUsername("client_john");
                client.setEmail("john.doe@example.com");
                client.setPassword(passwordEncoder.encode("Client@123"));
                client.setFullName("John Doe (Buyer)");
                client.setPhoneNumber("+1-800-555-0155");
                client.setRole(Role.ROLE_CLIENT);
                userRepository.save(client);

                logger.info("Seed users created: admin (ADMIN), agent_sarah (AGENT), client_john (CLIENT)");
            }
        };
    }
}
