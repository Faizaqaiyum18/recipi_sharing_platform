package com.recipeplatform.service;

import com.recipeplatform.model.Comment;
import com.recipeplatform.model.Recipe;
import com.recipeplatform.model.User;
import com.recipeplatform.repository.CommentRepository;
import com.recipeplatform.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private SettingService settingService;

    @org.springframework.transaction.annotation.Transactional
    public Comment addComment(Long recipeId, User user, String text) {
        if (!settingService.isCommentsAllowed()) {
            throw new IllegalStateException("Comments are currently disabled by the administrator.");
        }
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Comment text cannot be empty.");
        }

        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found"));

        Comment comment = new Comment(recipe, user, text.trim());
        Comment savedComment = commentRepository.save(comment);
        recipe.getComments().add(savedComment);

        activityService.logActivity(user, "Added a comment on recipe: " + recipe.getTitle());
        return savedComment;
    }

    public List<Comment> getCommentsForRecipe(Recipe recipe) {
        return commentRepository.findByRecipeOrderByCreatedAtDesc(recipe);
    }

    public void deleteComment(Long commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));

        // Only author of comment or Admin can delete
        if (!comment.getUser().getId().equals(user.getId()) && !user.isAdmin()) {
            throw new SecurityException("You are not authorized to delete this comment.");
        }
        commentRepository.delete(comment);
    }

    public long countTotalComments() {
        return commentRepository.count();
    }
}
