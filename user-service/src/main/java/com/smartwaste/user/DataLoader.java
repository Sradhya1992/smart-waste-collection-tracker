package com.smartwaste.user;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner seedUsers(UserRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(user("Riya Sharma", "resident@demo.com", "password", "Green Park", "9876543210", UserRole.RESIDENT));
            repository.save(user("Amit Collector", "collector@demo.com", "password", "North Route", "9876500001", UserRole.COLLECTOR));
            repository.save(user("Municipal Admin", "admin@demo.com", "password", "Central Office", "9876500002", UserRole.ADMIN));
        };
    }

    private AppUser user(String name, String email, String password, String area, String phone, UserRole role) {
        AppUser user = new AppUser();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setArea(area);
        user.setPhone(phone);
        user.setRole(role);
        return user;
    }
}
