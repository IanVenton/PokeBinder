package com.pokemonbinder.pokemonbinderspring.Binder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/binder")
@CrossOrigin(origins = "http://localhost:5173")
public class BinderController {

    private static final Logger log = LoggerFactory.getLogger(BinderController.class);

    @Autowired
    private BinderRepository binderRepository;

    /**
     * Get all binders for a user
     * Returns grouped binder names with card counts
     */
    @GetMapping("/{username}")
    public ResponseEntity<?> getUserBinders(@PathVariable String username) {
        log.info("Fetching binders for user: {}", username);

        try {
            List<UserBinder> allBinderEntries = binderRepository.findByUser(username);

            if (allBinderEntries.isEmpty()) {
                log.info("No binders found for user: {}", username);
                return ResponseEntity.ok(Collections.emptyList());
            }

            // Group by binder name and count cards
            Map<String, Long> binderCounts = allBinderEntries.stream()
                    .filter(b -> b.getBinderName() != null && !b.getBinderName().isEmpty())
                    .collect(Collectors.groupingBy(
                            UserBinder::getBinderName,
                            Collectors.counting()
                    ));

            // Create response with binder summaries
            List<Map<String, Object>> binderSummaries = binderCounts.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> summary = new HashMap<>();
                        summary.put("binderName", entry.getKey());
                        summary.put("cardCount", entry.getValue());
                        summary.put("user", username);
                        return summary;
                    })
                    .sorted((a, b) -> ((String)a.get("binderName")).compareToIgnoreCase((String)b.get("binderName")))
                    .collect(Collectors.toList());

            log.info("Found {} binders for user: {}", binderSummaries.size(), username);
            return ResponseEntity.ok(binderSummaries);

        } catch (Exception e) {
            log.error("Error fetching binders for user {}: {}", username, e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch binders: " + e.getMessage()));
        }
    }

    /**
     * Get all cards in a specific binder
     */
    @GetMapping("/{username}/{binderName}")
    public ResponseEntity<?> getBinderCards(
            @PathVariable String username,
            @PathVariable String binderName) {

        log.info("Fetching cards from binder '{}' for user: {}", binderName, username);

        try {
            List<UserBinder> cards = binderRepository.findByUserAndBinderName(username, binderName);

            if (cards.isEmpty()) {
                log.warn("Binder '{}' not found for user: {}", binderName, username);
                return ResponseEntity.status(404)
                        .body(Map.of("error", "Binder not found"));
            }

            log.info("Found {} cards in binder '{}'", cards.size(), binderName);
            return ResponseEntity.ok(cards);

        } catch (Exception e) {
            log.error("Error fetching binder cards: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch binder: " + e.getMessage()));
        }
    }

    /**
     * Create a new binder
     */
    @PostMapping("/add")
    public ResponseEntity<?> createBinder(@RequestBody Map<String, String> request) {
        String username = request.get("user");
        String binderName = request.get("binderName");

        // Also check snake_case for compatibility
        if (binderName == null) {
            binderName = request.get("binder_name");
        }

        log.info("Creating binder '{}' for user: {}", binderName, username);

        if (username == null || binderName == null || binderName.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing username or binderName"));
        }

        try {
            // Check if binder already exists
            List<UserBinder> existing = binderRepository.findByUserAndBinderName(username, binderName);
            if (!existing.isEmpty()) {
                log.warn("Binder '{}' already exists for user: {}", binderName, username);
                return ResponseEntity.status(409)
                        .body(Map.of("error", "Binder already exists"));
            }

            // Create empty binder entry
            UserBinder newBinder = new UserBinder();
            newBinder.setUser(username);
            newBinder.setBinderName(binderName);
            newBinder.setQuantity(0);
            binderRepository.save(newBinder);

            log.info("Successfully created binder '{}' for user: {}", binderName, username);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Binder created successfully");
            response.put("binderName", binderName);
            response.put("user", username);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error creating binder: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to create binder: " + e.getMessage()));
        }
    }

    /**
     * Rename a binder
     */
    @PutMapping("/rename")
    public ResponseEntity<?> renameBinder(@RequestBody Map<String, String> request) {
        String username = request.get("user");
        String oldName = request.get("oldBinderName");
        String newName = request.get("newBinderName");

        // Also check snake_case
        if (oldName == null) oldName = request.get("old_binder_name");
        if (newName == null) newName = request.get("new_binder_name");

        log.info("Renaming binder from '{}' to '{}' for user: {}", oldName, newName, username);

        if (username == null || oldName == null || newName == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing required fields"));
        }

        try {
            List<UserBinder> bindersToRename = binderRepository.findByUserAndBinderName(username, oldName);

            if (bindersToRename.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("error", "Binder not found"));
            }

            // Rename all entries in this binder
            String finalNewName = newName;
            bindersToRename.forEach(binder -> binder.setBinderName(finalNewName));
            binderRepository.saveAll(bindersToRename);

            log.info("Successfully renamed binder from '{}' to '{}'", oldName, newName);

            return ResponseEntity.ok(Map.of(
                    "message", "Binder renamed successfully",
                    "oldName", oldName,
                    "newName", newName
            ));

        } catch (Exception e) {
            log.error("Error renaming binder: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to rename binder: " + e.getMessage()));
        }
    }

    /**
     * Delete a binder and all its cards
     */
    @DeleteMapping("/{username}/{binderName}")
    public ResponseEntity<?> deleteBinder(
            @PathVariable String username,
            @PathVariable String binderName) {

        log.info("Deleting binder '{}' for user: {}", binderName, username);

        try {
            List<UserBinder> bindersToDelete = binderRepository.findByUserAndBinderName(username, binderName);

            if (bindersToDelete.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("error", "Binder not found"));
            }

            binderRepository.deleteAll(bindersToDelete);

            log.info("Successfully deleted binder '{}' ({} cards)", binderName, bindersToDelete.size());

            return ResponseEntity.ok(Map.of(
                    "message", "Binder deleted successfully",
                    "binderName", binderName,
                    "cardsDeleted", bindersToDelete.size()
            ));

        } catch (Exception e) {
            log.error("Error deleting binder: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to delete binder: " + e.getMessage()));
        }
    }

    /**
     * Add a card to a binder
     */
    @PostMapping("/{username}/{binderName}/add-card")
    public ResponseEntity<?> addCardToBinder(
            @PathVariable String username,
            @PathVariable String binderName,
            @RequestBody Map<String, Object> request) {

        String cardName = (String) request.get("name");
        String cardSet = (String) request.get("set");
        String setNumber = (String) request.get("setNumber");

        // Handle quantity safely with better error handling
        int quantity = 1;
        if (request.get("quantity") != null) {
            try {
                Object qtyObj = request.get("quantity");
                if (qtyObj instanceof Integer) {
                    quantity = (Integer) qtyObj;
                } else if (qtyObj instanceof String) {
                    quantity = Integer.parseInt((String) qtyObj);
                } else {
                    quantity = Integer.parseInt(qtyObj.toString());
                }
            } catch (NumberFormatException e) {
                log.warn("Invalid quantity format: {}, using default of 1", request.get("quantity"));
            }
        }

        log.info("Adding card '{}' to binder '{}' for user: {}", cardName, binderName, username);

        if (cardName == null || cardSet == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing card name or set"));
        }

        try {
            // Check if card already exists in this binder
            List<UserBinder> existingCards = binderRepository.findByUserAndBinderName(username, binderName);

            Optional<UserBinder> existing = existingCards.stream()
                    .filter(card -> cardName.equals(card.getCardName()) && cardSet.equals(card.getCardSet()))
                    .findFirst();

            if (existing.isPresent()) {
                // Update quantity
                UserBinder card = existing.get();
                card.setQuantity(card.getQuantity() + quantity);
                binderRepository.save(card);

                return ResponseEntity.ok(Map.of(
                        "message", "Card quantity updated",
                        "card", card
                ));
            } else {
                // Add new card
                UserBinder newCard = new UserBinder();
                newCard.setUser(username);
                newCard.setBinderName(binderName);
                newCard.setCardName(cardName);
                newCard.setCardSet(cardSet);
                newCard.setSetNumber(setNumber);
                newCard.setQuantity(quantity);
                binderRepository.save(newCard);

                return ResponseEntity.ok(Map.of(
                        "message", "Card added to binder",
                        "card", newCard
                ));
            }

        } catch (Exception e) {
            log.error("Error adding card to binder: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to add card: " + e.getMessage()));
        }
    }

    /**
     * Get distinct binder names for a user
     */
    @GetMapping("/{username}/names")
    public ResponseEntity<?> getBinderNames(@PathVariable String username) {
        log.info("Fetching binder names for user: {}", username);

        try {
            List<String> binderNames = binderRepository.findDistinctBinderNamesByUser(username);

            log.info("Found {} distinct binder names for user: {}", binderNames.size(), username);
            return ResponseEntity.ok(binderNames);

        } catch (Exception e) {
            log.error("Error fetching binder names: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch binder names: " + e.getMessage()));
        }
    }
}