package com.memory.site.controller;

import com.memory.site.dto.Dtos.ActivityRequest;
import com.memory.site.dto.Dtos.ActivityView;
import com.memory.site.dto.Dtos.ApplicationView;
import com.memory.site.dto.Dtos.ReviewDecision;
import com.memory.site.dto.Dtos.SubmissionView;
import com.memory.site.security.AuthPrincipal;
import com.memory.site.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organizer")
public class OrganizerController {
    private final ActivityService activityService;

    public OrganizerController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping("/activities")
    public ActivityView create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody ActivityRequest request
    ) {
        return activityService.createActivity(principal.id(), request);
    }

    @GetMapping("/activities")
    public List<ActivityView> activities(@AuthenticationPrincipal AuthPrincipal principal) {
        return activityService.listOrganizerActivities(principal.id());
    }

    @GetMapping("/activities/{id}/applications")
    public List<ApplicationView> applications(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return activityService.listApplicationsForOrganizer(id, principal.id());
    }

    @PatchMapping("/applications/{id}")
    public ApplicationView reviewApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody ReviewDecision request
    ) {
        return activityService.reviewApplication(id, principal.id(), request);
    }

    @GetMapping("/activities/{id}/submissions")
    public List<SubmissionView> submissions(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return activityService.listSubmissionsForOrganizer(id, principal.id());
    }

    @PatchMapping("/submissions/{id}")
    public SubmissionView reviewSubmission(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody ReviewDecision request
    ) {
        return activityService.reviewSubmission(id, principal.id(), request);
    }
}
