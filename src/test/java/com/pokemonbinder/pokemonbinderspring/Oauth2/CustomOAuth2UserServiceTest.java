package com.pokemonbinder.pokemonbinderspring.Oauth2;

import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomOAuth2UserServiceTest {

    private CustomOAuth2UserService service;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        service = new CustomOAuth2UserService(userRepository);
    }

    private Map<String, Object> buildAttributes() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("sub", "google-id");
        attributes.put("email", "test@example.com");
        attributes.put("name", "Test User");
        return attributes;
    }

    private OAuth2User buildMockOAuth2User() {
        Map<String, Object> attributes = buildAttributes();
        return new DefaultOAuth2User(Set.of(new OAuth2UserAuthority(attributes)), attributes, "sub");
    }

    @Test
    void loadUser_ExistingUserByGoogleId_ShouldReturnUser() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        OAuth2User oAuth2User = buildMockOAuth2User();

        when(userRepository.findByGoogleId("google-id")).thenReturn(Optional.of(new User()));

        OAuth2User result = service.processOAuthUser(oAuth2User);
        assertEquals("google-id", result.getAttribute("sub"));
    }

    @Test
    void loadUser_NewUser_ShouldCreateUser() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        OAuth2User oAuth2User = buildMockOAuth2User();

        when(userRepository.findByGoogleId("google-id")).thenReturn(Optional.empty());
        when(userRepository.findByName("Test User")).thenReturn(Optional.empty());

        service.processOAuthUser(oAuth2User);

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void loadUser_MatchingNameWithoutGoogleId_ShouldUpdateUser() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        OAuth2User oAuth2User = buildMockOAuth2User();

        User user = new User();
        user.setName("Test User");

        when(userRepository.findByGoogleId("google-id")).thenReturn(Optional.empty());
        when(userRepository.findByName("Test User")).thenReturn(Optional.of(user));

        service.processOAuthUser(oAuth2User);

        verify(userRepository, times(1)).save(user);
    }

    @Test
    void loadUser_MatchingNameWithGoogleId_ShouldNotUpdateUser() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        OAuth2User oAuth2User = buildMockOAuth2User();

        User user = new User();
        user.setName("Test User");
        user.setGoogleId("existing-id");
        user.setEmail("existing@example.com");

        when(userRepository.findByGoogleId("google-id")).thenReturn(Optional.empty());
        when(userRepository.findByName("Test User")).thenReturn(Optional.of(user));

        service.processOAuthUser(oAuth2User);

        verify(userRepository, never()).save(any());
    }
}
