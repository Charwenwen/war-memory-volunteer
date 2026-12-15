package com.memory.site.controller;

import com.memory.site.dto.Dtos.ActivityView;
import com.memory.site.dto.Dtos.ReviewDecision;
import com.memory.site.dto.Dtos.UserView;
import com.memory.site.security.AuthPrincipal;
import com.memory.site.service.ActivityService;
import com.memory.site.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ActivityService activityService;
    private final AuthService authService;

    public AdminController(ActivityService activityService, AuthService authService) {
        this.activityService = activityService;
        this.authService = authService;
    }

    @GetMapping("/activities")
    public List<ActivityView> activities(@RequestParam(required = false) String status) {
        return activityService.listActivitiesForAdmin(status);
    }

    @PatchMapping("/activities/{id}")
    public ActivityView review(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody ReviewDecision request
    ) {
        return activityService.reviewActivityByAdmin(id, principal.id(), request);
    }

    @GetMapping("/users")
    public List<UserView> users() {
        return authService.listUsers();
    }
}
