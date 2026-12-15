package com.makers.spintheglobe.config;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

public class SignupAwareResolver implements OAuth2AuthorizationRequestResolver {

    private final DefaultOAuth2AuthorizationRequestResolver defaultResolver;

    public SignupAwareResolver(ClientRegistrationRepository clients) {
        this.defaultResolver = new DefaultOAuth2AuthorizationRequestResolver(
                clients, "/oauth2/authorization");
    }

    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
        return addSignupPrompt(request, defaultResolver.resolve(request));
    }

    @Override
    public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
        return addSignupPrompt(request, defaultResolver.resolve(request, clientRegistrationId));
    }

    private OAuth2AuthorizationRequest addSignupPrompt(HttpServletRequest request,
                                                       OAuth2AuthorizationRequest original) {
        if (original == null || request.getParameter("signup") == null) {
            return original;
        }
        Map<String, Object> extra = new HashMap<>(original.getAdditionalParameters());
        extra.put("prompt", "create");
        return OAuth2AuthorizationRequest.from(original)
                .additionalParameters(extra)
                .build();
    }
}