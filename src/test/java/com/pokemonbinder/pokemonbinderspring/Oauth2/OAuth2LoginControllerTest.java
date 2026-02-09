package com.pokemonbinder.pokemonbinderspring.Oauth2;

import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.util.Optional;

import static org.mockito.Mockito.*;

class OAuth2LoginControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OAuth2AuthenticationToken token;

    @Mock
    private OAuth2User principal;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @InjectMocks
    private OAuth2LoginController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new OAuth2LoginController(userRepository);
    }

    @Test
    void handleGoogleLogin_ShouldRedirectToUserProfile_WhenUserExistsWithName() throws IOException {
        when(token.getPrincipal()).thenReturn(principal);
        when(principal.getAttribute("email")).thenReturn("test@example.com");
        when(principal.getAttribute("sub")).thenReturn("google123");

        User existing = new User();
        existing.setName("Ash");
        when(userRepository.findByEmailOrGoogleId("test@example.com", "google123"))
                .thenReturn(Optional.of(existing));

        controller.handleGoogleLogin(token, response);

        verify(response).sendRedirect("http://localhost:5173/Ash");
    }

    @Test
    void handleGoogleLogin_ShouldRedirectToSetUser_WhenUserNotRegistered() throws IOException {
        when(token.getPrincipal()).thenReturn(principal);
        when(principal.getAttribute("email")).thenReturn("new@example.com");
        when(principal.getAttribute("sub")).thenReturn("google456");
        when(userRepository.findByEmailOrGoogleId("new@example.com", "google456"))
                .thenReturn(Optional.empty());

        ServletRequestAttributes attr = mock(ServletRequestAttributes.class);
        RequestContextHolder.setRequestAttributes(attr);
        when(attr.getRequest()).thenReturn(mock(jakarta.servlet.http.HttpServletRequest.class));
        when(attr.getRequest().getSession()).thenReturn(session);

        controller.handleGoogleLogin(token, response);

        verify(session).setAttribute("googleEmail", "new@example.com");
        verify(session).setAttribute("googleId", "google456");
        verify(response).sendRedirect("http://localhost:5173/set-user");
    }
}
