package com.recipeplatform.service;

import com.recipeplatform.model.Setting;
import com.recipeplatform.repository.SettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SettingService {

    @Autowired
    private SettingRepository settingRepository;

    public String getSetting(String name, String defaultValue) {
        return settingRepository.findBySettingName(name)
                .map(Setting::getSettingValue)
                .orElse(defaultValue);
    }

    public void updateSetting(String name, String value) {
        Setting setting = settingRepository.findBySettingName(name)
                .orElse(new Setting(name, value));
        setting.setSettingValue(value);
        settingRepository.save(setting);
    }

    public Map<String, String> getAllSettingsMap() {
        List<Setting> list = settingRepository.findAll();
        Map<String, String> map = new HashMap<>();
        for (Setting s : list) {
            map.put(s.getSettingName(), s.getSettingValue());
        }
        // Fill defaults if missing
        map.putIfAbsent("website_name", "Online Recipe Sharing Platform");
        map.putIfAbsent("allow_comments", "Yes");
        map.putIfAbsent("allow_ratings", "Yes");
        map.putIfAbsent("max_recipes_per_user", "10");
        map.putIfAbsent("maintenance_mode", "No");
        return map;
    }

    public boolean isCommentsAllowed() {
        return "Yes".equalsIgnoreCase(getSetting("allow_comments", "Yes"));
    }

    public boolean isRatingsAllowed() {
        return "Yes".equalsIgnoreCase(getSetting("allow_ratings", "Yes"));
    }

    public boolean isMaintenanceMode() {
        return "Yes".equalsIgnoreCase(getSetting("maintenance_mode", "No"));
    }

    public int getMaxRecipesPerUser() {
        try {
            return Integer.parseInt(getSetting("max_recipes_per_user", "10"));
        } catch (NumberFormatException e) {
            return 10;
        }
    }
}
