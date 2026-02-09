package com.pokemonbinder.pokemonbinderspring.Oauth2;

import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
public class OAuth2LoginController {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginController.class);
    private final UserRepository userRepository;

    public OAuth2LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/loginSuccess")
    public void handleGoogleLogin(OAuth2AuthenticationToken token, HttpServletResponse response) throws IOException {
        OAuth2User user = token.getPrincipal();

        String email = user.getAttribute("email");
        String googleId = user.getAttribute("sub");

        log.info("OAuth2 login received: email='{}', googleId='{}'", email, googleId);

        Optional<User> existing = userRepository.findByEmailOrGoogleId(email, googleId);

        if (existing.isPresent() && existing.get().getName() != null) {
            log.info("User found: name='{}', redirecting to account", existing.get().getName());
            response.sendRedirect("http://localhost:5173/" + existing.get().getName());
        } else {
            log.info("User not fully registered. Redirecting to set-username prompt.");
            HttpSession session = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest().getSession();
            session.setAttribute("googleEmail", email);
            session.setAttribute("googleId", googleId);
            response.sendRedirect("http://localhost:5173/set-username");
        }
    }

    /**
     * ✅ FIXED: Returns proper authentication status with all needed info
     */
    @GetMapping("/users/me")
    public ResponseEntity<?> getCurrentUser() {
        try {
            // Get the current authentication from SecurityContext
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            log.info("getCurrentUser called. Authentication: {}",
                    authentication != null ? authentication.getClass().getSimpleName() : "null");

            // Check if user is authenticated
            if (authentication == null || !authentication.isAuthenticated()
                    || authentication.getPrincipal().equals("anonymousUser")) {
                log.warn("User not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Not logged in", "authenticated", false));
            }

            // Check if it's OAuth2 authentication
            if (!(authentication instanceof OAuth2AuthenticationToken)) {
                log.warn("Authentication is not OAuth2: {}", authentication.getClass().getSimpleName());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Not logged in via OAuth2", "authenticated", false));
            }

            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
            OAuth2User oauthUser = oauthToken.getPrincipal();
            String googleId = oauthUser.getAttribute("sub");

            log.info("Looking up user by Google ID: {}", googleId);

            Optional<User> existingUser = userRepository.findByGoogleId(googleId);

            if (existingUser.isEmpty()) {
                log.warn("No user found for Google ID: {}", googleId);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "User not found", "needsUsername", true, "authenticated", false));
            }

            User user = existingUser.get();

            if (user.getName() == null || user.getName().trim().isEmpty()) {
                log.warn("User exists but has no username set");
                return ResponseEntity.ok(Map.of(
                        "authenticated", true,
                        "needsUsername", true,
                        "email", user.getEmail() != null ? user.getEmail() : "",
                        "id", user.getId()
                ));
            }

            log.info("Returning authenticated user: {}", user.getName());
            return ResponseEntity.ok(Map.of(
                    "authenticated", true,
                    "name", user.getName(),
                    "email", user.getEmail() != null ? user.getEmail() : "",
                    "id", user.getId(),
                    "needsUsername", false
            ));

        } catch (Exception e) {
            log.error("Error in getCurrentUser: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Server error: " + e.getMessage(), "authenticated", false));
        }
    }

    /**
     * ✅ NEW: Logout endpoint
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        try {
            SecurityContextHolder.clearContext();
            session.invalidate();
            log.info("User logged out successfully");
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Logout failed"));
        }
    }
}