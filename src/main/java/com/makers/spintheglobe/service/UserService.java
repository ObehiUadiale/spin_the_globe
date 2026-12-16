package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.UserRepository;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User saveOrUpdate(OidcUser oidcUser) {
        String sub = oidcUser.getSubject();
        String email = oidcUser.getEmail();

        // Find by sub first; fall back to email for users saved before the sub column existed
        User user = userRepository.findByZitadelSub(sub)
                .or(() -> email != null ? userRepository.findUserByUsername(email) : java.util.Optional.empty())
                .orElseGet(User::new);

        user.setZitadelSub(sub);
        user.setUsername(email != null ? email : sub);

        return userRepository.save(user);
    }
    public User getCurrentUser(OidcUser oidcUser) {
        return userRepository.findByZitadelSub(oidcUser.getSubject())
                .orElseThrow(() -> new IllegalStateException("Logged-in user not found in database"));
    }
}