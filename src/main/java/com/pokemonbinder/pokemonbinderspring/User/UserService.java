package com.pokemonbinder.pokemonbinderspring.User;

import java.util.List;
import java.util.Optional;


public interface UserService {
    User createUser(User user);
    List<User> getAllUsers();
    Optional<User> getUserByUserId(String userId);
    Optional<User> getUserByName(String name);
    boolean userExists(String name);
    void deleteByUserId(String userId);
    void deleteByName(String name);
    User updateUser(User user);
    User getByNameOrThrow(String name);
    User upsertOAuthUser(String googleId, String email, String name);

}
