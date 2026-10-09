package com.recipeplatform;

import com.recipeplatform.model.*;
import com.recipeplatform.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RecipePlatformApplicationTests {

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

    @Test
    void contextLoads() {
        assertNotNull(userService);
        assertNotNull(recipeService);
        assertNotNull(ratingService);
        assertNotNull(commentService);
        assertNotNull(settingService);
        assertNotNull(activityService);
    }

    @Test
    void testInitialDataLoaded() {
        // Verify default users seeded by DataLoader
        assertTrue(userService.countAllUsers() >= 4);

        User admin = userService.login("admin@recipe.com", "admin123");
        assertNotNull(admin);
        assertTrue(admin.isAdmin());

        User rahul = userService.login("rahul@example.com", "password123");
        assertNotNull(rahul);
        assertFalse(rahul.isAdmin());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void testRecipeWorkflow() {
        User rahul = userService.login("rahul@example.com", "password123");
        User admin = userService.login("admin@recipe.com", "admin123");

        // 1. Submit recipe -> status PENDING
        Recipe testRecipe = new Recipe(
                "Test Vegetable Soup",
                "Carrots, Beans, Salt, Pepper, Water",
                "Boil all ingredients together for 15 minutes.",
                "Dinner",
                10,
                15,
                null,
                rahul
        );
        Recipe created = recipeService.createRecipe(testRecipe, rahul);
        assertEquals("PENDING", created.getStatus());

        // 2. Admin approves recipe -> status APPROVED
        Recipe approved = recipeService.approveRecipe(created.getId(), admin);
        assertEquals("APPROVED", approved.getStatus());

        // 3. User rates recipe
        ratingService.rateRecipe(approved.getId(), rahul, 5);
        Recipe refreshed = recipeService.getRecipeById(approved.getId()).orElseThrow();
        assertEquals(5.0, refreshed.getAverageRating());

        // 4. User adds comment
        Comment comment = commentService.addComment(approved.getId(), rahul, "Very healthy soup!");
        assertNotNull(comment.getId());
        assertEquals("Very healthy soup!", comment.getComment());

        // 5. Admin rejects recipe -> status REJECTED
        Recipe rejected = recipeService.rejectRecipe(approved.getId(), admin);
        assertEquals("REJECTED", rejected.getStatus());

        // Clean up
        recipeService.deleteRecipe(rejected.getId(), admin);
    }

    @Test
    void testSettingsService() {
        assertEquals("Online Recipe Sharing Platform", settingService.getSetting("website_name", ""));
        assertTrue(settingService.isCommentsAllowed());
        assertTrue(settingService.isRatingsAllowed());
        assertFalse(settingService.isMaintenanceMode());
    }
}
