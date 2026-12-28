package com.umerqureshicodes.backend.recipe;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

// The @Size limits on RecipeRequest (and nested IngredientRequest) are what keep oversized input
// out.
class RecipeRequestValidationTests {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private static RecipeRequest recipe(
            String title, List<IngredientRequest> ingredients, List<String> instructions) {
        return new RecipeRequest(
                title,
                "Tasty",
                ingredients,
                instructions,
                10,
                30,
                4,
                List.of(RecipeCategory.MAIN_COURSE));
    }

    private static final List<IngredientRequest> ONE_INGREDIENT =
            List.of(new IngredientRequest("Chicken", "1", "kg"));

    @Test
    void normal_recipe_is_valid() {
        assertThat(validator.validate(recipe("Karahi", ONE_INGREDIENT, List.of("Cook it"))))
                .isEmpty();
    }

    @Test
    void too_long_title_is_invalid() {
        assertThat(validator.validate(recipe("x".repeat(101), ONE_INGREDIENT, List.of("Cook it"))))
                .isNotEmpty();
    }

    @Test
    void too_many_instructions_is_invalid() {
        assertThat(
                        validator.validate(
                                recipe("Karahi", ONE_INGREDIENT, Collections.nCopies(51, "step"))))
                .isNotEmpty();
    }

    @Test
    void too_long_instruction_step_is_invalid() {
        assertThat(validator.validate(recipe("Karahi", ONE_INGREDIENT, List.of("x".repeat(256)))))
                .isNotEmpty();
    }

    @Test
    void too_long_nested_ingredient_name_is_invalid() {
        List<IngredientRequest> bad = List.of(new IngredientRequest("x".repeat(101), "1", "kg"));
        assertThat(validator.validate(recipe("Karahi", bad, List.of("Cook it")))).isNotEmpty();
    }
}
