package com.makers.spintheglobe.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
@org.springframework.security.config.annotation.web.configuration.EnableWebSecurity

@Configuration
@Profile("!test")
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            ClientRegistrationRepository clients,SavingOidcUserService savingOidcUserService) throws Exception {
        var oidcLogout = new OidcClientInitiatedLogoutSuccessHandler(clients);
        oidcLogout.setPostLogoutRedirectUri("{baseUrl}/");

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/error", "/favicon.ico",
                                "/*.css", "/css/**", "/js/**", "/images/**"
                        ).permitAll()
                        .anyRequest().authenticated())
                .oauth2Login(login -> login
                        .authorizationEndpoint(endpoint -> endpoint
                                .authorizationRequestResolver(new SignupAwareResolver(clients)))
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(savingOidcUserService))
                        .failureUrl("/?loginError"))
                .logout(logout -> logout
                        .logoutSuccessHandler(oidcLogout));

        return http.build();
    }
}
