package com.recipeplatform.service;

import com.recipeplatform.model.Rating;
import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import com.recipeplatform.repository.RatingRepository;
import com.recipeplatform.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private SettingService settingService;

    @org.springframework.transaction.annotation.Transactional
    public Rating rateRecipe(Long recipeId, User user, int stars) {
        if (!settingService.isRatingsAllowed()) {
            throw new IllegalStateException("Ratings are currently disabled by the administrator.");
        }
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 stars.");
        }

        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found"));

        // Check if user already rated this recipe; if so, update rating, else create new
        Optional<Rating> existing = ratingRepository.findByRecipeAndUser(recipe, user);
        Rating rating;
        if (existing.isPresent()) {
            rating = existing.get();
            rating.setRating(stars);
        } else {
            rating = new Rating(recipe, user, stars);
        }

        Rating savedRating = ratingRepository.save(rating);
        recipe.getRatings().add(savedRating);
        activityService.logActivity(user, "Rated recipe: " + recipe.getTitle() + " (" + stars + " stars)");
        return savedRating;
    }

    public Optional<Rating> getUserRatingForRecipe(Recipe recipe, User user) {
        return ratingRepository.findByRecipeAndUser(recipe, user);
    }

    public long countTotalRatings() {
        return ratingRepository.count();
    }
}
