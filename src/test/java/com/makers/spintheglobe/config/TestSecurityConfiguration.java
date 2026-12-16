package com.makers.spintheglobe.config;

import org.junit.jupiter.api.Order;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Map;


@TestConfiguration
@Profile("test")
public class TestSecurityConfiguration {
    public static final String TEST_USER_EMAIL = "test@example.com";

    @Bean
    @Order(1)
    SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth ->
                auth.anyRequest().permitAll());

        http.addFilterBefore((request, response, chain) -> {

            DefaultOAuth2User user = new DefaultOAuth2User(
                    List.of(new SimpleGrantedAuthority("ROLE_USER")),
                    Map.of("email", TEST_USER_EMAIL, "sub", "test-user"),
                    "email"
            );

            OAuth2AuthenticationToken authentication =
                    new OAuth2AuthenticationToken(
                            user, user.getAuthorities(), "zitadel");

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            chain.doFilter(request, response);

        }, AnonymousAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    ClientRegistrationRepository testClientRegistrationRepository() {

        ClientRegistration registration =
                ClientRegistration.withRegistrationId("zitadel")
                        .clientId("test-client")
                        .clientSecret("test-secret")
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                        .authorizationUri("https://example.com/authorize")
                        .tokenUri("https://example.com/token")
                        .userInfoUri("https://example.com/userinfo")
                        .userNameAttributeName("sub")
                        .build();

        return new InMemoryClientRegistrationRepository(registration);
    }
}
