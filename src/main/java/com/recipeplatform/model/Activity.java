package com.recipeplatform.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Activity Entity representing user and system actions logged in the platform.
 */
@Entity
@Table(name = "activities")
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Column(name = "user_name")
    private String userName;

    @Column(nullable = false)
    private String activity;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Activity() {
        this.createdAt = LocalDateTime.now();
    }

    public Activity(User user, String activity) {
        this.user = user;
        this.userName = (user != null) ? user.getName() : "System";
        this.activity = activity;
        this.createdAt = LocalDateTime.now();
    }

    public Activity(String userName, String activity) {
        this.userName = userName;
        this.activity = activity;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getUserName() {
        if (user != null) {
            return user.getName();
        }
        return userName != null ? userName : "Unknown User";
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
