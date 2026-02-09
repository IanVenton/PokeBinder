package com.pokemonbinder.pokemonbinderspring.Oauth2;


import com.pokemonbinder.pokemonbinderspring.User.User;
import com.pokemonbinder.pokemonbinderspring.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    UserRepository userRepository;

    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        return processOAuthUser(oAuth2User);
    }

    public OAuth2User processOAuthUser(OAuth2User oAuth2User) {
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String googleId = (String) attributes.get("sub");
        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");

        Optional<User> userOpt = userRepository.findByGoogleId(googleId);
        if (userOpt.isPresent()) {
            return new DefaultOAuth2User(oAuth2User.getAuthorities(), attributes, "sub");
        }

        Optional<User> nameMatch = userRepository.findByName(name);
        User user;
        if (nameMatch.isPresent()) {
            user = nameMatch.get();
            if (user.getGoogleId() == null && user.getEmail() == null) {
                user.setGoogleId(googleId);
                user.setEmail(email);
                userRepository.save(user);
            }
        } else {
            user = new User();
            user.setName(name);
            user.setGoogleId(googleId);
            user.setEmail(email);
            userRepository.save(user);
        }

        return new DefaultOAuth2User(oAuth2User.getAuthorities(), attributes, "sub");
    }
}
