package com.localgrocery.config;

import com.localgrocery.model.Item;
import com.localgrocery.model.UserAccount;
import com.localgrocery.repository.ItemRepository;
import com.localgrocery.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class SeedDataConfig {
    @Bean
    CommandLineRunner seedData(
            ItemRepository itemRepository,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            seedItems(itemRepository);
            seedAdmin(userAccountRepository, passwordEncoder);
        };
    }

    private void seedItems(ItemRepository itemRepository) {
        if (itemRepository.count() > 0) {
            return;
        }

        itemRepository.saveAll(List.of(
                createItem("Tomato", "Vegetables", 30.0, 80),
                createItem("Milk", "Dairy", 55.0, 60),
                createItem("Bread", "Bakery", 40.0, 45),
                createItem("Rice 1kg", "Grains", 72.0, 70),
                createItem("Apple", "Fruits", 120.0, 35)
        ));
    }

    private void seedAdmin(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        if (userAccountRepository.findByRole("ADMIN").isPresent()) {
            return;
        }

        UserAccount admin = new UserAccount();
        admin.setFullName("Administrator");
        admin.setEmail("admin@local-grocery");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");
        userAccountRepository.save(admin);
    }

    private Item createItem(String name, String category, double price, int stock) {
        Item item = new Item();
        item.setName(name);
        item.setCategory(category);
        item.setPrice(price);
        item.setStock(stock);
        return item;
    }
}
