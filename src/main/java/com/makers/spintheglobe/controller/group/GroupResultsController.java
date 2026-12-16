package com.makers.spintheglobe.controller.group;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupResponse;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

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
    public String results(@PathVariable Long id,
                          @AuthenticationPrincipal OidcUser oidcUser,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(oidcUser);
        TripGroup group = groupService.getGroupForMember(id, user);   // 404 if not a member

        List<GroupResponse> responses = resultsService.activeResponses(group);
        if (responses.size() < GroupResultsService.MIN_ANSWERS) {
            redirectAttributes.addFlashAttribute("resultsError",
                    "Results unlock once at least " + GroupResultsService.MIN_ANSWERS + " members have answered.");
            return "redirect:/groups/" + id;
        }

        model.addAttribute("group", group);
        model.addAttribute("answeredCount", responses.size());
        model.addAttribute("results", resultsService.rank(responses));
        return "groupResults";
    }
}