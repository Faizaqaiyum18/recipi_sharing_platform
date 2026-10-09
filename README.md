# Online Recipe Sharing Platform

A clean, complete, and easy-to-understand **college-level Java web project** built using **Java 17/18, Spring Boot, Spring Data JPA, Thymeleaf, MySQL, and Bootstrap 5**.

---

## 1. Project Objective

The objective of the **Online Recipe Sharing Platform** is to provide an interactive, user-friendly space where food enthusiasts can discover, create, manage, rate, and comment on culinary recipes. The system incorporates two distinct roles:
1. **Regular User**: Can register/log in, view approved recipes, search by title or category, submit new recipes (which undergo admin moderation), edit and delete their own recipes, rate recipes (1-5 stars), and post comments.
2. **Administrator**: Can moderate submitted recipes (Approve/Reject/Delete), manage user accounts (create, edit, deactivate, delete), configure system settings, view visual statistics/charts, and monitor audit activity logs.

The architecture strictly follows clean, college-level Object-Oriented Programming (OOP) and Model-View-Controller (MVC) standards without unnecessary microservices or over-engineering.

---

## 2. Technology Stack

- **Backend Programming Language**: Java (JDK 17 / JDK 18)
- **Web Framework**: Spring Boot 3.2.x
  - Controller Layer (`@Controller`)
  - Service Layer (`@Service`)
  - Repository Layer (`@Repository` with Spring Data JPA)
  - Entity/Model Layer (`@Entity` with Jakarta Persistence)
- **Database**: 
  - **MySQL** (Full production SQL schema and scripts provided in `database_setup.sql`)
  - **H2 Persistent Database Engine** (Included for zero-setup offline viva demonstrations)
- **Frontend / UI**:
  - **HTML5 & Thymeleaf** server-side template engine
  - **Bootstrap 5.3** & Bootstrap Icons
  - **Custom CSS** (`style.css` with warm culinary themes)
  - **Chart.js** (For simple visual admin statistics graphs)
- **Build Tool**: Apache Maven

---

## 3. Project Directory Structure

```text
recipe-sharing-platform/
│── pom.xml                                    # Maven dependencies and configuration
│── database_setup.sql                         # MySQL database creation & seed script
│── run.bat                                    # One-click Windows launch script
│── README.md                                  # Complete project documentation & viva guide
│
├── src/
│   ├── main/
│   │   ├── java/com/recipeplatform/
│   │   │   ├── RecipePlatformApplication.java # Spring Boot main entry point
│   │   │   │
│   │   │   ├── model/                         # Entity classes (Jakarta Persistence)
│   │   │   │   ├── User.java                  # User details, roles (ADMIN/USER), status
│   │   │   │   ├── Recipe.java                # Recipe details, categories, timings, status
│   │   │   │   ├── Rating.java                # 1 to 5 star ratings linked to recipe & user
│   │   │   │   ├── Comment.java               # Comments linked to recipe & user
│   │   │   │   ├── Setting.java               # Key-value platform configurations
│   │   │   │   └── Activity.java              # User activity audit log
│   │   │   │
│   │   │   ├── repository/                    # Spring Data JPA Repositories
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── RecipeRepository.java
│   │   │   │   ├── RatingRepository.java
│   │   │   │   ├── CommentRepository.java
│   │   │   │   ├── SettingRepository.java
│   │   │   │   └── ActivityRepository.java
│   │   │   │
│   │   │   ├── service/                       # Business Logic Layer
│   │   │   │   ├── UserService.java
│   │   │   │   ├── RecipeService.java
│   │   │   │   ├── RatingService.java
│   │   │   │   ├── CommentService.java
│   │   │   │   ├── SettingService.java
│   │   │   │   └── ActivityService.java
│   │   │   │
│   │   │   ├── controller/                    # Spring MVC Controllers
│   │   │   │   ├── AuthController.java        # Login, Register, Logout
│   │   │   │   ├── HomeController.java        # Home, Discover, Recipe Details
│   │   │   │   ├── UserController.java        # User Dashboard, Share, Edit, My Recipes
│   │   │   │   └── AdminController.java       # Admin Dashboard, Moderation, Users, Stats
│   │   │   │
│   │   │   └── config/                        # Interceptors & Data Seeder
│   │   │       ├── AuthInterceptor.java       # Session-based login & role guards
│   │   │       ├── WebMvcConfig.java          # Interceptor registration
│   │   │       ├── GlobalControllerAdvice.java# Global model attributes for Thymeleaf
│   │   │       └── DataLoader.java            # Automatic sample data loader on startup
│   │   │
│   │   └── resources/
│   │       ├── application.properties         # Persistent zero-config database settings
│   │       ├── application-mysql.properties   # Direct MySQL server connection settings
│   │       ├── static/
│   │       │   └── css/style.css              # Custom responsive stylesheet
│   │       └── templates/                     # Thymeleaf HTML views
│   │           ├── index.html                 # Homepage with hero & featured recipes
│   │           ├── login.html                 # Login page with demo credentials helper
│   │           ├── register.html              # Registration form with validations
│   │           ├── discover.html              # Recipe discovery & search page
│   │           ├── recipe-details.html        # Detailed recipe view with ratings & comments
│   │           ├── fragments/                 # Reusable header, navbar & footer
│   │           ├── user/                      # User dashboard & recipe forms
│   │           ├── admin/                     # Admin moderation & analytics pages
│   │           └── error/                     # Maintenance mode & error views
│   │
│   └── test/java/com/recipeplatform/
│       └── RecipePlatformApplicationTests.java # JUnit automated integration test suite
```

---

## 4. Database Design (MySQL)

### Tables & Relationships:
1. **`users`**:
   - `id` (BIGINT, Primary Key, Auto Increment)
   - `name` (VARCHAR)
   - `email` (VARCHAR, Unique)
   - `password` (VARCHAR)
   - `role` (VARCHAR: `ADMIN` or `USER`)
   - `status` (VARCHAR: `ACTIVE` or `INACTIVE`)
   - `created_at` (TIMESTAMP)

2. **`recipes`**:
   - `id` (BIGINT, Primary Key, Auto Increment)
   - `title` (VARCHAR)
   - `ingredients` (TEXT)
   - `instructions` (TEXT)
   - `category` (VARCHAR: Breakfast, Lunch, Dinner, Dessert, Beverage, Snacks)
   - `preparation_time` (INT in minutes)
   - `cooking_time` (INT in minutes)
   - `image` (VARCHAR URL)
   - `user_id` (BIGINT, Foreign Key referencing `users(id)`)
   - `status` (VARCHAR: `PENDING`, `APPROVED`, `REJECTED`)
   - `created_at` (TIMESTAMP)

3. **`ratings`**:
   - `id` (BIGINT, Primary Key, Auto Increment)
   - `recipe_id` (BIGINT, Foreign Key referencing `recipes(id)`)
   - `user_id` (BIGINT, Foreign Key referencing `users(id)`)
   - `rating` (INT: 1 to 5)
   - `created_at` (TIMESTAMP)

4. **`comments`**:
   - `id` (BIGINT, Primary Key, Auto Increment)
   - `recipe_id` (BIGINT, Foreign Key referencing `recipes(id)`)
   - `user_id` (BIGINT, Foreign Key referencing `users(id)`)
   - `comment` (TEXT)
   - `created_at` (TIMESTAMP)

5. **`settings`**:
   - `id` (BIGINT, Primary Key, Auto Increment)
   - `setting_name` (VARCHAR Unique: `website_name`, `allow_comments`, `allow_ratings`, `max_recipes_per_user`, `maintenance_mode`)
   - `setting_value` (VARCHAR)

6. **`activities`**:
   - `id` (BIGINT, Primary Key, Auto Increment)
   - `user_id` (BIGINT, Foreign Key referencing `users(id)`)
   - `user_name` (VARCHAR)
   - `activity` (VARCHAR description)
   - `created_at` (TIMESTAMP)

---

## 5. Setting up MySQL (Optional)

If running directly on a MySQL server (e.g. XAMPP, MySQL Workbench, or Command Line):
1. Open MySQL command line or phpMyAdmin.
2. Run the provided script:
   ```sql
   SOURCE database_setup.sql;
   ```
   *Or copy and paste the contents of `database_setup.sql` into your SQL client.*
3. Ensure your MySQL credentials match `application-mysql.properties` (`root`/`root` or change password in file).
4. Run the application with the MySQL profile:
   ```powershell
   java -jar target/recipe-sharing-platform-1.0.0.jar --spring.profiles.active=mysql
   ```

> **Note for Viva/Demo**: The application is pre-configured with a persistent database in `application.properties` that automatically initializes the schema and seeds all sample data on first run. It runs out of the box without requiring MySQL to be active.

---

## 6. How to Run the Application

### Option 1: Double-Click Batch File (Windows)
Double-click `run.bat` located inside the project folder.

### Option 2: Command Line (Java Executable JAR)
```powershell
java -jar target/recipe-sharing-platform-1.0.0.jar
```

### Option 3: Using Maven
```powershell
..\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run
```

Once started, open your web browser and navigate to:
**`http://localhost:8080`**

To access the built-in database console:
**`http://localhost:8080/h2-console`** (JDBC URL: `jdbc:h2:file:./data/recipe_db`, User: `sa`, Password: empty)

---

## 7. Sample Accounts for Demonstration

| Account Type | Name | Email | Password | Allowed Capabilities |
| :--- | :--- | :--- | :--- | :--- |
| **Administrator** | Admin | `admin@recipe.com` | `admin123` | Full access: recipe moderation, user management, statistics, audit logs, system settings |
| **Regular User** | Rahul | `rahul@example.com` | `password123` | Submit recipes, view own recipes, rate & comment |
| **Regular User** | Aman | `aman@example.com` | `password123` | Submit recipes, rate & comment |
| **Regular User** | Priya | `priya@example.com` | `password123` | Submit recipes, rate & comment |

### Preloaded Sample Recipes:
- **Paneer Butter Masala** (Dinner, Approved, 4.5 Stars)
- **Veg Biryani** (Lunch, Approved, 5.0 Stars)
- **Pasta** (Dinner, Approved, 4.0 Stars)
- **Chocolate Cake** (Dessert, Approved, 5.0 Stars)
- **Masala Dosa** (Breakfast, **PENDING**) &larr; *Ready for Admin to test Approve/Reject actions!*

---

## 8. College Viva / Oral Examination Guide

### Q1: What architecture pattern does this project follow?
**Answer**: It follows the **Model-View-Controller (MVC)** architectural pattern combined with a clean 3-tier enterprise structure:
- **Controller Layer**: Handles incoming HTTP requests, binds parameters, and returns views.
- **Service Layer**: Houses the core business logic, validations, and activity logging.
- **Repository / DAO Layer**: Interfaces extending `JpaRepository` that handle database CRUD operations using Hibernate ORM.
- **Model / Entity**: Java POJOs annotated with JPA (`@Entity`, `@Table`, `@Column`, `@ManyToOne`, `@OneToMany`) representing the database tables.

### Q2: How is authentication and role-based access implemented?
**Answer**: To keep the project clean, understandable, and free from complex third-party filter chains, authentication is implemented using standard Java EE **`HttpSession`**:
- When a user successfully logs in, their `User` entity is stored in the session under `"loggedInUser"`.
- A Spring **`HandlerInterceptor`** (`AuthInterceptor`) intercepts incoming requests:
  - If a route begins with `/admin/**`, it verifies that the session contains a logged-in user with role `ADMIN`.
  - If a user tries to access `/dashboard` or `/share-recipe` without being logged in, they are redirected to `/login`.
  - Non-admins attempting to access admin URLs receive an unauthorized redirect.

### Q3: How are CRUD operations demonstrated in this project?
**Answer**:
- **Create**: Registering new users, submitting new recipes (`status = PENDING`), posting star ratings, adding comments.
- **Read**: Discovering recipes with search/filters, viewing recipe details, listing personal recipes, viewing admin statistics.
- **Update**: Users editing their submitted recipes, admins updating user roles/status, admins editing system settings.
- **Delete**: Users deleting their own recipes, admins deleting recipes/users, users/admins deleting comments.

### Q4: How does the Recipe Approval workflow operate?
**Answer**:
1. When a normal user submits or edits a recipe, its status is automatically initialized to **`PENDING`**.
2. The recipe is hidden from the public `Discover Recipes` page (`WHERE status = 'APPROVED'`).
3. The recipe appears on the **Admin Dashboard** under "Awaiting Approval" and in "Manage Recipes".
4. When the Admin clicks **Approve**, the status updates to `APPROVED` and the recipe becomes publicly visible. If the Admin clicks **Reject**, the status updates to `REJECTED`.
