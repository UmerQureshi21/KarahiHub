package com.umerqureshicodes.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.umerqureshicodes.backend.recipe.CategoryRepository;
import com.umerqureshicodes.backend.recipe.RecipeCategory;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestConstructor;

// Boots the app with the prod profile to check it won't wipe or fake-seed a real database.
@SpringBootTest
@ActiveProfiles("prod")
// Lets Spring fill the constructor below (constructor injection, no @Autowired fields)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class ProdProfileTests {

    private final ApplicationContext context;
    private final Environment environment;
    private final CategoryRepository categoryRepository;

    ProdProfileTests(
            ApplicationContext context,
            Environment environment,
            CategoryRepository categoryRepository) {
        this.context = context;
        this.environment = environment;
        this.categoryRepository = categoryRepository;
    }

    @Test
    void demo_seeder_does_not_run_in_prod() {
        assertThat(context.getBeansOfType(DataSeeder.class)).isEmpty();
    }

    @Test
    void categories_are_still_seeded_in_prod() {
        assertThat(categoryRepository.count()).isEqualTo(RecipeCategory.values().length);
    }

    @Test
    void prod_does_not_drop_the_schema() {
        assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("update");
    }
}
