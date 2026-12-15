package com.memory.site.controller;

import com.memory.site.dto.Dtos.ActivityDetailView;
import com.memory.site.dto.Dtos.ActivityView;
import com.memory.site.dto.Dtos.HealthView;
import com.memory.site.service.ActivityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PublicController {
    private final ActivityService activityService;

    public PublicController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/health")
    public HealthView health() {
        return new HealthView("UP", LocalDateTime.now());
    }

    @GetMapping("/activities")
    public List<ActivityView> activities(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String theme
    ) {
        return activityService.listPublicActivities(keyword, theme);
    }

    @GetMapping("/activities/{id}")
    public ActivityDetailView activity(@PathVariable Long id) {
        return activityService.getPublicActivityDetail(id);
    }
}
