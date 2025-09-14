package com.example.bankcards.config;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.RoleName;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@ConditionalOnProperty(name = "app.data-loader.enabled", havingValue = "true", matchIfMissing = true)
public class DataLoader implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    public DataLoader(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(String... args) {
        // Создание ролей если их нет
        if (roleRepository.count() == 0) {
            Role adminRole = new Role(RoleName.ADMIN);
            Role userRole = new Role(RoleName.USER);
            
            roleRepository.save(adminRole);
            roleRepository.save(userRole);
        }
        
        // Создание админа если его нет
        if (!userRepository.existsByUsername("admin")) {
            Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
            
            User admin = new User("admin", "admin@bank.com", 
                    passwordEncoder.encode("admin123"), "System Administrator");
            admin.setRoles(Set.of(adminRole));
            
            userRepository.save(admin);
        }
        
        // Создание тестового пользователя если его нет
        if (!userRepository.existsByUsername("user")) {
            Role userRole = roleRepository.findByName(RoleName.USER).orElseThrow();
            
            User user = new User("user", "user@bank.com", 
                    passwordEncoder.encode("user123"), "Test User");
            user.setRoles(Set.of(userRole));
            
            userRepository.save(user);
        }
    }
}