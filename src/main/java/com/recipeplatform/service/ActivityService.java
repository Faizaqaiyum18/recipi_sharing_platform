package com.recipeplatform.service;

import com.recipeplatform.model.Activity;
import com.recipeplatform.model.User;
import com.recipeplatform.repository.ActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepository;

    public void logActivity(User user, String description) {
        try {
            Activity activity = new Activity(user, description);
            activityRepository.save(activity);
        } catch (Exception e) {
            // Silently handle any logging issue so primary user actions are never disrupted
            System.err.println("Could not log activity: " + e.getMessage());
        }
    }

    public void logActivity(String userName, String description) {
        try {
            Activity activity = new Activity(userName, description);
            activityRepository.save(activity);
        } catch (Exception e) {
            System.err.println("Could not log activity: " + e.getMessage());
        }
    }

    public List<Activity> getAllActivities() {
        return activityRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Activity> getRecentActivities() {
        return activityRepository.findTop10ByOrderByCreatedAtDesc();
    }
}
