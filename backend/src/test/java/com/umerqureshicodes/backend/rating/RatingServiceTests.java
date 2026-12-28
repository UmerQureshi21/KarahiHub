package com.umerqureshicodes.backend.rating;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.umerqureshicodes.backend.auth.AppUserRepository;
import com.umerqureshicodes.backend.recipe.RecipeRepository;
import com.umerqureshicodes.backend.recipe.RecipeService;

import org.junit.jupiter.api.Test;

class RatingServiceTests {

    @Test
    void update_with_score_above_five_raises() {
        RatingRepository ratings = mock(RatingRepository.class);
        RatingService service =
                new RatingService(
                        ratings,
                        mock(AppUserRepository.class),
                        mock(RecipeRepository.class),
                        mock(RecipeService.class));

        assertThatThrownBy(() -> service.updateRating(new RatingRequest(1L, 1000), "a@example.com"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(ratings);
    }
}
