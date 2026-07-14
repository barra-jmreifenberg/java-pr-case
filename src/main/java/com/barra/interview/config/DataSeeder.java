package com.barra.interview.config;

import com.barra.interview.domain.Product;
import com.barra.interview.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) {
                return;
            }
            productRepository.saveAll(List.of(
                    new Product("Mechanical Keyboard", "Tactile switches, compact layout",
                            new BigDecimal("89.90"), 25),
                    new Product("Wireless Mouse", "Ergonomic, rechargeable",
                            new BigDecimal("39.50"), 40),
                    new Product("USB-C Hub", "7-in-1 aluminium hub",
                            new BigDecimal("54.00"), 15),
                    new Product("27\" Monitor", "QHD 165Hz IPS panel",
                            new BigDecimal("299.99"), 10)
            ));
        };
    }
}
