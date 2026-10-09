-- ========================================================
-- ONLINE RECIPE SHARING PLATFORM - DATABASE SETUP SCRIPT
-- Database: MySQL
-- ========================================================

CREATE DATABASE IF NOT EXISTS recipe_db;
USE recipe_db;

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. RECIPES TABLE
CREATE TABLE IF NOT EXISTS recipes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    ingredients TEXT NOT NULL,
    instructions TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    preparation_time INT NOT NULL,
    cooking_time INT NOT NULL,
    image VARCHAR(500),
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. RATINGS TABLE
CREATE TABLE IF NOT EXISTS ratings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipe_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_recipe_rating (recipe_id, user_id)
);

-- 4. COMMENTS TABLE
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipe_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    comment TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. SETTINGS TABLE
CREATE TABLE IF NOT EXISTS settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_name VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255) NOT NULL
);

-- 6. ACTIVITIES TABLE
CREATE TABLE IF NOT EXISTS activities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    user_name VARCHAR(100),
    activity VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- ========================================================
-- INITIAL SAMPLE DATA INSERTION
-- ========================================================

-- Settings
INSERT INTO settings (setting_name, setting_value) VALUES
('website_name', 'Online Recipe Sharing Platform'),
('allow_comments', 'Yes'),
('allow_ratings', 'Yes'),
('max_recipes_per_user', '10'),
('maintenance_mode', 'No')
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);

-- Users
INSERT INTO users (id, name, email, password, role, status, created_at) VALUES
(1, 'Admin', 'admin@recipe.com', 'admin123', 'ADMIN', 'ACTIVE', NOW()),
(2, 'Rahul', 'rahul@example.com', 'password123', 'USER', 'ACTIVE', NOW()),
(3, 'Aman', 'aman@example.com', 'password123', 'USER', 'ACTIVE', NOW()),
(4, 'Priya', 'priya@example.com', 'password123', 'USER', 'ACTIVE', NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Recipes
INSERT INTO recipes (id, title, ingredients, instructions, category, preparation_time, cooking_time, image, user_id, status, created_at) VALUES
(1, 'Paneer Butter Masala', 
'250g Paneer cubes\n3 Tomatoes pureed\n2 Onions finely chopped\n1 tbsp Ginger-garlic paste\n2 tbsp Butter & 1 tbsp Oil\n1/2 cup Fresh cream\n1 tsp Garam Masala\n1 tsp Kasuri methi\nSalt & red chilli powder to taste',
'1. Heat butter and oil in a pan. Sauté chopped onions until golden brown.\n2. Add ginger-garlic paste and sauté for 1 minute.\n3. Add tomato puree, salt, turmeric, and chilli powder. Cook until oil separates.\n4. Stir in fresh cream and garam masala, then add paneer cubes with 1/2 cup water.\n5. Simmer for 5 minutes. Crush kasuri methi on top and serve hot with naan or rice.',
'Dinner', 15, 25, 'https://images.unsplash.com/photo-1631452180519-c014fe946bc7?auto=format&fit=crop&w=800&q=80', 2, 'APPROVED', NOW() - INTERVAL 3 DAY),

(2, 'Veg Biryani',
'2 cups Basmati Rice (soaked for 30 mins)\n1 cup Diced mixed vegetables\n1 cup Fried onions (birista)\n1/2 cup Thick yogurt\nWhole spices\n2 tbsp Biryani masala\n2 tbsp Ghee\nSaffron warm milk',
'1. Parboil basmati rice with whole spices until 70% cooked. Drain.\n2. In a heavy pot, cook vegetables with yogurt and biryani masala.\n3. Layer parboiled rice over the cooked vegetable gravy.\n4. Top with fried onions, chopped mint, ghee, and saffron milk.\n5. Dum cook on low flame for 20 minutes.',
'Lunch', 25, 35, 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=800&q=80', 4, 'APPROVED', NOW() - INTERVAL 2 DAY),

(3, 'Pasta',
'250g Penne Pasta\n2 tbsp Olive oil\n3 cloves Garlic minced\n1 cup Heavy cream\n1/2 cup Grated Parmesan cheese\n1 tsp Mixed Italian herbs\nSalt & black pepper',
'1. Boil penne pasta in salted water until al dente.\n2. In a pan, heat olive oil and sauté minced garlic.\n3. Lower heat, pour in heavy cream and stir until warm.\n4. Add parmesan, salt, pepper, and herbs.\n5. Toss pasta in sauce and serve warm.',
'Dinner', 10, 15, 'https://images.unsplash.com/photo-1621996346565-e3d5d6281720?auto=format&fit=crop&w=800&q=80', 3, 'APPROVED', NOW() - INTERVAL 2 DAY),

(4, 'Chocolate Cake',
'1.5 cups Flour\n1 cup Sugar\n1/2 cup Cocoa powder\n1 tsp Baking powder\n1/2 cup Oil\n1 cup Milk\n1 tsp Vanilla\n1/2 cup Chocolate chips',
'1. Preheat oven to 180°C (350°F).\n2. Sift dry ingredients into a large bowl.\n3. Whisk in milk, oil, and vanilla until smooth.\n4. Fold in chocolate chips and pour into baking pan.\n5. Bake for 30-35 minutes until toothpick comes out clean.',
'Dessert', 20, 35, 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=800&q=80', 4, 'APPROVED', NOW() - INTERVAL 1 DAY),

(5, 'Masala Dosa',
'3 cups Fermented Dosa batter\n3 Boiled potatoes\n1 Onion sliced\n1 tsp Mustard seeds\nCurry leaves\nTurmeric & salt\nButter/oil',
'1. Temper mustard seeds and curry leaves, sauté onions.\n2. Add turmeric and mashed potatoes to make potato bhaji.\n3. Spread dosa batter thinly on hot tawa.\n4. Drizzle butter/oil until crisp and golden.\n5. Fill with potato masala, fold, and serve with chutney.',
'Breakfast', 20, 20, 'https://images.unsplash.com/photo-1668236543090-82eba5ee5976?auto=format&fit=crop&w=800&q=80', 2, 'PENDING', NOW() - INTERVAL 4 HOUR),

(6, 'Goan Fish Curry',
'500g Kingfish or Pomfret\n1 cup Fresh grated coconut\n1 cup Coconut milk\n6 Kashmiri chillies\n1 tbsp Coriander seeds\n1 small Tamarind ball\n1 Onion chopped\nCurry leaves & coconut oil',
'1. Grind coconut, chillies, coriander, tamarind, and turmeric into a fine paste.\n2. Sauté onions and curry leaves in coconut oil.\n3. Add paste and fry for 4 minutes.\n4. Pour coconut milk and simmer.\n5. Gently add fish steaks and simmer for 6-8 minutes until tender. Serve with rice.',
'Seafood', 15, 20, 'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?auto=format&fit=crop&w=800&q=80', 3, 'APPROVED', NOW() - INTERVAL 2 DAY),

(7, 'Garlic Butter Tiger Prawns',
'400g Tiger Prawns\n4 tbsp Salted butter\n2 tbsp Olive oil\n6 cloves Garlic minced\n1 tbsp Lemon juice\n1 tsp Chilli flakes\nFresh parsley',
'1. Sear seasoned prawns in olive oil and butter for 2 mins per side.\n2. Add garlic and chilli flakes and sauté for 1 min.\n3. Stir in remaining butter and lemon juice.\n4. Garnish with parsley and serve warm.',
'Seafood', 10, 10, 'https://images.unsplash.com/photo-1559742811-822873691df8?auto=format&fit=crop&w=800&q=80', 4, 'APPROVED', NOW() - INTERVAL 2 DAY),

(8, 'Crispy Baja Fish Tacos',
'400g White fish fillets\n8 Tortillas\n1 cup Flour\n1 cup Sparkling water\nCabbage slaw\nSour cream & lime crema\nAvocado slices',
'1. Whisk flour, spices, and sparkling water into batter.\n2. Dip fish and deep fry for 4 mins until crisp.\n3. Warm tortillas.\n4. Assemble with crispy fish, slaw, avocado, and lime crema.',
'Seafood', 20, 15, 'https://images.unsplash.com/photo-1512838243191-e81e88cc8c82?auto=format&fit=crop&w=800&q=80', 2, 'APPROVED', NOW() - INTERVAL 1 DAY),

(9, 'Pan-Seared Salmon with Lemon & Asparagus',
'2 Salmon fillets\n1 bunch Asparagus\n2 tbsp Olive oil & butter\n3 cloves Garlic\n1 Lemon sliced\nHerbs & sea salt',
'1. Sear salmon skin-side down for 4 mins until crispy.\n2. Flip and baste with butter, garlic, and lemon.\n3. Sauté asparagus in same pan for 4 mins.\n4. Serve salmon over tender asparagus.',
'Seafood', 10, 15, 'https://images.unsplash.com/photo-1467003909585-2f8a72700288?auto=format&fit=crop&w=800&q=80', 4, 'APPROVED', NOW() - INTERVAL 1 DAY),

(10, 'Crispy Crab Cakes with Remoulade',
'450g Lump crab meat\n1/2 cup Panko breadcrumbs\n1 Egg\n3 tbsp Mayonnaise\nDijon mustard & Old Bay seasoning\nChives & butter',
'1. Mix egg, mayo, seasonings, crab, and panko.\n2. Shape into patties and chill 20 mins.\n3. Pan fry in butter for 4 mins each side.\n4. Serve hot with tartar sauce.',
'Seafood', 20, 10, 'https://images.unsplash.com/photo-1551248429-40975aa4de74?auto=format&fit=crop&w=800&q=80', 3, 'PENDING', NOW() - INTERVAL 2 HOUR),

(11, 'Hyderabadi Chicken Dum Biryani',
'500g Chicken pieces\n2 cups Basmati rice\n1 cup Curd\n2 tbsp Ginger-garlic paste\nFried onions\nBiryani spices\nGhee & saffron milk',
'1. Marinate chicken with spices, yogurt, and onions.\n2. Parboil rice until 70% cooked.\n3. Layer chicken and rice in handi, top with ghee and saffron.\n4. Dum cook tightly for 25 minutes.',
'Dinner', 30, 45, 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?auto=format&fit=crop&w=800&q=80', 2, 'APPROVED', NOW() - INTERVAL 1 DAY),

(12, 'Crispy Vegetable Samosa',
'2 cups Maida\n4 tbsp Ghee\nAjwain\n4 Boiled potatoes\nGreen peas\nCumin & spices\nOil for frying',
'1. Knead stiff ajwain dough.\n2. Prepare spicy potato peas stuffing.\n3. Roll, shape into cones, fill, and seal.\n4. Fry on medium heat until golden and crispy.',
'Snacks', 25, 20, 'https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=800&q=80', 4, 'APPROVED', NOW() - INTERVAL 1 DAY),

(13, 'Kesar Mango Lassi',
'2 cups Mango pulp\n2 cups Yogurt\n1/2 cup Cold milk\n3 tbsp Honey/sugar\nCardamom powder & saffron\nPistachios',
'1. Blend mango pulp, yogurt, milk, sugar, and cardamom with ice.\n2. Pour into tall glasses.\n3. Garnish with saffron and pistachios.',
'Beverage', 10, 0, 'https://images.unsplash.com/photo-1527661591475-527312dd65f5?auto=format&fit=crop&w=800&q=80', 3, 'APPROVED', NOW() - INTERVAL 1 DAY)
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- Ratings
INSERT INTO ratings (recipe_id, user_id, rating, created_at) VALUES
(1, 4, 5, NOW()),
(1, 3, 4, NOW()),
(2, 2, 5, NOW()),
(3, 2, 4, NOW()),
(4, 3, 5, NOW()),
(6, 4, 5, NOW()),
(6, 2, 5, NOW()),
(7, 2, 5, NOW()),
(8, 3, 5, NOW()),
(9, 2, 5, NOW()),
(11, 4, 5, NOW()),
(12, 3, 5, NOW()),
(13, 2, 5, NOW())
ON DUPLICATE KEY UPDATE rating = VALUES(rating);

-- Comments
INSERT INTO comments (recipe_id, user_id, comment, created_at) VALUES
(1, 4, 'Turned out super creamy and restaurant-style! Loved the kasuri methi aroma.', NOW()),
(2, 3, 'The aroma while dum-cooking was incredible. Perfect weekend family lunch!', NOW()),
(3, 2, 'Creamy and rich. Added some sautéed mushrooms and it was perfection.', NOW()),
(4, 3, 'Soft, moist and rich chocolate flavor. My kids finished it in minutes!', NOW()),
(6, 4, 'Authentic coastal Goan flavor! The tangy tamarind and rich coconut gravy is extraordinary.', NOW()),
(7, 2, 'Restaurant quality prawns in under 15 minutes! The garlic butter sauce is heavenly.', NOW()),
(8, 3, 'The crunch on the battered fish paired with lime crema is unbeatable!', NOW()),
(11, 4, 'The chicken was melt-in-the-mouth juicy and fragrant!', NOW());

-- Activities
INSERT INTO activities (user_id, user_name, activity, created_at) VALUES
(1, 'Admin', 'Initialized platform configuration', NOW() - INTERVAL 4 DAY),
(2, 'Rahul', 'Registered on the platform', NOW() - INTERVAL 3 DAY),
(4, 'Priya', 'Registered on the platform', NOW() - INTERVAL 3 DAY),
(3, 'Aman', 'Registered on the platform', NOW() - INTERVAL 2 DAY),
(2, 'Rahul', 'Submitted a recipe: Paneer Butter Masala', NOW() - INTERVAL 3 DAY),
(1, 'Admin', 'Approved recipe: Paneer Butter Masala by Rahul', NOW() - INTERVAL 3 DAY),
(4, 'Priya', 'Submitted a recipe: Veg Biryani', NOW() - INTERVAL 2 DAY),
(1, 'Admin', 'Approved recipe: Veg Biryani by Priya', NOW() - INTERVAL 2 DAY),
(3, 'Aman', 'Submitted a recipe: Pasta', NOW() - INTERVAL 2 DAY),
(1, 'Admin', 'Approved recipe: Pasta by Aman', NOW() - INTERVAL 2 DAY),
(4, 'Priya', 'Submitted a recipe: Chocolate Cake', NOW() - INTERVAL 1 DAY),
(1, 'Admin', 'Approved recipe: Chocolate Cake by Priya', NOW() - INTERVAL 1 DAY),
(2, 'Rahul', 'Submitted a recipe: Masala Dosa', NOW() - INTERVAL 4 HOUR),
(4, 'Priya', 'Added a comment on recipe: Paneer Butter Masala', NOW() - INTERVAL 1 DAY),
(3, 'Aman', 'Rated recipe: Paneer Butter Masala (4 stars)', NOW() - INTERVAL 1 DAY);
