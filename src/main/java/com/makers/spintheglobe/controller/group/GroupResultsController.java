package com.makers.spintheglobe.controller.group;

import com.makers.spintheglobe.model.group.GroupResultsJson;
import com.makers.spintheglobe.model.group.GroupResultsSummary;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.service.UserService;
import com.makers.spintheglobe.service.group.GroupResultsService;
import com.makers.spintheglobe.service.group.GroupService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class GroupResultsController {

    private final GroupService groupService;
    private final UserService userService;
    private final GroupResultsService resultsService;

    public GroupResultsController(GroupService groupService, UserService userService,
                                  GroupResultsService resultsService) {
        this.groupService = groupService;
        this.userService = userService;
        this.resultsService = resultsService;
    }

    @GetMapping("/groups/{id}/results")
    public String results(@PathVariable Long id, @AuthenticationPrincipal OidcUser oidcUser, Model model) {
        TripGroup group = groupService.getGroupForMember(id, userService.getCurrentUser(oidcUser)); // 404 if not a member
        GroupResultsSummary summary = resultsService.summarise(group);

        model.addAttribute("group", group);
        model.addAttribute("answeredCount", summary.answeredCount());
        model.addAttribute("memberCount", summary.memberCount());
        model.addAttribute("results", summary.results());
        return "groupResults";
    }

    @GetMapping("/groups/{id}/results.json")
    @ResponseBody
    public GroupResultsJson resultsJson(@PathVariable Long id, @AuthenticationPrincipal OidcUser oidcUser) {
        TripGroup group = groupService.getGroupForMember(id, userService.getCurrentUser(oidcUser)); // 404 if not a member
        return GroupResultsJson.from(resultsService.summarise(group));
    }
}