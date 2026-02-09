package com.pokemonbinder.pokemonbinderspring.Pokemon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for managing Pokemon TCG database population
 */
@RestController
@RequestMapping("/admin/tcg")
public class PokemonTCGAdminController {

    private static final Logger log = LoggerFactory.getLogger(PokemonTCGAdminController.class);

    private final PokemonTCGDataLoader dataLoader;
    private final PokemonSampleDataLoader sampleDataLoader;
    private final PokemonBulkImporter bulkImporter;
    private final PokemonRepository pokemonRepository;

    public PokemonTCGAdminController(PokemonTCGDataLoader dataLoader,
                                     PokemonSampleDataLoader sampleDataLoader,
                                     PokemonBulkImporter bulkImporter,
                                     PokemonRepository pokemonRepository) {
        this.dataLoader = dataLoader;
        this.sampleDataLoader = sampleDataLoader;
        this.bulkImporter = bulkImporter;
        this.pokemonRepository = pokemonRepository;
    }

    /**
     * RECOMMENDED: Import ALL cards from GitHub (fast and reliable!)
     * POST /admin/tcg/bulk-import
     */
    @PostMapping("/bulk-import")
    public ResponseEntity<?> bulkImport() {
        log.info("Bulk import triggered from GitHub repository");

        try {
            long beforeCount = pokemonRepository.count();
            int imported = bulkImporter.importAllSets();
            long afterCount = pokemonRepository.count();

            return ResponseEntity.ok(Map.of(
                    "message", "Bulk import completed successfully!",
                    "cardsImported", imported,
                    "totalCards", afterCount,
                    "previousTotal", beforeCount,
                    "source", "Pokemon TCG Data GitHub Repository",
                    "note", "This is the FASTEST way to get all cards!"
            ));
        } catch (Exception e) {
            log.error("Bulk import failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "error", "Bulk import failed: " + e.getMessage(),
                            "suggestion", "Try POST /admin/tcg/load-sample for test data"
                    ));
        }
    }

    /**
     * Load from Pokemon TCG API (slow, may timeout)
     * POST /admin/tcg/load
     */
    @PostMapping("/load")
    public ResponseEntity<?> loadAllCards() {
        log.info("Manual TCG data load triggered (API method)");

        try {
            long beforeCount = pokemonRepository.count();
            dataLoader.loadAllCards();
            long afterCount = pokemonRepository.count();
            long added = afterCount - beforeCount;

            return ResponseEntity.ok(Map.of(
                    "message", "Pokemon TCG data loaded successfully",
                    "cardsAdded", added,
                    "totalCards", afterCount,
                    "source", "Pokemon TCG API"
            ));
        } catch (Exception e) {
            log.error("Failed to load TCG data from API: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "error", "API failed: " + e.getMessage(),
                            "suggestion", "Use POST /admin/tcg/bulk-import instead (much faster!)"
                    ));
        }
    }

    /**
     * Load sample/test cards (20 cards for quick testing)
     * POST /admin/tcg/load-sample
     */
    @PostMapping("/load-sample")
    public ResponseEntity<?> loadSampleCards() {
        log.info("Loading sample Pokemon cards");

        try {
            long beforeCount = pokemonRepository.count();

            if (beforeCount > 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "error", "Database already contains cards",
                                "currentCount", beforeCount,
                                "suggestion", "Clear database first with DELETE /admin/tcg/clear"
                        ));
            }

            sampleDataLoader.loadSampleCards();
            long afterCount = pokemonRepository.count();

            return ResponseEntity.ok(Map.of(
                    "message", "Sample Pokemon cards loaded successfully",
                    "cardsAdded", afterCount,
                    "totalCards", afterCount,
                    "source", "Sample Data",
                    "note", "For ALL cards, use POST /admin/tcg/bulk-import"
            ));
        } catch (Exception e) {
            log.error("Failed to load sample data: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to load sample data: " + e.getMessage()));
        }
    }

    /**
     * Get database statistics
     * GET /admin/tcg/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getDatabaseStats() {
        long totalCards = pokemonRepository.count();

        String status;
        String recommendation;
        if (totalCards == 0) {
            status = "empty";
            recommendation = "Use POST /admin/tcg/bulk-import to load all cards (FASTEST!)";
        } else if (totalCards < 100) {
            status = "sample data only";
            recommendation = "Use POST /admin/tcg/bulk-import for the complete database";
        } else if (totalCards < 10000) {
            status = "partial";
            recommendation = "Use POST /admin/tcg/bulk-import to load remaining cards";
        } else {
            status = "fully populated";
            recommendation = "Database is complete!";
        }

        return ResponseEntity.ok(Map.of(
                "totalCards", totalCards,
                "databaseStatus", status,
                "recommendation", recommendation,
                "endpoints", Map.of(
                        "bulkImport", "POST /admin/tcg/bulk-import (RECOMMENDED - loads all cards fast!)",
                        "loadFromAPI", "POST /admin/tcg/load (slower, may timeout)",
                        "loadSample", "POST /admin/tcg/load-sample (20 test cards)",
                        "clear", "DELETE /admin/tcg/clear"
                )
        ));
    }

    /**
     * Clear all cards from database
     * DELETE /admin/tcg/clear
     */
    @DeleteMapping("/clear")
    public ResponseEntity<?> clearDatabase() {
        log.warn("Database clear operation triggered");

        try {
            long count = pokemonRepository.count();
            pokemonRepository.deleteAll();

            return ResponseEntity.ok(Map.of(
                    "message", "Database cleared successfully",
                    "cardsDeleted", count
            ));
        } catch (Exception e) {
            log.error("Failed to clear database: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to clear database: " + e.getMessage()));
        }
    }
}