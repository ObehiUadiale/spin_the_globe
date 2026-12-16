package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.service.InvitationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalModelAttributesTest {

    @Mock InvitationService invitationService;
    @Mock UserRepository userRepository;
    @InjectMocks GlobalModelAttributes globalModelAttributes;

    @Test
    void nullWhenLoggedOut() {
        assertThat(globalModelAttributes.pendingInviteCount(null)).isNull();
    }

    @Test
    void countsPendingInvitesForLoggedInUser() {
        OidcUser oidcUser = mock(OidcUser.class);
        when(oidcUser.getSubject()).thenReturn("sub-123");
        User jo = new User("jo@example.com", true);
        when(userRepository.findByZitadelSub("sub-123")).thenReturn(Optional.of(jo));
        when(invitationService.countPending(jo)).thenReturn(3L);

        assertThat(globalModelAttributes.pendingInviteCount(oidcUser)).isEqualTo(3L);
    }

    @Test
    void nullWhenUserNotSavedYet() {
        OidcUser oidcUser = mock(OidcUser.class);
        when(oidcUser.getSubject()).thenReturn("unknown-sub");
        when(userRepository.findByZitadelSub("unknown-sub")).thenReturn(Optional.empty());

        assertThat(globalModelAttributes.pendingInviteCount(oidcUser)).isNull();
        verifyNoInteractions(invitationService);
    }
}