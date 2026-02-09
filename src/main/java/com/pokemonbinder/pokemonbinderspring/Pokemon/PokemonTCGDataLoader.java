package com.pokemonbinder.pokemonbinderspring.Pokemon;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads Pokemon TCG data from the official Pokemon TCG API into the database.
 *
 * NOTE: Auto-load on startup is DISABLED to avoid timeouts.
 * Use POST /admin/tcg/load to manually trigger loading.
 * Use POST /admin/tcg/load-sample for quick test data.
 */
@Component
public class PokemonTCGDataLoader {

    private static final Logger log = LoggerFactory.getLogger(PokemonTCGDataLoader.class);
    private static final String POKEMON_TCG_API_BASE = "https://api.pokemontcg.io/v2";

    @Value("${pokemon.tcg.api.key:}")
    private String apiKey;

    private final PokemonRepository pokemonRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public PokemonTCGDataLoader(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // REMOVED: CommandLineRunner implementation to prevent auto-loading on startup
    // The API is timing out, so we'll only load manually via the admin endpoint

    /**
     * Loads all cards from Pokemon TCG API with pagination
     */
    public void loadAllCards() {
        int page = 1;
        int pageSize = 250;
        int totalLoaded = 0;
        int maxRetries = 3;

        try {
            log.info("Pokemon TCG API Key present: {}", !apiKey.isEmpty());
            log.info("Starting manual load from Pokemon TCG API...");

            while (true) {
                String url = String.format("%s/cards?page=%d&pageSize=%d",
                        POKEMON_TCG_API_BASE, page, pageSize);

                log.info("Fetching page {} from Pokemon TCG API...", page);

                // Retry logic for network issues
                String response = null;
                Exception lastException = null;

                for (int retry = 0; retry < maxRetries; retry++) {
                    try {
                        response = makeApiRequest(url);
                        break; // Success, exit retry loop
                    } catch (Exception e) {
                        lastException = e;
                        log.warn("Attempt {} failed: {}", retry + 1, e.getMessage());
                        if (retry < maxRetries - 1) {
                            Thread.sleep(2000 * (retry + 1)); // Exponential backoff
                        }
                    }
                }

                if (response == null) {
                    throw new RuntimeException("Failed after " + maxRetries + " attempts: " +
                            (lastException != null ? lastException.getMessage() : "Unknown error"));
                }

                JsonNode root = objectMapper.readTree(response);
                JsonNode dataArray = root.get("data");

                if (dataArray == null || dataArray.size() == 0) {
                    log.info("No more cards to load. Completed at page {}", page);
                    break;
                }

                List<PokemonCard> cardsToSave = new ArrayList<>();

                for (JsonNode cardNode : dataArray) {
                    try {
                        PokemonCard card = parseCard(cardNode);

                        // Check if card already exists to avoid duplicates
                        if (!pokemonRepository.existsBySetAndSetNumberAndName(
                                card.getSet(),
                                card.getSetNumber(),
                                card.getName())) {
                            cardsToSave.add(card);
                        }
                    } catch (Exception e) {
                        log.warn("Failed to parse card: {}", e.getMessage());
                    }
                }

                // Batch save for efficiency
                if (!cardsToSave.isEmpty()) {
                    pokemonRepository.saveAll(cardsToSave);
                    totalLoaded += cardsToSave.size();
                    log.info("Saved {} cards from page {}. Total loaded: {}",
                            cardsToSave.size(), page, totalLoaded);
                }

                page++;

                // Rate limiting - be nice to the API
                Thread.sleep(500);
            }

            log.info("Successfully loaded {} total cards from Pokemon TCG API", totalLoaded);

        } catch (Exception e) {
            log.error("Error loading cards from Pokemon TCG API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to load Pokemon TCG data: " + e.getMessage(), e);
        }
    }

    /**
     * Makes an API request with optional authentication
     */
    private String makeApiRequest(String url) {
        HttpHeaders headers = new HttpHeaders();

        // Add API key if available
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.set("X-Api-Key", apiKey);
        }

        headers.set("User-Agent", "PokeBinder/1.0");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("API returned status: " + response.getStatusCode());
        }

        return response.getBody();
    }

    /**
     * Parses a card JSON node into a PokemonCard entity
     */
    private PokemonCard parseCard(JsonNode cardNode) {
        PokemonCard card = new PokemonCard();

        // Required fields
        card.setName(cardNode.path("name").asText());
        card.setSet(cardNode.path("set").path("id").asText());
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