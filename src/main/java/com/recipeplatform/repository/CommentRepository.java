package com.recipeplatform.repository;

import com.recipeplatform.model.Comment;
import com.recipeplatform.model.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByRecipeOrderByCreatedAtDesc(Recipe recipe);
    long countByRecipe(Recipe recipe);
}
