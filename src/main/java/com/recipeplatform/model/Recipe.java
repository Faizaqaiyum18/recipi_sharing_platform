package com.recipeplatform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Recipe Entity representing submitted food recipes.
 */
@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Recipe title cannot be empty")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Ingredients cannot be empty")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String ingredients;

    @NotBlank(message = "Instructions cannot be empty")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String instructions;

    @NotBlank(message = "Category cannot be empty")
    @Column(nullable = false)
    private String category; // e.g., Breakfast, Lunch, Dinner, Dessert, Beverage, Snacks

    @NotNull(message = "Preparation time is required")
    @Column(name = "preparation_time", nullable = false)
    private Integer preparationTime; // In minutes

    @NotNull(message = "Cooking time is required")
    @Column(name = "cooking_time", nullable = false)
    private Integer cookingTime; // In minutes

    @Column(name = "image", length = 500)
    private String image; // Photo URL or fallback image link

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String status; // "PENDING", "APPROVED", "REJECTED"

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private java.util.Set<Rating> ratings = new java.util.HashSet<>();

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("createdAt DESC")
    private List<Comment> comments = new ArrayList<>();

    public Recipe() {
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public Recipe(String title, String ingredients, String instructions, String category,
                  Integer preparationTime, Integer cookingTime, String image, User user) {
        this.title = title;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.category = category;
        this.preparationTime = preparationTime;
        this.cookingTime = cookingTime;
        this.image = image;
        this.user = user;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public Integer getCookingTime() {
        return cookingTime;
    }

    public void setCookingTime(Integer cookingTime) {
        this.cookingTime = cookingTime;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public java.util.Set<Rating> getRatings() {
        return ratings;
    }

    public void setRatings(java.util.Set<Rating> ratings) {
        this.ratings = ratings;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    // Helper methods for presentation
    public double getAverageRating() {
        if (ratings == null || ratings.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Rating r : ratings) {
            sum += r.getRating();
        }
        return Math.round((sum / ratings.size()) * 10.0) / 10.0;
    }

    public int getRatingCount() {
        return ratings != null ? ratings.size() : 0;
    }

    public int getCommentCount() {
        return comments != null ? comments.size() : 0;
    }

    public int getTotalTime() {
        int prep = preparationTime != null ? preparationTime : 0;
        int cook = cookingTime != null ? cookingTime : 0;
        return prep + cook;
    }
}
