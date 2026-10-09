package com.recipeplatform.controller;

import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import com.recipeplatform.service.CommentService;
import com.recipeplatform.service.RatingService;
import com.recipeplatform.service.RecipeService;
import com.recipeplatform.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class UserController {

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    private User getSessionUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    @GetMapping("/dashboard")
    public String userDashboard(HttpSession session, Model model) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        // Fetch fresh user data if needed
        User user = userService.getUserById(currentUser.getId()).orElse(currentUser);

        long totalUserRecipes = recipeService.countByUser(user);
        long approvedCount = recipeService.countApprovedByUser(user);
        long pendingCount = recipeService.countPendingByUser(user);
        List<Recipe> userRecipes = recipeService.getRecipesByUser(user);

        model.addAttribute("user", user);
        model.addAttribute("totalRecipes", totalUserRecipes);
        model.addAttribute("approvedRecipesCount", approvedCount);
        model.addAttribute("pendingRecipesCount", pendingCount);
        model.addAttribute("recentRecipes", userRecipes.stream().limit(5).toList());

        return "user/dashboard";
    }

    @GetMapping("/share-recipe")
    public String showShareRecipeForm(HttpSession session, Model model) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (!model.containsAttribute("recipe")) {
            model.addAttribute("recipe", new Recipe());
        }
        return "user/share-recipe";
    }

    @PostMapping("/share-recipe")
    public String processShareRecipe(@Valid @ModelAttribute("recipe") Recipe recipe,
                                     BindingResult bindingResult,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.recipe", bindingResult);
            redirectAttributes.addFlashAttribute("recipe", recipe);
            return "redirect:/share-recipe";
        }

        try {
            recipeService.createRecipe(recipe, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Recipe submitted successfully. Waiting for admin approval.");
            return "redirect:/my-recipes";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("recipe", recipe);
            return "redirect:/share-recipe";
        }
    }

    @GetMapping("/my-recipes")
    public String myRecipes(HttpSession session, Model model) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<Recipe> recipes = recipeService.getRecipesByUser(currentUser);
        model.addAttribute("recipes", recipes);
        return "user/my-recipes";
    }

    @GetMapping("/recipes/edit/{id}")
    public String showEditRecipeForm(@PathVariable("id") Long id,
                                     HttpSession session,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        var optionalRecipe = recipeService.getRecipeById(id);
        if (optionalRecipe.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Recipe not found.");
            return "redirect:/my-recipes";
        }

        Recipe recipe = optionalRecipe.get();
        if (!recipe.getUser().getId().equals(currentUser.getId()) && !currentUser.isAdmin()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only edit your own recipes.");
            return "redirect:/my-recipes";
        }

        if (!model.containsAttribute("recipe")) {
            model.addAttribute("recipe", recipe);
        }
        return "user/edit-recipe";
    }

    @PostMapping("/recipes/edit/{id}")
    public String processEditRecipe(@PathVariable("id") Long id,
                                    @Valid @ModelAttribute("recipe") Recipe updatedRecipe,
                                    BindingResult bindingResult,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.recipe", bindingResult);
            redirectAttributes.addFlashAttribute("recipe", updatedRecipe);
            return "redirect:/recipes/edit/" + id;
        }

        try {
            recipeService.updateRecipe(id, updatedRecipe, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe updated successfully. Waiting for admin approval.");
            return "redirect:/my-recipes";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/recipes/edit/" + id;
        }
    }

    @PostMapping("/recipes/delete/{id}")
    public String deleteRecipe(@PathVariable("id") Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            recipeService.deleteRecipe(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/my-recipes";
    }

    @PostMapping("/recipes/rate")
    public String rateRecipe(@RequestParam("recipeId") Long recipeId,
                             @RequestParam("rating") int rating,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            ratingService.rateRecipe(recipeId, currentUser, rating);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your rating has been submitted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/recipes/view/" + recipeId;
    }

    @PostMapping("/recipes/comment")
    public String addComment(@RequestParam("recipeId") Long recipeId,
                             @RequestParam("comment") String commentText,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            commentService.addComment(recipeId, currentUser, commentText);
            redirectAttributes.addFlashAttribute("successMessage", "Comment added successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/recipes/view/" + recipeId;
    }

    @PostMapping("/recipes/comments/delete/{commentId}")
    public String deleteComment(@PathVariable("commentId") Long commentId,
                                @RequestParam("recipeId") Long recipeId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            commentService.deleteComment(commentId, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Comment deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/recipes/view/" + recipeId;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User currentUser = getSessionUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }
        User user = userService.getUserById(currentUser.getId()).orElse(currentUser);
        model.addAttribute("user", user);
        model.addAttribute("totalRecipes", recipeService.countByUser(user));
        return "user/profile";
    }
}
