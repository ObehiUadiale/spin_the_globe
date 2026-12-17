package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.service.InvitationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {
    private final InvitationService invitationService;
    private final UserRepository userRepository;

    public GlobalModelAttributes(InvitationService invitationService, UserRepository userRepository) {
        this.invitationService = invitationService;
        this.userRepository = userRepository;
    }

    @ModelAttribute("pendingInviteCount")
    public Long pendingInviteCount(@AuthenticationPrincipal OidcUser oidcUser) {
        if (oidcUser == null) return null;
        return userRepository.findByZitadelSub(oidcUser.getSubject())
                .map(invitationService::countPending)
                .orElse(null);
    }
}