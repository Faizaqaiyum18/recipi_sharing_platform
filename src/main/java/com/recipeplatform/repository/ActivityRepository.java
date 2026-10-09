package com.recipeplatform.repository;

import com.recipeplatform.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findAllByOrderByCreatedAtDesc();
    List<Activity> findTop10ByOrderByCreatedAtDesc();
}
