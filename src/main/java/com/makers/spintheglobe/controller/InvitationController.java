package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.service.InvitationService;
import com.makers.spintheglobe.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class InvitationController {
    private final InvitationService invitationService;
    private final UserService userService;

    public InvitationController(InvitationService invitationService, UserService userService) {
        this.invitationService = invitationService;
        this.userService = userService;
    }

    @GetMapping("/invites")
    public String invites(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        User user = userService.getCurrentUser(oidcUser);
        model.addAttribute("invites", invitationService.getPendingForUser(user));
        return "invites";
    }

    @PostMapping("/invites/{id}/accept")
    public String accept(@PathVariable Long id, @AuthenticationPrincipal OidcUser oidcUser) {
        Long groupId = invitationService.accept(id, userService.getCurrentUser(oidcUser));
        return "redirect:/groups/" + groupId;
    }

    @PostMapping("/invites/{id}/decline")
    public String decline(@PathVariable Long id, @AuthenticationPrincipal OidcUser oidcUser) {
        invitationService.decline(id, userService.getCurrentUser(oidcUser));
        return "redirect:/invites";
    }
}