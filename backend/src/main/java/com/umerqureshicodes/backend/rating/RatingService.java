package com.umerqureshicodes.backend.rating;

import com.umerqureshicodes.backend.auth.AppUser;
import com.umerqureshicodes.backend.auth.AppUserRepository;
import com.umerqureshicodes.backend.exceptions.GeneralException;
import com.umerqureshicodes.backend.recipe.Recipe;
import com.umerqureshicodes.backend.recipe.RecipeRepository;
import com.umerqureshicodes.backend.recipe.RecipeService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RatingService {
    private final RatingRepository ratingRepository;
    private final AppUserRepository appUserRepository;
    private final RecipeRepository recipeRepository;
    private final RecipeService recipeService;

    public RatingService(RatingRepository ratingRepository, AppUserRepository appUserRepository,
                         RecipeRepository recipeRepository, RecipeService recipeService) {
        this.ratingRepository = ratingRepository;
        this.appUserRepository = appUserRepository;
        this.recipeRepository = recipeRepository;
        this.recipeService = recipeService;
    }

    public RatingResponse save(RatingRequest ratingRequest, String authorEmail) {
        AppUser author = appUserRepository.findByEmail(authorEmail).orElseThrow();
        Recipe recipe = recipeRepository.findById(ratingRequest.recipeId()).orElseThrow();
        if (authorEmail.equals(recipe.getAppUser().getEmail())) {
            throw new GeneralException("You can't rate your own recipe");
        }

        Optional<Rating> prevRating = ratingRepository.findById(new RatingId(authorEmail, ratingRequest.recipeId()));
        if (prevRating.isPresent()) {
            throw new GeneralException("Rating already exists");
        }
        requireValidScore(ratingRequest.score());

        Rating rating = new Rating();
        rating.setAuthor(author);
        rating.setRecipe(recipe);
        rating.setScore(ratingRequest.score());
        RatingResponse response = ratingRepository.save(rating).toResponse();

        // Recalculate and update the recipe's average rating
        Double avgScore = ratingRepository.getAverageScore(ratingRequest.recipeId());
        recipeService.updateRating(ratingRequest.recipeId(), avgScore != null ? avgScore : 0.0);

        return response;
    }

    // The current user's rating for a recipe, or empty if they haven't rated it yet
    public RatingResponse getMyRating(Long recipeId, String authorEmail){
        AppUser author = appUserRepository.findByEmail(authorEmail).orElseThrow();
        Optional<Rating> rating = ratingRepository.findById(new RatingId(authorEmail, recipeId));
        return rating.map(Rating::toResponse).orElse(null);
    }


    @Transactional // don't need to return optional, updating a recipe means its always there
    public RatingResponse updateRating(RatingRequest ratingRequest, String authorEmail) {
        requireValidScore(ratingRequest.score());
        Rating rating = ratingRepository.findById(new RatingId(authorEmail, ratingRequest.recipeId())).orElseThrow();
        Recipe recipe = recipeRepository.findById(ratingRequest.recipeId()).orElseThrow();
        rating.setScore(ratingRequest.score());
        recipe.setRating(ratingRepository.getAverageScore(ratingRequest.recipeId()));
        return rating.toResponse();
    }

    // Both create and update must reject scores outside 1-5, or one request could skew a recipe's average
    private static void requireValidScore(int score) {
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Rating score must be between 1 and 5");
        }
    }
}
