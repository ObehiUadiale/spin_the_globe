package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.TripGroup;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.service.GroupService;
import com.makers.spintheglobe.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class GroupController {
    private final GroupService groupService;
    private final UserService userService;

    public GroupController(GroupService groupService, UserService userService) {
        this.groupService = groupService;
        this.userService = userService;
    }

    @GetMapping("/groups")
    public String myGroups(@AuthenticationPrincipal OidcUser oidcUser, Model model) {
        User user = userService.getCurrentUser(oidcUser);
        model.addAttribute("groups", groupService.getMyGroups(user));
        return "groups";
    }

    @PostMapping("/groups")
    public String createGroup(@AuthenticationPrincipal OidcUser oidcUser,
                              @RequestParam String name, Model model) {
        User user = userService.getCurrentUser(oidcUser);
        if (name.isBlank() || name.length() > 100) {
            model.addAttribute("groups", groupService.getMyGroups(user));
            model.addAttribute("error", "Group name must be between 1 and 100 characters.");
            return "groups";
        }
        TripGroup group = groupService.createGroup(name, user);
        return "redirect:/groups/" + group.getId();
    }

    @GetMapping("/groups/{id}")
    public String viewGroup(@PathVariable Long id,
                            @AuthenticationPrincipal OidcUser oidcUser, Model model) {
        User user = userService.getCurrentUser(oidcUser);
        TripGroup group = groupService.getGroupForMember(id, user);
        model.addAttribute("group", group);
        model.addAttribute("members", groupService.getActiveMembers(group));
        model.addAttribute("isOwner", group.getOwner().getId().equals(user.getId()));
        return "group";
    }

    @PostMapping("/groups/{id}/leave")
    public String leaveGroup(@PathVariable Long id, @AuthenticationPrincipal OidcUser oidcUser) {
        groupService.leaveGroup(id, userService.getCurrentUser(oidcUser));
        return "redirect:/groups";
    }
}