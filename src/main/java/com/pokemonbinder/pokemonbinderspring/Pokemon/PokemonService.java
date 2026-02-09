package com.pokemonbinder.pokemonbinderspring.Pokemon;

import java.util.List;
import java.util.Optional;

public interface PokemonService {
    boolean cardExists(String set, String name);
    PokemonCard addCard(PokemonCard card);
    void deleteCard(String set, String name);
    List<PokemonCard> getAllCards();
    Optional<PokemonCard> findBySetAndName(String set, String name);
    PokemonCard updateCard(PokemonCard updated);
    List<PokemonCard> searchByName(String name);
    List<PokemonCard> searchBySet(String set);








}