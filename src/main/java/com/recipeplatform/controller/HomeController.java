package com.recipeplatform.controller;

import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import com.recipeplatform.service.CommentService;
import com.recipeplatform.service.RatingService;
import com.recipeplatform.service.RecipeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private CommentService commentService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        List<Recipe> approvedRecipes = recipeService.getApprovedRecipes();
        // Take top 6 recipes for home page display
        List<Recipe> featuredRecipes = approvedRecipes.stream().limit(6).toList();
        model.addAttribute("recipes", featuredRecipes);
        model.addAttribute("totalApprovedCount", approvedRecipes.size());
        return "index";
    }

    @GetMapping("/discover")
    public String discover(@RequestParam(value = "search", required = false) String search,
                           @RequestParam(value = "category", required = false) String category,
                           Model model) {
        List<Recipe> recipes;
        if (search != null && !search.trim().isEmpty()) {
            recipes = recipeService.searchApprovedRecipes(search.trim());
            model.addAttribute("searchKeyword", search.trim());
        } else if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category)) {
            recipes = recipeService.filterByCategory(category.trim());
            model.addAttribute("selectedCategory", category.trim());
        } else {
            recipes = recipeService.getApprovedRecipes();
        }

        model.addAttribute("recipes", recipes);
        return "discover";
    }

    @GetMapping("/recipes/view/{id}")
    public String viewRecipeDetails(@PathVariable("id") Long id,
                                    HttpSession session,
                                    Model model) {
        Optional<Recipe> optionalRecipe = recipeService.getRecipeById(id);
        if (optionalRecipe.isEmpty()) {
            model.addAttribute("errorMessage", "Recipe not found.");
            return "redirect:/discover";
        }

        Recipe recipe = optionalRecipe.get();
        User currentUser = (User) session.getAttribute("loggedInUser");

        // If recipe is not approved, only author or admin can view it
        if (!"APPROVED".equalsIgnoreCase(recipe.getStatus())) {
            if (currentUser == null || (!currentUser.isAdmin() && !recipe.getUser().getId().equals(currentUser.getId()))) {
                model.addAttribute("errorMessage", "This recipe is awaiting admin approval.");
                return "redirect:/discover";
            }
        }

        model.addAttribute("recipe", recipe);
        model.addAttribute("comments", commentService.getCommentsForRecipe(recipe));

        // If user logged in, check if they already rated
        if (currentUser != null) {
            ratingService.getUserRatingForRecipe(recipe, currentUser)
                    .ifPresent(r -> model.addAttribute("userRating", r.getRating()));
        }

        return "recipe-details";
    }

    @GetMapping("/maintenance")
    public String maintenance() {
        return "error/maintenance";
    }
}
