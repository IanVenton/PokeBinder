package com.pokemonbinder.pokemonbinderspring.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByName(String name);
    Optional<User> findByUserId(String userId);
    Optional<User> findByGoogleId(String googleId);
    Optional<User> findByEmailOrGoogleId(String email, String googleId);

    boolean existsByName(String name);

    void deleteByName(String name);
    void deleteByUserId(String userId);
}
