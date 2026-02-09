package com.pokemonbinder.pokemonbinderspring.User;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(User user) {
        logger.info("Creating user: {}", user);

        // ✅ FIXED: Check if this is an authenticated OAuth user trying to set username
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
            OAuth2User oauthUser = oauthToken.getPrincipal();
            String googleId = oauthUser.getAttribute("sub");

            logger.info("OAuth user detected, checking if user exists with Google ID: {}", googleId);

            // Check if OAuth user already exists
            Optional<User> existingOAuthUser = userRepository.findByGoogleId(googleId);

            if (existingOAuthUser.isPresent()) {
                // Update existing OAuth user's username
                User existingUser = existingOAuthUser.get();

                // Check if username is already taken by someone else
                Optional<User> userWithName = userRepository.findByName(user.getName());
                if (userWithName.isPresent() && !userWithName.get().getId().equals(existingUser.getId())) {
                    logger.warn("Username '{}' already taken", user.getName());
                    throw new IllegalArgumentException("Username already exists");
                }

                existingUser.setName(user.getName());
                logger.info("Updated OAuth user {} with username: {}", googleId, user.getName());
                return userRepository.save(existingUser);
            }
        }

        // Regular user creation (non-OAuth or new OAuth user)
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUsers() {
        logger.info("Fetching all users");
        return userRepository.findAll();
    }

    @Override
    public Optional<User> getUserByUserId(String userId) {
        logger.debug("Fetching user by userId: {}", userId);
        return userRepository.findByUserId(userId);
    }

    @Override
    public Optional<User> getUserByName(String name) {
        logger.debug("Fetching user by name: {}", name);
        return userRepository.findByName(name);
    }

    @Override
    public boolean userExists(String name) {
        boolean exists = userRepository.existsByName(name);
        logger.debug("User exists check for name '{}': {}", name, exists);
        return exists;
    }

    @Override
    @Transactional
    public void deleteByUserId(String userId) {
        logger.info("Attempting to delete user by userId: {}", userId);
        if (!userRepository.findByUserId(userId).isPresent()) {
            logger.warn("User with userId '{}' not found", userId);
            throw new EntityNotFoundException("User with userId '" + userId + "' not found.");
        }
        userRepository.deleteByUserId(userId);
        logger.info("Deleted user with userId: {}", userId);
    }

    @Override
    @Transactional
    public void deleteByName(String name) {
        logger.info("Attempting to delete user by name: {}", name);
        if (!userRepository.findByName(name).isPresent()) {
            logger.warn("User with name '{}' not found", name);
            throw new EntityNotFoundException("User with name '" + name + "' not found.");
        }
        userRepository.deleteByName(name);
        logger.info("Deleted user with name: {}", name);
    }

    @Override
    public User updateUser(User user) {
        logger.info("Updating user: {}", user);
        return userRepository.save(user);
    }

    @Override
    public User getByNameOrThrow(String name) {
        logger.debug("Fetching user by name or throw: {}", name);
        return userRepository.findByName(name)
                .orElseThrow(() -> {
                    logger.error("User not found for name: {}", name);
                    return new IllegalArgumentException("User not found: " + name);
                });
    }

    @Override
    public User upsertOAuthUser(String googleId, String email, String name) {
        logger.info("Upserting OAuth user with Google ID: {}", googleId);

        Optional<User> optional = userRepository.findByGoogleId(googleId);
        User user = optional.orElseGet(() -> {
            logger.info("No user found for Google ID: {} – creating new user", googleId);
            return new User();
        });

        user.setGoogleId(googleId);
        user.setEmail(email);

        if (user.getName() == null && name != null && !name.trim().isEmpty()) {
            user.setName(name.trim());
            logger.info("Assigned new name '{}' to Google user", name);
        }

        User saved = userRepository.save(user);
        logger.info("Saved OAuth user: {}", saved);
        return saved;
    }
}