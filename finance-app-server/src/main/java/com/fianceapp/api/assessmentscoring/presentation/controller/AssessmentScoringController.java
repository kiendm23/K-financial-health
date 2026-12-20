package com.fianceapp.api.assessmentscoring.presentation.controller;

import com.fianceapp.api.assessmentscoring.application.model.AssessmentScoringResult;
import com.fianceapp.api.assessmentscoring.application.usecase.AssessmentScoringUseCase;
import com.fianceapp.api.common.security.AuthenticatedUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/financial-assessments/{assessmentId}/score")
@PreAuthorize("isAuthenticated()")
public class AssessmentScoringController {
    private final AssessmentScoringUseCase scoring;

    public AssessmentScoringController(AssessmentScoringUseCase scoring) {
        this.scoring = scoring;
    }

    @PutMapping
    public AssessmentScoringResult score(@AuthenticationPrincipal AuthenticatedUser user,
                                         @PathVariable("assessmentId") Long assessmentId) {
        return scoring.score(requireUserId(user), assessmentId);
    }

    @GetMapping
    public AssessmentScoringResult getResult(@AuthenticationPrincipal AuthenticatedUser user,
                                             @PathVariable("assessmentId") Long assessmentId) {
        return scoring.getResult(requireUserId(user), assessmentId);
    }

    private static Long requireUserId(AuthenticatedUser user) {
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("Vui lòng đăng nhập để tiếp tục.");
        }
        return user.id();
    }
}
