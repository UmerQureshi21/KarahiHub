package com.umerqureshicodes.backend.recipe;

import jakarta.validation.constraints.Size;

// Validated when nested in RecipeRequest (List<@Valid IngredientRequest>)
public record IngredientRequest(
        @Size(max = 100) String name,
        @Size(max = 50) String quantity,
        @Size(max = 50) String unitOfMeasurement
) {
}
