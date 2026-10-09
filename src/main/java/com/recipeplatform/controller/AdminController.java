package com.recipeplatform.controller;

import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import com.recipeplatform.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private SettingService settingService;

    @Autowired
    private ActivityService activityService;

    private User getSessionAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null && user.isAdmin()) {
            return user;
        }
        return null;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        // Stats cards values
        model.addAttribute("totalUsers", userService.countAllUsers());
        model.addAttribute("totalRecipes", recipeService.countTotalRecipes());
        model.addAttribute("pendingRecipes", recipeService.countPendingRecipes());
        model.addAttribute("approvedRecipes", recipeService.countApprovedRecipes());
        model.addAttribute("totalComments", commentService.countTotalComments());
        model.addAttribute("totalRatings", ratingService.countTotalRatings());

        // Recent items
        model.addAttribute("recentActivities", activityService.getRecentActivities());
        model.addAttribute("pendingList", recipeService.getAllRecipes().stream()
                .filter(r -> "PENDING".equalsIgnoreCase(r.getStatus()))
                .limit(5).toList());

        return "admin/dashboard";
    }

    // --- User Management ---
    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model) {
        if (getSessionAdmin(session) == null) {
            return "redirect:/login";
        }
        model.addAttribute("users", userService.getAllUsers());
        if (!model.containsAttribute("newUser")) {
            model.addAttribute("newUser", new User());
        }
        return "admin/manage-users";
    }

    @PostMapping("/users/create")
    public String createUser(@Valid @ModelAttribute("newUser") User user,
                             BindingResult bindingResult,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please provide valid user details.");
            return "redirect:/admin/users";
        }

        try {
            userService.saveUser(user);
            activityService.logActivity(admin, "Created user: " + user.getName() + " (" + user.getEmail() + ")");
            redirectAttributes.addFlashAttribute("successMessage", "User created successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error creating user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/update")
    public String updateUser(@RequestParam("id") Long id,
                             @RequestParam("name") String name,
                             @RequestParam("email") String email,
                             @RequestParam(value = "password", required = false) String password,
                             @RequestParam("role") String role,
                             @RequestParam("status") String status,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        try {
            User updated = new User();
            updated.setName(name);
            updated.setEmail(email);
            updated.setPassword(password);
            updated.setRole(role);
            updated.setStatus(status);

            userService.updateUser(id, updated);
            activityService.logActivity(admin, "Updated user ID: " + id + " (" + name + ")");
            redirectAttributes.addFlashAttribute("successMessage", "User updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        if (admin.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You cannot delete your own admin account.");
            return "redirect:/admin/users";
        }

        try {
            userService.deleteUser(id);
            activityService.logActivity(admin, "Deleted user with ID: " + id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    // --- Recipe Management ---
    @GetMapping("/recipes")
    public String manageRecipes(@RequestParam(value = "status", required = false) String filterStatus,
                                HttpSession session,
                                Model model) {
        if (getSessionAdmin(session) == null) {
            return "redirect:/login";
        }

        List<Recipe> recipes;
        if (filterStatus != null && !filterStatus.isBlank() && !"ALL".equalsIgnoreCase(filterStatus)) {
            recipes = recipeService.getAllRecipes().stream()
                    .filter(r -> r.getStatus().equalsIgnoreCase(filterStatus))
                    .toList();
            model.addAttribute("currentStatus", filterStatus.toUpperCase());
        } else {
            recipes = recipeService.getAllRecipes();
            model.addAttribute("currentStatus", "ALL");
        }

        model.addAttribute("recipes", recipes);
        return "admin/manage-recipes";
    }

    @PostMapping("/recipes/approve/{id}")
    public String approveRecipe(@PathVariable("id") Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        try {
            recipeService.approveRecipe(id, admin);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe approved successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/recipes";
    }

    @PostMapping("/recipes/reject/{id}")
    public String rejectRecipe(@PathVariable("id") Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        try {
            recipeService.rejectRecipe(id, admin);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe rejected successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/recipes";
    }

    @PostMapping("/recipes/delete/{id}")
    public String deleteRecipe(@PathVariable("id") Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        try {
            recipeService.deleteRecipe(id, admin);
            redirectAttributes.addFlashAttribute("successMessage", "Recipe deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/recipes";
    }

    // --- System Settings ---
    @GetMapping("/settings")
    public String systemSettings(HttpSession session, Model model) {
        if (getSessionAdmin(session) == null) {
            return "redirect:/login";
        }

        model.addAttribute("settings", settingService.getAllSettingsMap());
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String saveSettings(@RequestParam Map<String, String> params,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User admin = getSessionAdmin(session);
        if (admin == null) {
            return "redirect:/login";
        }

        try {
            if (params.containsKey("website_name")) {
                settingService.updateSetting("website_name", params.get("website_name").trim());
            }
            if (params.containsKey("allow_comments")) {
                settingService.updateSetting("allow_comments", params.get("allow_comments"));
            }
            if (params.containsKey("allow_ratings")) {
                settingService.updateSetting("allow_ratings", params.get("allow_ratings"));
            }
            if (params.containsKey("max_recipes_per_user")) {
                settingService.updateSetting("max_recipes_per_user", params.get("max_recipes_per_user"));
            }
            if (params.containsKey("maintenance_mode")) {
                settingService.updateSetting("maintenance_mode", params.get("maintenance_mode"));
            }

            activityService.logActivity(admin, "Updated system settings");
            redirectAttributes.addFlashAttribute("successMessage", "Settings updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating settings: " + e.getMessage());
        }
        return "redirect:/admin/settings";
    }

    // --- Statistics ---
    @GetMapping("/statistics")
    public String statistics(HttpSession session, Model model) {
        if (getSessionAdmin(session) == null) {
            return "redirect:/login";
        }

        long totalUsers = userService.countAllUsers();
        long totalRecipes = recipeService.countTotalRecipes();
        long pendingRecipes = recipeService.countPendingRecipes();
        long approvedRecipes = recipeService.countApprovedRecipes();
        long rejectedRecipes = recipeService.countRejectedRecipes();
        long totalComments = commentService.countTotalComments();
        long totalRatings = ratingService.countTotalRatings();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalRecipes", totalRecipes);
        model.addAttribute("pendingRecipes", pendingRecipes);
        model.addAttribute("approvedRecipes", approvedRecipes);
        model.addAttribute("rejectedRecipes", rejectedRecipes);
        model.addAttribute("totalComments", totalComments);
        model.addAttribute("totalRatings", totalRatings);

        // Category breakdown for chart
        List<Object[]> categoryStats = recipeService.getCategoryDistribution();
        model.addAttribute("categoryStats", categoryStats);

        return "admin/statistics";
    }

    // --- User Activity Monitoring ---
    @GetMapping("/activity")
    public String userActivity(HttpSession session, Model model) {
        if (getSessionAdmin(session) == null) {
            return "redirect:/login";
        }

        model.addAttribute("activities", activityService.getAllActivities());
        return "admin/activity";
    }
}
