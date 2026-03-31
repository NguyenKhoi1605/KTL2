package com.example.productmanagement.config;

import com.example.productmanagement.model.Account;
import com.example.productmanagement.model.Category;
import com.example.productmanagement.model.Product;
import com.example.productmanagement.model.Role;
import com.example.productmanagement.repository.AccountRepository;
import com.example.productmanagement.repository.CategoryRepository;
import com.example.productmanagement.repository.ProductRepository;
import com.example.productmanagement.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/**
 * Configuration class for initializing application data.
 * Creates default roles, accounts, and categories on startup.
 */
@Configuration
public class DataInitializer {

    /**
     * Initialize default roles, accounts, and categories.
     */
    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository,
                                       AccountRepository accountRepository,
                                       CategoryRepository categoryRepository,
                                       ProductRepository productRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            // Initialize roles
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));

            // Initialize default accounts
            if (!accountRepository.existsByUsername("admin")) {
                Account admin = new Account("admin", passwordEncoder.encode("123456"));
                admin.setEnabled(true);
                admin.setFullName("Administrator");
                admin.setEmail("admin@example.com");
                admin.setRoles(Set.of(adminRole, userRole));
                accountRepository.save(admin);
            }

            if (!accountRepository.existsByUsername("user")) {
                Account user = new Account("user", passwordEncoder.encode("123456"));
                user.setEnabled(true);
                user.setFullName("Regular User");
                user.setEmail("user@example.com");
                user.setRoles(Set.of(userRole));
                accountRepository.save(user);
            }

            // Initialize default categories
            String[] categoryNames = {"Electronics", "Clothing", "Books", "Home & Garden", "Sports"};
            for (String categoryName : categoryNames) {
                categoryRepository.findByName(categoryName)
                        .orElseGet(() -> categoryRepository.save(new Category(categoryName)));
            }

            // Initialize sample products (if none exist)
            if (productRepository.count() == 0) {
                Category electronics = categoryRepository.findByName("Electronics").orElse(null);
                Category clothing = categoryRepository.findByName("Clothing").orElse(null);
                Category books = categoryRepository.findByName("Books").orElse(null);

                if (electronics != null) {
                    productRepository.save(new Product("Smartphone", 699.99, "/uploads/product-images/smartphone.jpg", electronics));
                    productRepository.save(new Product("Laptop", 1299.99, "/uploads/product-images/laptop.jpg", electronics));
                    productRepository.save(new Product("Wireless Headphones", 199.99, "/uploads/product-images/headphones.jpg", electronics));
                }

                if (clothing != null) {
                    productRepository.save(new Product("T-Shirt", 29.99, "/uploads/product-images/tshirt.jpg", clothing));
                    productRepository.save(new Product("Jeans", 59.99, "/uploads/product-images/jeans.jpg", clothing));
                }

                if (books != null) {
                    productRepository.save(new Product("Spring Boot in Action", 49.99, "/uploads/product-images/book1.jpg", books));
                    productRepository.save(new Product("Clean Code", 39.99, "/uploads/product-images/book2.jpg", books));
                }
            }
        };
    }
}
