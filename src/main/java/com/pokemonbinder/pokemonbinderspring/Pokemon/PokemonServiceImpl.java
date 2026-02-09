package com.pokemonbinder.pokemonbinderspring.Pokemon;

import com.pokemonbinder.pokemonbinderspring.Binder.BinderService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PokemonServiceImpl implements PokemonService {

    private static final Logger log = LoggerFactory.getLogger(PokemonServiceImpl.class);

    private final PokemonRepository repo;
    private final BinderService binderService;

    public PokemonServiceImpl(PokemonRepository repo, BinderService binderService) {
        this.repo = repo;
        this.binderService = binderService;
    }

    public boolean cardExists(String set, String name) {
        boolean exists = repo.existsBySetAndName(set, name);
        log.debug("Card exists check: set='{}', name='{}' → {}", set, name, exists);
        return exists;
    }

    public PokemonCard addCard(PokemonCard card) {
        log.info("Adding new card: set='{}', name='{}'", card.getSet(), card.getName());
        return repo.save(card);
    }

    @Transactional
    public void deleteCard(String set, String name) {
        log.info("Deleting card: set='{}', name='{}'", set, name);
        repo.deleteBySetAndName(set, name);
        binderService.removeCardFromAllBinders(set, name);
    }

    public List<PokemonCard> getAllCards() {
        log.info("Fetching all cards from repository");
        return repo.findAll();
    }

    @Override
    public List<PokemonCard> searchBySet(String set) {
        log.info("Searching cards by set='{}'", set);
        return repo.findBySetContainingIgnoreCase(set);
    }

    public Optional<PokemonCard> findBySetAndName(String set, String name) {
        log.debug("Searching for card by set='{}', name='{}'", set, name);
        return repo.findBySetAndName(set, name);
    }

    @Override
    public List<PokemonCard> searchByName(String name) {
        log.info("Searching cards by name='{}'", name);
        return repo.findByNameContainingIgnoreCase(name);
    }

    public PokemonCard updateCard(PokemonCard updated) {
        log.info("Attempting to update card: set='{}', name='{}'", updated.getSet(), updated.getName());
        Optional<PokemonCard> existing = repo.findBySetAndName(updated.getSet(), updated.getName());
        return existing.map(card -> {
            card.setSetNumber(updated.getSetNumber());
            card.setType(updated.getType());
            card.setRarity(updated.getRarity());
            card.setAbilities(updated.getAbilities());
            card.setAttacks(updated.getAttacks());
            card.setWeakness(updated.getWeakness());
            card.setResistance(updated.getResistance());
            card.setRetreatCost(updated.getRetreatCost());
            card.setCondition(updated.getCondition());
            card.setQuantity(updated.getQuantity());
            card.setHp(updated.getHp());
            log.info("Successfully updated card: set='{}', name='{}'", card.getSet(), card.getName());
            return repo.save(card);
        }).orElseGet(() -> {
            log.warn("Card not found for update: set='{}', name='{}'", updated.getSet(), updated.getName());
            return null;
        });
    }
}
