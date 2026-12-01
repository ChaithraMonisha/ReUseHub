package com.reusehub;

import com.reusehub.entity.Category;
import com.reusehub.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CategoryDataInitializer {

    @Bean
    public CommandLineRunner initializeCategories(
            CategoryRepository categoryRepository) {

        return args -> {

            addCategory(categoryRepository, "Electronics",
                    "Mobiles, laptops, computers and electronic devices.");

            addCategory(categoryRepository, "Furniture",
                    "Tables, chairs, beds, sofas and other furniture.");

            addCategory(categoryRepository, "Clothing & Fashion",
                    "Clothes, footwear, bags and fashion accessories.");

            addCategory(categoryRepository, "Books & Education",
                    "Textbooks, novels, academic books and study materials.");

            addCategory(categoryRepository, "Home Appliances",
                    "Refrigerators, washing machines, fans and kitchen appliances.");

            addCategory(categoryRepository, "Sports & Fitness",
                    "Sports equipment, fitness items and outdoor gear.");

            addCategory(categoryRepository, "Vehicles",
                    "Bicycles, scooters, motorcycles and other vehicles.");

            addCategory(categoryRepository, "Toys & Games",
                    "Children's toys, board games and gaming accessories.");

            addCategory(categoryRepository, "Kitchen & Home",
                    "Kitchen utensils, home decor and household products.");

            addCategory(categoryRepository, "Others",
                    "Products that do not fit into other categories.");

            System.out.println("ReUseHub categories initialized successfully!");
        };
    }

    private void addCategory(
            CategoryRepository repository,
            String name,
            String description) {

        boolean exists = repository.findAll()
                .stream()
                .anyMatch(category ->
                        category.getCategoryName().equalsIgnoreCase(name));

        if (!exists) {
            Category category = new Category();
            category.setCategoryName(name);
            category.setDescription(description);

            repository.save(category);
        }
    }
}