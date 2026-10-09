package com.recipeplatform.config;

import com.recipeplatform.model.*;
import com.recipeplatform.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private SettingRepository settingRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Override
    public void run(String... args) {
        // Initialize settings if empty
        if (settingRepository.count() == 0) {
            settingRepository.save(new Setting("website_name", "Online Recipe Sharing Platform"));
            settingRepository.save(new Setting("allow_comments", "Yes"));
            settingRepository.save(new Setting("allow_ratings", "Yes"));
            settingRepository.save(new Setting("max_recipes_per_user", "10"));
            settingRepository.save(new Setting("maintenance_mode", "No"));
        }

        // Initialize users and sample recipes if users table is empty
        if (userRepository.count() == 0) {
            // 1. Create Admin
            User admin = new User("Admin", "admin@recipe.com", "admin123", "ADMIN");
            userRepository.save(admin);

            // 2. Create Regular Users
            User rahul = new User("Rahul", "rahul@example.com", "password123", "USER");
            User aman = new User("Aman", "aman@example.com", "password123", "USER");
            User priya = new User("Priya", "priya@example.com", "password123", "USER");

            userRepository.save(rahul);
            userRepository.save(aman);
            userRepository.save(priya);

            // 3. Create Sample Recipes
            Recipe paneerButterMasala = new Recipe(
                    "Paneer Butter Masala",
                    "250g Paneer cubes\n3 Tomatoes pureed\n2 Onions finely chopped\n1 tbsp Ginger-garlic paste\n2 tbsp Butter & 1 tbsp Oil\n1/2 cup Fresh cream\n1 tsp Garam Masala\n1 tsp Kasuri methi\nSalt & red chilli powder to taste",
                    "1. Heat butter and oil in a pan. Sauté chopped onions until golden brown.\n2. Add ginger-garlic paste and sauté for 1 minute.\n3. Add tomato puree, salt, turmeric, and chilli powder. Cook until oil separates.\n4. Stir in fresh cream and garam masala, then add paneer cubes with 1/2 cup water.\n5. Simmer for 5 minutes. Crush kasuri methi on top and serve hot with naan or rice.",
                    "Dinner",
                    15,
                    25,
                    "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?auto=format&fit=crop&w=800&q=80",
                    rahul
            );
            paneerButterMasala.setStatus("APPROVED");
            paneerButterMasala.setCreatedAt(LocalDateTime.now().minusDays(3));
            recipeRepository.save(paneerButterMasala);

            Recipe vegBiryani = new Recipe(
                    "Veg Biryani",
                    "2 cups Basmati Rice (soaked for 30 mins)\n1 cup Diced mixed vegetables (carrots, beans, peas, potatoes)\n1 cup Fried onions (birista)\n1/2 cup Thick yogurt\nWhole spices: bay leaf, star anise, cardamom, cloves\n2 tbsp Biryani masala\n2 tbsp Ghee\nA pinch of saffron soaked in warm milk",
                    "1. Parboil basmati rice with whole spices and salt until 70% cooked. Drain and set aside.\n2. In a heavy-bottom pot, cook mixed vegetables with yogurt and biryani masala until tender.\n3. Layer parboiled rice over the cooked vegetable gravy.\n4. Top with fried onions, chopped coriander, mint leaves, ghee, and saffron milk.\n5. Cover tightly and dum cook on low flame for 20 minutes. Fluff gently before serving.",
                    "Lunch",
                    25,
                    35,
                    "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=800&q=80",
                    priya
            );
            vegBiryani.setStatus("APPROVED");
            vegBiryani.setCreatedAt(LocalDateTime.now().minusDays(2));
            recipeRepository.save(vegBiryani);

            Recipe creamyPasta = new Recipe(
                    "Pasta",
                    "250g Penne Pasta\n2 tbsp Olive oil\n3 cloves Garlic minced\n1 cup Heavy cream\n1/2 cup Grated Parmesan cheese\n1 tsp Mixed Italian herbs\n1/2 tsp Black pepper crushed\nSalt to taste",
                    "1. Boil penne pasta in salted water until al dente. Drain and reserve 1/2 cup pasta water.\n2. In a skillet, heat olive oil and sauté minced garlic until fragrant.\n3. Lower flame, pour in heavy cream and stir until warm.\n4. Stir in parmesan cheese, salt, black pepper, and Italian herbs.\n5. Toss pasta in the creamy sauce, adding reserved water if needed. Serve warm.",
                    "Dinner",
                    10,
                    15,
                    "https://images.unsplash.com/photo-1621996346565-e3d5d6281720?auto=format&fit=crop&w=800&q=80",
                    aman
            );
            creamyPasta.setStatus("APPROVED");
            creamyPasta.setCreatedAt(LocalDateTime.now().minusDays(2));
            recipeRepository.save(creamyPasta);

            Recipe chocolateCake = new Recipe(
                    "Chocolate Cake",
                    "1.5 cups All-purpose flour\n1 cup Granulated sugar\n1/2 cup Cocoa powder\n1 tsp Baking powder & 1/2 tsp Baking soda\n1/2 cup Vegetable oil\n1 cup Warm milk\n1 tsp Vanilla extract\n1/2 cup Dark chocolate chips",
                    "1. Preheat oven to 180°C (350°F) and grease an 8-inch round baking cake pan.\n2. Sift flour, cocoa powder, sugar, baking powder, and baking soda into a bowl.\n3. Whisk in warm milk, vegetable oil, and vanilla extract until smooth.\n4. Fold in chocolate chips and pour batter into the prepared pan.\n5. Bake for 30-35 minutes until a toothpick inserted into center comes out clean. Cool and frost.",
                    "Dessert",
                    20,
                    35,
                    "https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=800&q=80",
                    priya
            );
            chocolateCake.setStatus("APPROVED");
            chocolateCake.setCreatedAt(LocalDateTime.now().minusDays(1));
            recipeRepository.save(chocolateCake);

            Recipe masalaDosa = new Recipe(
                    "Masala Dosa",
                    "3 cups Fermented Dosa batter\n3 Boiled and mashed potatoes\n1 Onion sliced\n1 tsp Mustard seeds\n1 sprig Curry leaves\n1/2 tsp Turmeric powder\n2 tbsp Oil\nButter for spreading",
                    "1. Heat oil in a pan, splutter mustard seeds and add curry leaves and onions.\n2. Add turmeric, green chillies, and mashed potatoes with salt. Cook potato masala for 5 minutes.\n3. Heat a flat dosa tawa, pour a ladle of batter and spread into a thin round circle.\n4. Drizzle butter or oil around the edges and cook on medium flame until golden crisp.\n5. Place a scoop of potato masala in the center, fold, and serve with coconut chutney and sambar.",
                    "Breakfast",
                    20,
                    20,
                    "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=800&q=80",
                    rahul
            );
            // Intentionally set to PENDING so Admin can approve/reject during testing!
            masalaDosa.setStatus("PENDING");
            masalaDosa.setCreatedAt(LocalDateTime.now().minusHours(4));
            recipeRepository.save(masalaDosa);

            // 4. Sample Ratings
            ratingRepository.save(new Rating(paneerButterMasala, priya, 5));
            ratingRepository.save(new Rating(paneerButterMasala, aman, 4));
            ratingRepository.save(new Rating(vegBiryani, rahul, 5));
            ratingRepository.save(new Rating(creamyPasta, rahul, 4));
            ratingRepository.save(new Rating(chocolateCake, aman, 5));

            // 5. Sample Comments
            commentRepository.save(new Comment(paneerButterMasala, priya, "Turned out super creamy and restaurant-style! Loved the kasuri methi aroma."));
            commentRepository.save(new Comment(vegBiryani, aman, "The aroma while dum-cooking was incredible. Perfect weekend family lunch!"));
            commentRepository.save(new Comment(chocolateCake, rahul, "Soft, moist and rich chocolate flavor. My kids finished it in minutes!"));

            // 6. Sample Activities
            activityRepository.save(new Activity(admin, "Initialized platform configuration"));
            activityRepository.save(new Activity(rahul, "Registered on the platform"));
            activityRepository.save(new Activity(priya, "Registered on the platform"));
            activityRepository.save(new Activity(aman, "Registered on the platform"));
            activityRepository.save(new Activity(rahul, "Submitted a recipe: Paneer Butter Masala"));
            activityRepository.save(new Activity(admin, "Approved recipe: Paneer Butter Masala by Rahul"));
            activityRepository.save(new Activity(priya, "Submitted a recipe: Veg Biryani"));
            activityRepository.save(new Activity(admin, "Approved recipe: Veg Biryani by Priya"));
            activityRepository.save(new Activity(aman, "Submitted a recipe: Pasta"));
            activityRepository.save(new Activity(admin, "Approved recipe: Pasta by Aman"));
            activityRepository.save(new Activity(priya, "Submitted a recipe: Chocolate Cake"));
            activityRepository.save(new Activity(admin, "Approved recipe: Chocolate Cake by Priya"));
            activityRepository.save(new Activity(rahul, "Submitted a recipe: Masala Dosa"));
            activityRepository.save(new Activity(priya, "Added a comment on recipe: Paneer Butter Masala"));
            activityRepository.save(new Activity(aman, "Rated recipe: Paneer Butter Masala (4 stars)"));
        }

        // Seed additional food and seafood recipes if not already present
        if (recipeRepository.count() < 12) {
            seedAdditionalFoodAndSeafoodRecipes();
        }
    }

    private void seedAdditionalFoodAndSeafoodRecipes() {
        User rahul = userRepository.findByEmail("rahul@example.com").orElse(null);
        User aman = userRepository.findByEmail("aman@example.com").orElse(null);
        User priya = userRepository.findByEmail("priya@example.com").orElse(null);

        if (rahul == null || aman == null || priya == null) {
            return;
        }

        // 1. Goan Fish Curry
        Recipe fishCurry = new Recipe(
                "Goan Fish Curry",
                "500g Kingfish (Surmai) or Pomfret steaks\n1 cup Fresh grated coconut\n1 cup Thick coconut milk\n6 Dried Kashmiri red chillies (soaked)\n1 tbsp Coriander seeds & 1 tsp Cumin seeds\n1/2 tsp Turmeric powder\n1 small ball Tamarind soaked in warm water\n1 Onion finely chopped\n2 Green chillies slit\n1 sprig Fresh curry leaves\n2 tbsp Coconut oil\nSalt to taste",
                "1. Grind grated coconut, Kashmiri chillies, coriander seeds, cumin, turmeric, and tamarind pulp with water into a fine, smooth spice paste.\n2. Heat coconut oil in a pan. Sauté slit green chillies, chopped onions, and curry leaves until translucent.\n3. Add the ground Goan spice paste and sauté for 4 minutes until fragrant.\n4. Pour in coconut milk and 1/2 cup water. Bring curry to a gentle simmer on low heat.\n5. Gently slide in fish steaks and season with salt. Simmer for 6-8 minutes until fish is cooked and flaky.\n6. Serve hot with steamed rice.",
                "Seafood",
                15,
                20,
                "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?auto=format&fit=crop&w=800&q=80",
                aman
        );
        fishCurry.setStatus("APPROVED");
        fishCurry.setCreatedAt(LocalDateTime.now().minusDays(2));
        recipeRepository.save(fishCurry);
        ratingRepository.save(new Rating(fishCurry, priya, 5));
        ratingRepository.save(new Rating(fishCurry, rahul, 5));
        commentRepository.save(new Comment(fishCurry, priya, "Authentic coastal Goan flavor! The tangy tamarind and rich coconut gravy is extraordinary."));

        // 2. Garlic Butter Tiger Prawns
        Recipe prawns = new Recipe(
                "Garlic Butter Tiger Prawns",
                "400g Fresh Tiger Prawns, peeled and deveined\n4 tbsp Salted butter\n2 tbsp Extra virgin olive oil\n6 cloves Fresh garlic, minced\n1 tbsp Fresh lemon juice\n1 tsp Crushed red chilli flakes\n2 tbsp Fresh flat-leaf parsley, finely chopped\nSea salt and cracked black pepper to taste",
                "1. Pat prawns dry with paper towels and season with sea salt and black pepper.\n2. Heat olive oil and 2 tbsp butter in a large skillet over medium-high heat.\n3. Add prawns in a single layer and sear for 1.5 to 2 minutes per side until pink and curled.\n4. Lower heat, add minced garlic and chilli flakes. Sauté for 1 minute until garlic is golden.\n5. Stir in remaining 2 tbsp butter and fresh lemon juice to create a silky, glossy pan sauce.\n6. Garnish with chopped parsley and serve with warm crusty bread.",
                "Seafood",
                10,
                10,
                "https://images.unsplash.com/photo-1559742811-822873691df8?auto=format&fit=crop&w=800&q=80",
                priya
        );
        prawns.setStatus("APPROVED");
        prawns.setCreatedAt(LocalDateTime.now().minusDays(2));
        recipeRepository.save(prawns);
        ratingRepository.save(new Rating(prawns, rahul, 5));
        commentRepository.save(new Comment(prawns, rahul, "Restaurant quality prawns in under 15 minutes! The garlic butter sauce is heavenly."));

        // 3. Crispy Baja Fish Tacos
        Recipe fishTacos = new Recipe(
                "Crispy Baja Fish Tacos",
                "400g White fish fillets (Cod, Tilapia, or Snapper)\n8 Small corn or flour tortillas\n1 cup Flour + 1 tsp baking powder\n1 cup Chilled sparkling water\n2 cups Shredded purple & green cabbage slaw\n1/2 cup Sour cream + 2 tbsp mayonnaise + 1 lime juiced\n1 Avocado sliced & fresh cilantro\nOil for frying",
                "1. Whisk flour, baking powder, salt, cumin, and cold sparkling water together into a smooth batter.\n2. Cut fish into finger-sized strips.\n3. Mix sour cream, mayonnaise, lime juice, and salt for the lime crema.\n4. Deep fry battered fish in hot oil for 4 minutes until golden and crisp.\n5. Warm tortillas, assemble with crispy fish, shredded slaw, avocado slices, cilantro, and drizzle generously with lime crema.",
                "Seafood",
                20,
                15,
                "https://images.unsplash.com/photo-1512838243191-e81e88cc8c82?auto=format&fit=crop&w=800&q=80",
                rahul
        );
        fishTacos.setStatus("APPROVED");
        fishTacos.setCreatedAt(LocalDateTime.now().minusDays(1));
        recipeRepository.save(fishTacos);
        ratingRepository.save(new Rating(fishTacos, aman, 5));
        commentRepository.save(new Comment(fishTacos, aman, "The crunch on the battered fish paired with lime crema is unbeatable!"));

        // 4. Pan-Seared Salmon with Lemon & Asparagus
        Recipe salmon = new Recipe(
                "Pan-Seared Salmon with Lemon & Asparagus",
                "2 Fresh Salmon fillets (skin-on, 200g each)\n1 bunch Fresh asparagus, trimmed\n2 tbsp Olive oil & 2 tbsp Butter\n3 cloves Garlic, sliced\n1 Lemon (sliced into wheels)\n1 tsp Dried herbs (oregano, thyme)\nFlaky sea salt and cracked black pepper",
                "1. Season salmon fillets with sea salt, pepper, and herbs.\n2. Heat olive oil in a skillet over medium-high heat. Sear salmon skin-side down for 4 minutes until crispy.\n3. Flip salmon, add butter, garlic, and lemon wheels. Baste with melted butter for 3 minutes.\n4. Remove salmon. In the same skillet, sauté trimmed asparagus for 4 minutes until tender-crisp.\n5. Plate salmon over asparagus and spoon warm pan sauce on top.",
                "Seafood",
                10,
                15,
                "https://images.unsplash.com/photo-1467003909585-2f8a72700288?auto=format&fit=crop&w=800&q=80",
                priya
        );
        salmon.setStatus("APPROVED");
        salmon.setCreatedAt(LocalDateTime.now().minusDays(1));
        recipeRepository.save(salmon);
        ratingRepository.save(new Rating(salmon, rahul, 5));

        // 5. Crispy Crab Cakes
        Recipe crabCakes = new Recipe(
                "Crispy Crab Cakes with Remoulade",
                "450g Lump crab meat\n1/2 cup Panko breadcrumbs\n1 Egg beaten\n3 tbsp Mayonnaise + 1 tsp Dijon mustard\n1 tbsp Worcestershire sauce + 1 tsp Old Bay seasoning\n2 tbsp Fresh chives chopped\n2 tbsp Butter + 1 tbsp Olive oil",
                "1. Whisk egg, mayonnaise, mustard, Worcestershire sauce, Old Bay, and chives.\n2. Gently fold in lump crab meat and panko breadcrumbs.\n3. Shape into 6 patties and chill in refrigerator for 20 minutes.\n4. Pan-fry in butter and oil for 4-5 minutes per side until golden brown.\n5. Serve hot with lemon wedges and tangy tartar sauce.",
                "Seafood",
                20,
                10,
                "https://images.unsplash.com/photo-1551248429-40975aa4de74?auto=format&fit=crop&w=800&q=80",
                aman
        );
        crabCakes.setStatus("PENDING"); // Pending for admin moderation demo!
        crabCakes.setCreatedAt(LocalDateTime.now().minusHours(2));
        recipeRepository.save(crabCakes);

        // 6. Hyderabadi Chicken Dum Biryani
        Recipe chickenBiryani = new Recipe(
                "Hyderabadi Chicken Dum Biryani",
                "500g Chicken pieces\n2 cups Aged Basmati rice\n1 cup Thick curd / yogurt\n2 tbsp Ginger-garlic paste\n1 cup Fried onions (birista)\nWhole spices: Shahi jeera, cardamom, cloves, cinnamon\n1 tbsp Biryani masala powder\nFresh mint & coriander leaves\n3 tbsp Pure Desi Ghee\nSaffron soaked in 1/4 cup warm milk",
                "1. Marinate chicken with yogurt, ginger-garlic paste, spices, fried onions, and herbs for 1 hour.\n2. Boil soaked rice with whole spices until 70% cooked. Drain.\n3. Layer raw marinated chicken at the bottom of a heavy handi.\n4. Spread parboiled rice over chicken, drizzle ghee, saffron milk, and fried onions on top.\n5. Seal tightly with lid and cook on dum for 25 minutes. Rest 10 minutes before serving.",
                "Dinner",
                30,
                45,
                "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=800&q=80",
                rahul
        );
        chickenBiryani.setStatus("APPROVED");
        chickenBiryani.setCreatedAt(LocalDateTime.now().minusDays(1));
        recipeRepository.save(chickenBiryani);
        ratingRepository.save(new Rating(chickenBiryani, priya, 5));
        commentRepository.save(new Comment(chickenBiryani, priya, "The chicken was melt-in-the-mouth juicy and fragrant!"));

        // 7. Crispy Vegetable Samosa
        Recipe samosa = new Recipe(
                "Crispy Vegetable Samosa",
                "2 cups Maida (All-purpose flour)\n4 tbsp Ghee\n1 tsp Ajwain (carom seeds)\n4 Boiled potatoes crumbled\n1/2 cup Boiled green peas\n1 tsp Cumin, 1 tsp Coriander powder, 1/2 tsp Garam masala, 1 tsp Amchur\nOil for deep frying",
                "1. Knead a stiff dough with flour, ajwain, salt, ghee, and cold water. Rest 30 mins.\n2. Sauté cumin, ginger, chillies, peas, potatoes, and spices to make potato stuffing.\n3. Roll dough sheets, cut in halves, shape into cones and fill with potato masala.\n4. Seal edges with water.\n5. Deep fry on medium-low flame for 15-18 minutes until golden and flaky.",
                "Snacks",
                25,
                20,
                "https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=800&q=80",
                priya
        );
        samosa.setStatus("APPROVED");
        samosa.setCreatedAt(LocalDateTime.now().minusDays(1));
        recipeRepository.save(samosa);
        ratingRepository.save(new Rating(samosa, aman, 5));

        // 8. Kesar Mango Lassi
        Recipe lassi = new Recipe(
                "Kesar Mango Lassi",
                "2 cups Sweet Mango pulp\n2 cups Thick chilled yogurt (dahi)\n1/2 cup Cold milk\n3 tbsp Honey or sugar\n1/2 tsp Cardamom powder\nA few strands of saffron\nSliced pistachios for garnish\nIce cubes",
                "1. In a blender, combine mango pulp, cold yogurt, milk, sugar, and cardamom powder.\n2. Add ice cubes and blend for 2 minutes until rich, thick, and frothy.\n3. Pour into tall glasses.\n4. Garnish with saffron strands and slivered pistachios. Serve chilled.",
                "Beverage",
                10,
                0,
                "https://images.unsplash.com/photo-1527661591475-527312dd65f5?auto=format&fit=crop&w=800&q=80",
                aman
        );
        lassi.setStatus("APPROVED");
        lassi.setCreatedAt(LocalDateTime.now().minusDays(1));
        recipeRepository.save(lassi);
        ratingRepository.save(new Rating(lassi, rahul, 5));

        // Activity log
        activityRepository.save(new Activity(aman, "Submitted seafood recipe: Goan Fish Curry"));
        activityRepository.save(new Activity(priya, "Submitted seafood recipe: Garlic Butter Tiger Prawns"));
        activityRepository.save(new Activity(rahul, "Submitted seafood recipe: Crispy Baja Fish Tacos"));
        activityRepository.save(new Activity(priya, "Submitted seafood recipe: Pan-Seared Salmon with Lemon & Asparagus"));
        activityRepository.save(new Activity(aman, "Submitted seafood recipe: Crispy Crab Cakes with Remoulade"));
        activityRepository.save(new Activity(rahul, "Submitted a recipe: Hyderabadi Chicken Dum Biryani"));
        activityRepository.save(new Activity(priya, "Submitted a recipe: Crispy Vegetable Samosa"));
        activityRepository.save(new Activity(aman, "Submitted a recipe: Kesar Mango Lassi"));
    }
}
