package com.recipeplatform.repository;

import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByStatusOrderByCreatedAtDesc(String status);

    List<Recipe> findByUserOrderByCreatedAtDesc(User user);

    List<Recipe> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);

    long countByUser(User user);

    long countByUserAndStatus(User user, String status);

    @Query("SELECT r FROM Recipe r WHERE r.status = 'APPROVED' AND " +
           "(LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(r.category) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Recipe> searchApprovedRecipes(@Param("keyword") String keyword);

    List<Recipe> findByStatusAndCategoryIgnoreCaseOrderByCreatedAtDesc(String status, String category);

    @Query("SELECT r.category, COUNT(r) FROM Recipe r GROUP BY r.category")
    List<Object[]> countRecipesByCategory();
}
