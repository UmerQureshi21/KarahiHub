package com.umerqureshicodes.backend.config;

import com.umerqureshicodes.backend.recipe.Category;
import com.umerqureshicodes.backend.recipe.CategoryRepository;
import com.umerqureshicodes.backend.recipe.RecipeCategory;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

// Inserts one Category row per RecipeCategory enum value, in EVERY profile (prod included),
// because creating a recipe looks its categories up in the DB.
// Only inserts the ones that are missing, so it's safe to run on every startup.
// @Order(1) makes it run before DataSeeder, which needs these rows to exist.
@Component
@Order(1)
public class CategorySeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public CategorySeeder(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        for (RecipeCategory rc : RecipeCategory.values()) {
            if (!categoryRepository.existsById(rc)) {
                categoryRepository.save(new Category(rc, new ArrayList<>()));
            }
        }
    }
}
