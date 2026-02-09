// File: src/main/java/com/pokemonbinder/pokemonbinderspring/Pokemon/PokemonRepository.java

package com.pokemonbinder.pokemonbinderspring.Pokemon;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PokemonRepository extends JpaRepository<PokemonCard, Long> {

    boolean existsBySetAndName(String set, String name);

    Optional<PokemonCard> findBySetAndName(String set, String name);

    void deleteBySetAndName(String set, String name);

    List<PokemonCard> findByNameContainingIgnoreCase(String name);

    List<PokemonCard> findBySetContainingIgnoreCase(String set);

    boolean existsBySetAndSetNumberAndName(String set, String setNumber, String name); // ➡️ ADDED
}
