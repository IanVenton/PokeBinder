package com.pokemonbinder.pokemonbinderspring.Oauth2;

import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomOAuth2SuccessHandlerTest {

    private UserService userService;
    private CustomOAuth2SuccessHandler successHandler;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private Authentication authentication;
    private OAuth2User oAuth2User;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        successHandler = new CustomOAuth2SuccessHandler(userService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        authentication = mock(Authentication.class);
        oAuth2User = mock(OAuth2User.class);
        session = mock(HttpSession.class);

        when(authentication.getPrincipal()).thenReturn(oAuth2User);
        when(request.getSession()).thenReturn(session);
    }

    @Test
    void onAuthenticationSuccess_WithUserName_ShouldRedirectToUserPage() throws IOException {
        when(oAuth2User.getAttribute("email")).thenReturn("test@example.com");
        when(oAuth2User.getAttribute("sub")).thenReturn("google-id");

        User user = new User();
        user.setName("testuser");

        when(userService.upsertOAuthUser("google-id", "test@example.com", null)).thenReturn(user);

        try {
            successHandler.onAuthenticationSuccess(request, response, authentication);
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }

        verify(response).sendRedirect("http://localhost:5173/testuser");
    }

    @Test
    void onAuthenticationSuccess_WithoutUserName_ShouldRedirectToSetUsername() throws IOException {
        when(oAuth2User.getAttribute("email")).thenReturn("test@example.com");
        when(oAuth2User.getAttribute("sub")).thenReturn("google-id");

        User user = new User(); // no name

        when(userService.upsertOAuthUser("google-id", "test@example.com", null)).thenReturn(user);

        try {
            successHandler.onAuthenticationSuccess(request, response, authentication);
        } catch (ServletException e) {
            throw new RuntimeException(e);
        }

        verify(session).setAttribute("googleEmail", "test@example.com");
        verify(session).setAttribute("googleId", "google-id");
        verify(response).sendRedirect("http://localhost:5173/set-username");
    }
}
