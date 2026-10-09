package com.recipeplatform.service;

import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import com.recipeplatform.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private SettingService settingService;

    public Recipe createRecipe(Recipe recipe, User user) {
        if (!user.isAdmin()) {
            int maxRecipes = settingService.getMaxRecipesPerUser();
            long userRecipes = recipeRepository.countByUser(user);
            if (userRecipes >= maxRecipes) {
                throw new IllegalStateException("You have reached the maximum allowed recipes (" + maxRecipes + ").");
            }
        }

        recipe.setUser(user);
        recipe.setStatus("PENDING");
        recipe.setCreatedAt(LocalDateTime.now());

        // Default placeholder image if none provided
        if (recipe.getImage() == null || recipe.getImage().isBlank()) {
            recipe.setImage("https://images.unsplash.com/photo-1495521821757-a1efb6729352?auto=format&fit=crop&w=800&q=80");
        }

        Recipe saved = recipeRepository.save(recipe);
        activityService.logActivity(user, "Submitted a recipe: " + recipe.getTitle());
        return saved;
    }

    public Recipe updateRecipe(Long id, Recipe updatedDetails, User loggedInUser) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found with ID: " + id));

        // Enforce ownership: only owner or Admin can update
        if (!recipe.getUser().getId().equals(loggedInUser.getId()) && !loggedInUser.isAdmin()) {
            throw new SecurityException("You are not authorized to edit this recipe.");
        }

        recipe.setTitle(updatedDetails.getTitle());
        recipe.setCategory(updatedDetails.getCategory());
        recipe.setIngredients(updatedDetails.getIngredients());
        recipe.setInstructions(updatedDetails.getInstructions());
        recipe.setPreparationTime(updatedDetails.getPreparationTime());
        recipe.setCookingTime(updatedDetails.getCookingTime());

        if (updatedDetails.getImage() != null && !updatedDetails.getImage().isBlank()) {
            recipe.setImage(updatedDetails.getImage());
        }

        // When a normal user updates an existing recipe, it requires re-approval
        if (!loggedInUser.isAdmin()) {
            recipe.setStatus("PENDING");
        }

        Recipe saved = recipeRepository.save(recipe);
        activityService.logActivity(loggedInUser, "Updated recipe: " + recipe.getTitle());
        return saved;
    }

    public void deleteRecipe(Long id, User loggedInUser) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found with ID: " + id));

        // Enforce ownership: only owner or Admin can delete
        if (!recipe.getUser().getId().equals(loggedInUser.getId()) && !loggedInUser.isAdmin()) {
            throw new SecurityException("You are not authorized to delete this recipe.");
        }

        recipeRepository.delete(recipe);
        activityService.logActivity(loggedInUser, "Deleted recipe: " + recipe.getTitle());
    }

    public Recipe approveRecipe(Long id, User admin) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found with ID: " + id));

        recipe.setStatus("APPROVED");
        Recipe saved = recipeRepository.save(recipe);
        activityService.logActivity(admin, "Approved recipe: " + recipe.getTitle() + " by " + recipe.getUser().getName());
        return saved;
    }

    public Recipe rejectRecipe(Long id, User admin) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found with ID: " + id));

        recipe.setStatus("REJECTED");
        Recipe saved = recipeRepository.save(recipe);
        activityService.logActivity(admin, "Rejected recipe: " + recipe.getTitle() + " by " + recipe.getUser().getName());
        return saved;
    }

    public Optional<Recipe> getRecipeById(Long id) {
        return recipeRepository.findById(id);
    }

    public List<Recipe> getApprovedRecipes() {
        return recipeRepository.findByStatusOrderByCreatedAtDesc("APPROVED");
    }

    public List<Recipe> getRecipesByUser(User user) {
        return recipeRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Recipe> searchApprovedRecipes(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getApprovedRecipes();
        }
        return recipeRepository.searchApprovedRecipes(keyword.trim());
    }

    public List<Recipe> filterByCategory(String category) {
        if (category == null || category.trim().isEmpty() || "All".equalsIgnoreCase(category)) {
            return getApprovedRecipes();
        }
        return recipeRepository.findByStatusAndCategoryIgnoreCaseOrderByCreatedAtDesc("APPROVED", category.trim());
    }

    // Statistics helpers
    public long countTotalRecipes() {
        return recipeRepository.count();
    }

    public long countPendingRecipes() {
        return recipeRepository.countByStatus("PENDING");
    }

    public long countApprovedRecipes() {
        return recipeRepository.countByStatus("APPROVED");
    }

    public long countRejectedRecipes() {
        return recipeRepository.countByStatus("REJECTED");
    }

    public long countByUser(User user) {
        return recipeRepository.countByUser(user);
    }

    public long countApprovedByUser(User user) {
        return recipeRepository.countByUserAndStatus(user, "APPROVED");
    }

    public long countPendingByUser(User user) {
        return recipeRepository.countByUserAndStatus(user, "PENDING");
    }

    public List<Object[]> getCategoryDistribution() {
        return recipeRepository.countRecipesByCategory();
    }
}
