package com.pokemonbinder.pokemonbinderspring.Pokemon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/cards")
public class PokemonController {

    private static final Logger log = LoggerFactory.getLogger(PokemonController.class);

    private final PokemonService service;

    public PokemonController(PokemonService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<String>> listCardEndpoints() {
        log.info("Listing all card-related endpoints");
        return ResponseEntity.ok(List.of(
                "GET    /cards/all                           → List all cards",
                "GET    /cards/set/{set}/name/{name}         → Get a card by set and name",
                "GET    /cards/{value}                        → Search cards by name or set (combined)",
                "GET    /cards/search?name=NAME               → Search cards by name",
                "POST   /cards                                → Add a card via JSON body",
                "POST   /cards/add?set=SET&name=NAME...       → Add card via URL parameters",
                "PUT    /cards/edit                           → Edit a card using parameters",
                "DELETE /cards/set/{set}/name/{name}          → Delete a card by set and name"
        ));
    }

    @GetMapping("/all")
    public List<PokemonCard> getAllCards() {
        log.info("Fetching all cards");
        return service.getAllCards();
    }

    @GetMapping("/set/{set}/name/{name}")
    public ResponseEntity<PokemonCard> getCardBySetAndName(@PathVariable String set, @PathVariable String name) {
        log.info("Fetching card by set='{}', name='{}'", set, name);
        return service.findBySetAndName(set, name)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Card not found: set='{}', name='{}'", set, name);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<?> addCardJson(@RequestBody PokemonCard card) {
        log.info("Attempting to add card via JSON: {}", card.getName());
        if (card.getSet() == null || card.getName() == null) {
            log.warn("Missing required fields in card JSON");
            return ResponseEntity.badRequest().body("{\"error\": \"Set and Name are required\"}");
        }
        if (service.cardExists(card.getSet(), card.getName())) {
            log.warn("Card already exists: set='{}', name='{}'", card.getSet(), card.getName());
            return ResponseEntity.status(409).body("{\"error\": \"Card already exists\"}");
        }
        return ResponseEntity.status(201).body(service.addCard(card));
    }

    @PostMapping("/add")
    public ResponseEntity<?> addCardByParams(
            @RequestParam String set,
            @RequestParam String name,
            @RequestParam(required = false) String setNumber,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String rarity,
            @RequestParam(required = false) String abilities,
            @RequestParam(required = false) String attacks,
            @RequestParam(required = false) String weakness,
            @RequestParam(required = false) String resistance,
            @RequestParam(required = false) String retreatCost,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) String hp,
            @RequestParam(defaultValue = "1") int quantity
    ) {
        log.info("Adding card via params: set='{}', name='{}'", set, name);

        if (service.cardExists(set, name)) {
            log.warn("Card already exists: set='{}', name='{}'", set, name);
            return ResponseEntity.status(409).body("{\"error\": \"Card already exists\"}");
        }

        PokemonCard card = new PokemonCard();
        card.setSet(set);
        card.setName(name);
        card.setSetNumber(setNumber);
        card.setType(type);
        card.setRarity(rarity);
        card.setAbilities(abilities);
        card.setAttacks(attacks);
        card.setWeakness(weakness);
        card.setResistance(resistance);
        card.setRetreatCost(retreatCost);
        card.setCondition(condition);
        card.setQuantity(quantity);
        card.setHp(hp);

        return ResponseEntity.status(201).body(service.addCard(card));
    }

    @PutMapping("/edit")
    public ResponseEntity<?> updateCardViaParams(
            @RequestParam String set,
            @RequestParam String name,
            @RequestParam(required = false) String setNumber,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String rarity,
            @RequestParam(required = false) String abilities,
            @RequestParam(required = false) String attacks,
            @RequestParam(required = false) String weakness,
            @RequestParam(required = false) String resistance,
            @RequestParam(required = false) String retreatCost,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) String hp,
            @RequestParam(required = false) Integer quantity
    ) {
        log.info("Editing card: set='{}', name='{}'", set, name);
        Optional<PokemonCard> optCard = service.findBySetAndName(set, name);
        if (optCard.isEmpty()) {
            log.warn("Card not found for update: set='{}', name='{}'", set, name);
            return ResponseEntity.status(404).body("{\"error\": \"Card not found\"}");
        }

        PokemonCard card = optCard.get();
        if (setNumber != null) card.setSetNumber(setNumber);
        if (type != null) card.setType(type);
        if (rarity != null) card.setRarity(rarity);
        if (abilities != null) card.setAbilities(abilities);
        if (attacks != null) card.setAttacks(attacks);
        if (weakness != null) card.setWeakness(weakness);
        if (resistance != null) card.setResistance(resistance);
        if (retreatCost != null) card.setRetreatCost(retreatCost);
        if (condition != null) card.setCondition(condition);
        if (quantity != null) card.setQuantity(quantity);
        if (hp != null) card.setHp(hp);

        return ResponseEntity.ok(service.updateCard(card));
    }

    @GetMapping("/{value}")
    public ResponseEntity<List<PokemonCard>> getCardsByNameOrSet(@PathVariable String value) {
        log.info("Searching cards by fuzzy value='{}'", value);
        List<PokemonCard> byName = service.searchByName(value);
        List<PokemonCard> bySet = service.searchBySet(value);

        Set<PokemonCard> combined = new HashSet<>(byName);
        combined.addAll(bySet);

        return ResponseEntity.ok(new ArrayList<>(combined));
    }

    @GetMapping("/search")
    public ResponseEntity<List<PokemonCard>> searchByName(@RequestParam String name) {
        log.info("Searching cards by name='{}'", name);
        List<PokemonCard> results = service.searchByName(name);
        return ResponseEntity.ok(results);
    }

    @DeleteMapping("/set/{set}/name/{name}")
    public ResponseEntity<?> deleteCardBySetAndName(@PathVariable String set, @PathVariable String name) {
        log.info("Deleting card: set='{}', name='{}'", set, name);
        if (!service.cardExists(set, name)) {
            log.warn("Card not found for deletion: set='{}', name='{}'", set, name);
            return ResponseEntity.status(404).body("{\"error\": \"Card not found\"}");
        }
        service.deleteCard(set, name);
        return ResponseEntity.ok("{\"message\": \"Card deleted\"}");
    }
}
