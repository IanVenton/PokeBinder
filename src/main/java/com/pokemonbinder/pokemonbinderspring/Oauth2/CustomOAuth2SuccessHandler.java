package com.pokemonbinder.pokemonbinderspring.Oauth2;

import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2SuccessHandler.class);
    private final UserService userService;

    public CustomOAuth2SuccessHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String googleId = oauthUser.getAttribute("sub");

        log.info("OAuth2 authentication successful for Google ID: {}, Email: {}", googleId, email);

        try {
            // Create or retrieve user
            User user = userService.upsertOAuthUser(googleId, email, null);

            if (user.getName() == null || user.getName().trim().isEmpty()) {
                // User needs to set username
                log.info("User {} needs to set username, redirecting to set-username page", googleId);

                // Store in session for the set-username page to use
                request.getSession().setAttribute("pendingGoogleId", googleId);
                request.getSession().setAttribute("pendingEmail", email);

                response.sendRedirect("http://localhost:5173/set-username");
            } else {
                // User has username, redirect to their account
                log.info("User {} authenticated successfully, redirecting to account: {}", googleId, user.getName());
                response.sendRedirect("http://localhost:5173/" + user.getName());
            }
        } catch (Exception e) {
            log.error("Error during OAuth authentication: {}", e.getMessage(), e);
            response.sendRedirect("http://localhost:5173/?error=auth_failed");
        }
    }
}