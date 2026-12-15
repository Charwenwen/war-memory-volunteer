package com.memory.site.controller;

import com.memory.site.dto.Dtos.ApplicationView;
import com.memory.site.dto.Dtos.ApplyRequest;
import com.memory.site.dto.Dtos.SubmissionView;
import com.memory.site.security.AuthPrincipal;
import com.memory.site.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/volunteer")
public class VolunteerController {
    private final ActivityService activityService;

    public VolunteerController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping("/activities/{id}/apply")
    public ApplicationView apply(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody ApplyRequest request
    ) {
        return activityService.applyToActivity(id, principal.id(), request);
    }

    @GetMapping("/applications")
    public List<ApplicationView> applications(@AuthenticationPrincipal AuthPrincipal principal) {
        return activityService.listVolunteerApplications(principal.id());
    }

    @GetMapping("/submissions")
    public List<SubmissionView> submissions(@AuthenticationPrincipal AuthPrincipal principal) {
        return activityService.listVolunteerSubmissions(principal.id());
    }

    @PostMapping("/activities/{id}/submissions")
    public SubmissionView submit(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestParam(value = "comment", required = false) String comment,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        return activityService.createSubmission(id, principal.id(), comment, image);
    }
}
