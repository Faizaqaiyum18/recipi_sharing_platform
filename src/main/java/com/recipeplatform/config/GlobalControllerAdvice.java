package com.recipeplatform.config;

import com.recipeplatform.model.User;
import com.recipeplatform.service.SettingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private SettingService settingService;

    @ModelAttribute("currentUser")
    public User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("loggedInUser");
    }

    @ModelAttribute("siteName")
    public String getSiteName() {
        return settingService.getSetting("website_name", "Online Recipe Sharing Platform");
    }

    @ModelAttribute("commentsAllowed")
    public boolean areCommentsAllowed() {
        return settingService.isCommentsAllowed();
    }

    @ModelAttribute("ratingsAllowed")
    public boolean areRatingsAllowed() {
        return settingService.isRatingsAllowed();
    }
}
