package com.pokemonbinder.pokemonbinderspring.Binder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BinderRepository extends JpaRepository<UserBinder, Long> {
    List<UserBinder> findByUser(String user);
    List<UserBinder> findByUserAndBinderName(String user, String binderName);
    void deleteByUserAndBinderName(String user, String binderName);
    void deleteByUserAndBinderNameAndCardSetAndSetNumberAndCardName(String user, String binderName, String cardSet, String setNumber, String cardName);
    boolean existsByCardSetAndSetNumberAndCardName(String cardSet, String setNumber, String cardName);
    List<UserBinder> findByUserAndCardNameContainingIgnoreCase(String user, String cardName);
    List<UserBinder> findByUserAndBinderNameContainingIgnoreCase(String user, String binderName);
    @Query("SELECT DISTINCT b.binderName FROM UserBinder b WHERE b.user = :user")
    List<String> findDistinctBinderNamesByUser(@Param("user") String user);
}
