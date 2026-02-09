package com.pokemonbinder.pokemonbinderspring.Pokemon;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Bulk imports Pokemon cards from the official Pokemon TCG Data GitHub repository
 * This is MUCH faster and more reliable than the API
 *
 * Data source: https://github.com/PokemonTCG/pokemon-tcg-data
 */
@Service
public class PokemonBulkImporter {

    private static final Logger log = LoggerFactory.getLogger(PokemonBulkImporter.class);

    // GitHub raw content URLs for all sets
    private static final String GITHUB_BASE = "https://raw.githubusercontent.com/PokemonTCG/pokemon-tcg-data/master/cards/en/";

    // List of all Pokemon TCG sets (abbreviated list - add more as needed)
    private static final String[] SETS = {
            "base1", "base2", "base3", "base4", "base5",
            "gym1", "gym2", "neo1", "neo2", "neo3", "neo4",
            "ecard1", "ecard2", "ecard3",
            "ex1", "ex2", "ex3", "ex4", "ex5", "ex6", "ex7", "ex8", "ex9", "ex10", "ex11", "ex12", "ex13", "ex14", "ex15", "ex16",
            "dp1", "dp2", "dp3", "dp4", "dp5", "dp6", "dp7",
            "pl1", "pl2", "pl3", "pl4",
            "hgss1", "hgss2", "hgss3", "hgss4",
            "col1",
            "bw1", "bw2", "bw3", "bw4", "bw5", "bw6", "bw7", "bw8", "bw9", "bw10", "bw11",
            "xy0", "xy1", "xy2", "xy3", "xy4", "xy5", "xy6", "xy7", "xy8", "xy9", "xy10", "xy11", "xy12",
            "sm1", "sm2", "sm3", "sm35", "sm4", "sm5", "sm6", "sm7", "sm75", "sm8", "sm9", "sm10", "sm11", "sm115", "sm12",
            "swsh1", "swsh2", "swsh3", "swsh35", "swsh4", "swsh45", "swsh5", "swsh6", "swsh7", "swsh8", "swsh9", "swsh10", "swsh11", "swsh12", "swsh125",
            "sv1", "sv2", "sv3", "sv35", "sv4", "sv5", "sv6", "sv7"
    };

    private final PokemonRepository pokemonRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public PokemonBulkImporter(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Imports all Pokemon cards from GitHub repository
     * This is MUCH faster than the API!
     */
    public int importAllSets() {
        log.info("Starting bulk import from Pokemon TCG Data GitHub repository...");
        int totalImported = 0;
        int successfulSets = 0;
        int failedSets = 0;

        for (String setId : SETS) {
            try {
                log.info("Importing set: {}", setId);
                int imported = importSet(setId);
                totalImported += imported;
                successfulSets++;
                log.info("✓ Set {} complete: {} cards imported", setId, imported);

                // Small delay to be respectful to GitHub
                Thread.sleep(100);
            } catch (Exception e) {
                failedSets++;
                log.warn("✗ Failed to import set {}: {}", setId, e.getMessage());
            }
        }

        log.info("========================================");
        log.info("Bulk import complete!");
        log.info("Total cards imported: {}", totalImported);
        log.info("Successful sets: {}", successfulSets);
        log.info("Failed sets: {}", failedSets);
        log.info("========================================");

        return totalImported;
    }

    /**
     * Imports a single set from GitHub
     */
    private int importSet(String setId) {
        String url = GITHUB_BASE + setId + ".json";

        try {
            // Download the JSON file
            String jsonContent = restTemplate.getForObject(url, String.class);
            if (jsonContent == null) {
                throw new RuntimeException("No data returned");
            }

            // Parse JSON
            JsonNode root = objectMapper.readTree(jsonContent);

            // The GitHub data has the array directly
            if (!root.isArray()) {
                throw new RuntimeException("Expected JSON array");
            }

            List<PokemonCard> cardsToSave = new ArrayList<>();

            for (JsonNode cardNode : root) {
                try {
                    PokemonCard card = parseCard(cardNode, setId);

                    // Check if card already exists
                    if (!pokemonRepository.existsBySetAndSetNumberAndName(
                            card.getSet(),
                            card.getSetNumber(),
                            card.getName())) {
                        cardsToSave.add(card);
                    }
                } catch (Exception e) {
                    log.debug("Failed to parse card in set {}: {}", setId, e.getMessage());
                }
            }

            // Batch save
            if (!cardsToSave.isEmpty()) {
                pokemonRepository.saveAll(cardsToSave);
            }

            return cardsToSave.size();

        } catch (Exception e) {
            throw new RuntimeException("Failed to import set " + setId + ": " + e.getMessage(), e);
        }
    }

    /**
     * Parses a card from GitHub JSON format
     */
    private PokemonCard parseCard(JsonNode cardNode, String setId) {
        PokemonCard card = new PokemonCard();

        // Required fields
        card.setName(cardNode.path("name").asText());
        card.setSet(setId);
        card.setSetNumber(cardNode.path("number").asText());

        // Optional fields
        card.setType(extractTypes(cardNode.path("types")));
        card.setRarity(cardNode.path("rarity").asText(null));
        card.setAbilities(extractAbilities(cardNode.path("abilities")));
        card.setAttacks(extractAttacks(cardNode.path("attacks")));
        card.setWeakness(extractWeaknesses(cardNode.path("weaknesses")));
        card.setResistance(extractResistances(cardNode.path("resistances")));
        card.setRetreatCost(extractRetreatCost(cardNode.path("retreatCost")));
        card.setHp(cardNode.path("hp").asText(null));

        // Image URLs
        JsonNode imagesNode = cardNode.path("images");
        if (!imagesNode.isMissingNode()) {
            card.setImageUrlSmall(imagesNode.path("small").asText(null));
            card.setImageUrlLarge(imagesNode.path("large").asText(null));
        }

        // Default values
        card.setCondition("Near Mint");
        card.setQuantity(0);

        return card;
    }

    private String extractTypes(JsonNode typesNode) {
        if (typesNode.isArray() && typesNode.size() > 0) {
            List<String> types = new ArrayList<>();
            typesNode.forEach(node -> types.add(node.asText()));
            return String.join(", ", types);
        }
        return null;
    }

    private String extractAbilities(JsonNode abilitiesNode) {
        if (abilitiesNode.isArray() && abilitiesNode.size() > 0) {
            List<String> abilities = new ArrayList<>();
            abilitiesNode.forEach(node -> {
                String name = node.path("name").asText("");
                String text = node.path("text").asText("");
                abilities.add(name + ": " + text);
            });
            return String.join(" | ", abilities);
        }
        return null;
    }

    private String extractAttacks(JsonNode attacksNode) {
        if (attacksNode.isArray() && attacksNode.size() > 0) {
            List<String> attacks = new ArrayList<>();
            attacksNode.forEach(node -> {
                String name = node.path("name").asText("");
                String damage = node.path("damage").asText("");
                String cost = extractCost(node.path("cost"));
                attacks.add(String.format("%s (%s): %s", name, cost, damage));
            });
            return String.join(" | ", attacks);
        }
        return null;
    }

    private String extractCost(JsonNode costNode) {
        if (costNode.isArray() && costNode.size() > 0) {
            List<String> costs = new ArrayList<>();
            costNode.forEach(node -> costs.add(node.asText()));
            return String.join(", ", costs);
        }
        return "";
    }

    private String extractWeaknesses(JsonNode weaknessesNode) {
        if (weaknessesNode.isArray() && weaknessesNode.size() > 0) {
            List<String> weaknesses = new ArrayList<>();
            weaknessesNode.forEach(node -> {
                String type = node.path("type").asText("");
                String value = node.path("value").asText("");
                weaknesses.add(type + " " + value);
            });
            return String.join(", ", weaknesses);
        }
        return null;
    }

    private String extractResistances(JsonNode resistancesNode) {
        if (resistancesNode.isArray() && resistancesNode.size() > 0) {
            List<String> resistances = new ArrayList<>();
            resistancesNode.forEach(node -> {
                String type = node.path("type").asText("");
                String value = node.path("value").asText("");
                resistances.add(type + " " + value);
            });
            return String.join(", ", resistances);
        }
        return null;
    }

    private String extractRetreatCost(JsonNode retreatCostNode) {
        if (retreatCostNode.isArray() && retreatCostNode.size() > 0) {
            return String.valueOf(retreatCostNode.size());
        }
        return null;
    }
}