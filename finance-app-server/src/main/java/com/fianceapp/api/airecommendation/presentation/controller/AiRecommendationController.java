package com.fianceapp.api.airecommendation.presentation.controller;

import com.fianceapp.api.airecommendation.application.model.AiRecommendationResponse;
import com.fianceapp.api.airecommendation.application.usecase.AiRecommendationUseCase;
import com.fianceapp.api.common.security.AuthenticatedUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/financial-assessments/{assessmentId}/recommendations")
@PreAuthorize("isAuthenticated()")
public class AiRecommendationController {
    private final AiRecommendationUseCase recommendations;

    public AiRecommendationController(AiRecommendationUseCase recommendations) {
        this.recommendations = recommendations;
    }

    @PostMapping
    public AiRecommendationResponse generate(@AuthenticationPrincipal AuthenticatedUser user,
                                             @PathVariable long assessmentId,
                                             @RequestParam(name = "regenerate", defaultValue = "false") boolean regenerate) {
        return recommendations.generate(requireUserId(user), assessmentId, regenerate);
    }

    @GetMapping
    public AiRecommendationResponse getLatest(@AuthenticationPrincipal AuthenticatedUser user,
                                              @PathVariable long assessmentId) {
        return recommendations.getLatestCompleted(requireUserId(user), assessmentId);
    }

    private static long requireUserId(AuthenticatedUser user) {
        if (user == null) {
            throw new AuthenticationCredentialsNotFoundException("Vui lòng đăng nhập để tiếp tục.");
        }
        return user.id();
    }
}
