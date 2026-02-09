package com.pokemonbinder.pokemonbinderspring.Binder;

import com.pokemonbinder.pokemonbinderspring.Pokemon.PokemonCard;
import com.pokemonbinder.pokemonbinderspring.Pokemon.PokemonRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BinderServiceImpl implements BinderService {

    private static final Logger log = LoggerFactory.getLogger(BinderServiceImpl.class);

    private final BinderRepository binderRepo;
    private final PokemonRepository pokemonRepo;

    public BinderServiceImpl(BinderRepository binderRepo, PokemonRepository pokemonRepo) {
        this.binderRepo = binderRepo;
        this.pokemonRepo = pokemonRepo;
    }

    @Override
    public List<UserBinder> getBinder(String user) {
        log.info("Fetching all binders for user '{}'", user);
        return binderRepo.findByUser(user);
    }

    @Override
    public List<UserBinder> getAllBinders() {
        log.info("Fetching all binders for all users");
        return binderRepo.findAll();
    }

    @Override
    public void createBinder(String user, String binderName) {
        log.info("Creating binder '{}' for user '{}'", binderName, user);
        boolean exists = !binderRepo.findByUserAndBinderName(user, binderName).isEmpty();
        if (exists) {
            log.warn("Binder '{}' already exists for user '{}'", binderName, user);
            throw new IllegalStateException("Binder already exists for user");
        }
        UserBinder binder = new UserBinder();
        binder.setUser(user);
        binder.setBinderName(binderName);
        binder.setQuantity(0);
        binderRepo.save(binder);
        log.info("Binder '{}' created for user '{}'", binderName, user);
    }

    @Override
    public void addCardToBinder(String user, String cardSet, String cardName, int quantity, String binderName) {
        log.info("Adding card '{} [{}]' to binder '{}' for user '{}'", cardName, cardSet, binderName, user);

        List<UserBinder> userBinders = binderRepo.findByUserAndBinderName(user, binderName);
        if (userBinders.isEmpty()) {
            log.warn("Binder '{}' does not exist for user '{}'", binderName, user);
            throw new IllegalStateException("Binder does not exist for user. Create it first.");
        }

        Optional<PokemonCard> card = pokemonRepo.findBySetAndName(cardSet, cardName);
        if (card.isEmpty()) {
            log.error("Card '{}' [{}] does not exist in master table", cardName, cardSet);
            throw new IllegalArgumentException("Card does not exist in PokemonCards table");
        }

        String setNumber = card.get().getSetNumber();

        Optional<UserBinder> existing = userBinders.stream()
                .filter(b -> cardSet.equals(b.getCardSet()) &&
                        setNumber.equals(b.getSetNumber()) &&
                        cardName.equals(b.getCardName()))
                .findFirst();

        if (existing.isPresent()) {
            UserBinder binderCard = existing.get();
            binderCard.setQuantity(binderCard.getQuantity() + quantity);
            binderRepo.save(binderCard);
            log.info("Increased quantity of '{}' in binder '{}'", cardName, binderName);
        } else {
            UserBinder entry = new UserBinder();
            entry.setUser(user);
            entry.setCardSet(cardSet);
            entry.setSetNumber(setNumber);
            entry.setCardName(cardName);
            entry.setQuantity(quantity);
            entry.setBinderName(binderName);
            binderRepo.save(entry);
            log.info("New card '{}' added to binder '{}'", cardName, binderName);
        }
    }

    @Override
    public void renameBinder(String user, String oldName, String newName) {
        log.info("Renaming binder '{}' to '{}' for user '{}'", oldName, newName, user);
        List<UserBinder> binders = binderRepo.findByUserAndBinderName(user, oldName);
        if (binders.isEmpty()) {
            log.warn("Binder '{}' not found for user '{}'", oldName, user);
            throw new IllegalArgumentException("Binder does not exist for user.");
        }
        for (UserBinder binder : binders) {
            binder.setBinderName(newName);
        }
        binderRepo.saveAll(binders);
        log.info("Binder renamed successfully");
    }

    @Override
    public void renameBinderOwner(String oldName, String newName) {
        log.info("Renaming binder owner from '{}' to '{}'", oldName, newName);
        List<UserBinder> userBinders = binderRepo.findByUser(oldName);
        for (UserBinder binder : userBinders) {
            binder.setUser(newName);
        }
        binderRepo.saveAll(userBinders);
        log.info("Binder owner updated");
    }

    @Override
    public List<String> getBinderNamesForUser(String user) {
        log.info("Getting distinct binder names for user '{}'", user);
        return binderRepo.findDistinctBinderNamesByUser(user);
    }

    @Override
    public List<UserBinder> getBinderByName(String user, String binderName) {
        log.info("Fetching binder '{}' for user '{}'", binderName, user);
        return binderRepo.findByUserAndBinderName(user, binderName);
    }

    @Override
    public List<UserBinder> searchCardsByName(String user, String cardName) {
        log.info("Searching for cards with name '{}' in user '{}' binders", cardName, user);
        return binderRepo.findByUserAndCardNameContainingIgnoreCase(user, cardName);
    }

    @Override
    public List<UserBinder> searchBindersByName(String user, String binderName) {
        log.info("Searching for binders with name '{}' for user '{}'", binderName, user);
        return binderRepo.findByUserAndBinderNameContainingIgnoreCase(user, binderName);
    }

    @Override
    public void updateCardQuantity(String user, String cardSet, String setNumber, String cardName, int quantity, String binderName) {
        log.info("Updating quantity of card '{} [{}]' in binder '{}' for user '{}'", cardName, cardSet, binderName, user);
        List<UserBinder> binders = binderRepo.findByUserAndBinderName(user, binderName);
        binders.stream()
                .filter(b -> cardSet.equals(b.getCardSet()) && setNumber.equals(b.getSetNumber()) && cardName.equals(b.getCardName()))
                .findFirst()
                .ifPresent(b -> {
                    b.setQuantity(quantity);
                    binderRepo.save(b);
                    log.info("Card quantity updated");
                });
    }

    @Override
    @Transactional
    public void deleteBinder(String user, String binderName) {
        log.info("Deleting binder '{}' for user '{}'", binderName, user);
        binderRepo.deleteByUserAndBinderName(user, binderName);
    }

    @Override
    @Transactional
    public void removeCardFromBinder(String user, String binderName, String cardSet, String setNumber, String cardName) {
        log.info("Removing card '{} [{}]' from binder '{}' for user '{}'", cardName, cardSet, binderName, user);
        binderRepo.deleteByUserAndBinderNameAndCardSetAndSetNumberAndCardName(user, binderName, cardSet, setNumber, cardName);
    }

    @Override
    public boolean cardExistsInMaster(String cardSet, String setNumber, String cardName) {
        log.debug("Checking if card '{} [{}]' exists in master", cardName, cardSet);
        return pokemonRepo.existsBySetAndSetNumberAndName(cardSet, setNumber, cardName);
    }

    @Override
    public void removeCardFromAllBinders(String set, String name) {
        log.warn("Removing all instances of card '{}' in set '{}'", name, set);
        List<UserBinder> all = binderRepo.findAll();
        for (UserBinder ub : all) {
            if (name.equalsIgnoreCase(ub.getCardName()) && set.equalsIgnoreCase(ub.getCardSet())) {
                binderRepo.delete(ub);
                log.debug("Deleted card '{}' from user '{}'", name, ub.getUser());
            }
        }
    }
}
