package com.recipeplatform.repository;

import com.recipeplatform.model.Rating;
import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    Optional<Rating> findByRecipeAndUser(Recipe recipe, User user);
    long countByRecipe(Recipe recipe);
}
