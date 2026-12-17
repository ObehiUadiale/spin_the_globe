package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock OidcUser oidcUser;
    @InjectMocks UserService userService;

    @BeforeEach
    void setUp() {
        lenient().when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void firstLoginCreatesANewUser() {
        when(oidcUser.getSubject()).thenReturn("sub-123");
        when(oidcUser.getEmail()).thenReturn("sam@example.com");
        when(userRepository.findByZitadelSub("sub-123")).thenReturn(Optional.empty());
        when(userRepository.findUserByUsername("sam@example.com")).thenReturn(Optional.empty());

        User saved = userService.saveOrUpdate(oidcUser);

        assertThat(saved.getZitadelSub()).isEqualTo("sub-123");
        assertThat(saved.getUsername()).isEqualTo("sam@example.com");
        verify(userRepository).save(saved);
    }

    @Test
    void repeatLoginUpdatesTheExistingUserInsteadOfCreatingANewOne() {
        User existing = new User("old@example.com", true);
        existing.setZitadelSub("sub-123");
        when(oidcUser.getSubject()).thenReturn("sub-123");
        when(oidcUser.getEmail()).thenReturn("new@example.com");
        when(userRepository.findByZitadelSub("sub-123")).thenReturn(Optional.of(existing));

        User saved = userService.saveOrUpdate(oidcUser);

        assertThat(saved).isSameAs(existing);
        assertThat(saved.getUsername()).isEqualTo("new@example.com");
    }

    @Test
    void existingUserFoundByEmailGetsLinkedToTheirSub() {
        User existing = new User("sam@example.com", true);
        when(oidcUser.getSubject()).thenReturn("sub-123");
        when(oidcUser.getEmail()).thenReturn("sam@example.com");
        when(userRepository.findByZitadelSub("sub-123")).thenReturn(Optional.empty());
        when(userRepository.findUserByUsername("sam@example.com")).thenReturn(Optional.of(existing));

        User saved = userService.saveOrUpdate(oidcUser);

        assertThat(saved).isSameAs(existing);
        assertThat(saved.getZitadelSub()).isEqualTo("sub-123");
    }

    @Test
    void usernameFallsBackToSubWhenThereIsNoEmail() {
        when(oidcUser.getSubject()).thenReturn("sub-123");
        when(oidcUser.getEmail()).thenReturn(null);
        when(userRepository.findByZitadelSub("sub-123")).thenReturn(Optional.empty());

        User saved = userService.saveOrUpdate(oidcUser);

        assertThat(saved.getUsername()).isEqualTo("sub-123");
    }
}