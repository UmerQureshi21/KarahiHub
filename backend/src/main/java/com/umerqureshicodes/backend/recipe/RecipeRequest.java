package com.umerqureshicodes.backend.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

// @Size limits match the DB's default VARCHAR(255) columns (longer text would fail on save),
// and cap list lengths so one request can't carry thousands of rows.
public record RecipeRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Size(max = 255) String description,
        @NotEmpty @Size(max = 50) List<@Valid IngredientRequest> ingredients,
        @NotEmpty @Size(max = 50) List<@NotBlank @Size(max = 255) String> instructions,
        @Min(0) int prepTime,
        @Min(0) int cookTime,
        @Min(1) int servingCount,
        @NotEmpty @Size(max = 9) List<RecipeCategory> categories
) {
}
