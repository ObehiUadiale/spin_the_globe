package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.config.SavingOidcUserService;
import com.makers.spintheglobe.config.SecurityConfig;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupInvitation;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.service.InvitationService;
import com.makers.spintheglobe.service.UserService;
import org.junit.jupiter.api.BeforeEach;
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

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InvitationController.class)
@Import(SecurityConfig.class)
class InvitationControllerTest {

    @Autowired MockMvc mockMvc;

    @MockitoBean InvitationService invitationService;
    @MockitoBean UserService userService;
    @MockitoBean UserRepository userRepository;              // used by GlobalModelAttributes
    @MockitoBean SavingOidcUserService savingOidcUserService;
    @MockitoBean ClientRegistrationRepository clientRegistrationRepository;

    private User jo;

    @BeforeEach
    void setUp() {
        jo = new User("jo@example.com", true);
        jo.setId(2L);
        when(userService.getCurrentUser(any())).thenReturn(jo);
    }

    @Test
    void invitesPageNeedsLogin() throws Exception {
        mockMvc.perform(get("/invites"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void showsPendingInvites() throws Exception {
        User sam = new User("sam@example.com", true);
        TripGroup summerTrip = new TripGroup();
        summerTrip.setName("Summer trip");

        GroupInvitation invite = new GroupInvitation();
        invite.setId(5L);
        invite.setGroup(summerTrip);
        invite.setInviter(sam);
        invite.setInvitee(jo);
        invite.setStatus("PENDING");

        when(invitationService.getPendingForUser(jo)).thenReturn(List.of(invite));

        mockMvc.perform(get("/invites").with(oidcLogin()))
                .andExpect(status().isOk())
                .andExpect(view().name("invites"))
                .andExpect(content().string(containsString("Summer trip")))
                .andExpect(content().string(containsString("from sam@example.com")));
    }

    @Test
    void showsEmptyMessageWhenNoInvites() throws Exception {
        when(invitationService.getPendingForUser(jo)).thenReturn(List.of());

        mockMvc.perform(get("/invites").with(oidcLogin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("You don't have any invites right now.")));
    }

    @Test
    void acceptingTakesYouToTheGroup() throws Exception {
        when(invitationService.accept(5L, jo)).thenReturn(1L);

        mockMvc.perform(post("/invites/5/accept").with(oidcLogin()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/groups/1"));

        verify(invitationService).accept(5L, jo);
    }

    @Test
    void decliningTakesYouBackToInvites() throws Exception {
        mockMvc.perform(post("/invites/5/decline").with(oidcLogin()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/invites"));

        verify(invitationService).decline(5L, jo);
    }

    @Test
    void cannotAcceptSomeoneElsesInvite() throws Exception {
        when(invitationService.accept(eq(99L), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(post("/invites/99/accept").with(oidcLogin()).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void acceptWithoutCsrfIsBlocked() throws Exception {
        mockMvc.perform(post("/invites/5/accept").with(oidcLogin()))
                .andExpect(status().isForbidden());

        verify(invitationService, never()).accept(any(), any());
    }
}