package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.config.SavingOidcUserService;
import com.makers.spintheglobe.config.SecurityConfig;
import com.makers.spintheglobe.controller.group.GroupResultsController;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupResultsSummary;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.service.InvitationService;
import com.makers.spintheglobe.service.UserService;
import com.makers.spintheglobe.service.group.GroupResultsService;
import com.makers.spintheglobe.service.group.GroupService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GroupResultsController.class)
@Import(SecurityConfig.class)
class GroupResultsControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean GroupService groupService;
    @MockitoBean UserService userService;
    @MockitoBean GroupResultsService resultsService;
    @MockitoBean InvitationService invitationService;   // used by GlobalModelAttributes
    @MockitoBean UserRepository userRepository;         // used by GlobalModelAttributes
    @MockitoBean SavingOidcUserService savingOidcUserService;
    @MockitoBean ClientRegistrationRepository clientRegistrationRepository;

    @Test
    void resultsJsonNeedsLogin() throws Exception {
        mockMvc.perform(get("/groups/1/results.json"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void membersGetResultsJson() throws Exception {
        User sam = new User("sam@example.com", true);
        TripGroup trip = new TripGroup();
        trip.setId(1L);
        when(userService.getCurrentUser(any())).thenReturn(sam);
        when(groupService.getGroupForMember(1L, sam)).thenReturn(trip);
        when(resultsService.summarise(trip)).thenReturn(new GroupResultsSummary(1, 2, List.of()));

        mockMvc.perform(get("/groups/1/results.json").with(oidcLogin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answeredCount").value(1))
                .andExpect(jsonPath("$.memberCount").value(2))
                .andExpect(jsonPath("$.results").isEmpty());
    }

    @Test
    void nonMembersCannotGetResultsJson() throws Exception {
        User stranger = new User("alex@example.com", true);
        when(userService.getCurrentUser(any())).thenReturn(stranger);
        when(groupService.getGroupForMember(1L, stranger))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/groups/1/results.json").with(oidcLogin()))
                .andExpect(status().isNotFound());
    }
}