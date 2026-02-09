package com.pokemonbinder.pokemonbinderspring.Pokemon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Fallback service to load sample Pokemon cards if the API is unavailable
 */
@Service
public class PokemonSampleDataLoader {

    private static final Logger log = LoggerFactory.getLogger(PokemonSampleDataLoader.class);

    private final PokemonRepository pokemonRepository;

    public PokemonSampleDataLoader(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    /**
     * Loads a comprehensive set of sample Pokemon cards for testing
     */
    public void loadSampleCards() {
        log.info("Loading sample Pokemon cards...");

        List<PokemonCard> sampleCards = new ArrayList<>();

        // Base Set classics
        sampleCards.add(createCard("Charizard", "base1", "4", "Fire", "Rare Holo", "120",
                "Energy Burn: As often as you like during your turn, you may turn all Energy attached to Charizard into Fire Energy for the rest of the turn.",
                "Fire Spin (Fire,Fire,Fire,Fire): 100 | Discard 2 Energy cards attached to Charizard.",
                "Water ×2", "-30", "3"));

        sampleCards.add(createCard("Blastoise", "base1", "2", "Water", "Rare Holo", "100",
                "Rain Dance: As often as you like during your turn, you may attach 1 Water Energy card to 1 of your Water Pokémon.",
                "Hydro Pump (Water,Water,Water): 40+ | Does 40 damage plus 10 more damage for each Water Energy attached to Blastoise.",
                "Lightning ×2", null, "3"));

        sampleCards.add(createCard("Venusaur", "base1", "15", "Grass", "Rare Holo", "100",
                "Energy Trans: As often as you like during your turn, you may take 1 Grass Energy card attached to 1 of your Pokémon and attach it to a different one.",
                "Solarbeam (Grass,Grass,Grass,Grass): 60",
                "Fire ×2", null, "2"));

        sampleCards.add(createCard("Pikachu", "base1", "58", "Lightning", "Common", "40",
                null,
                "Gnaw (Colorless): 10 | Thunder Jolt (Lightning,Lightning): 30 | Flip a coin. If tails, Pikachu does 10 damage to itself.",
                "Fighting ×2", null, "1"));

        sampleCards.add(createCard("Mewtwo", "base1", "10", "Psychic", "Rare Holo", "60",
                null,
                "Psychic (Psychic,Colorless): 10+ | Does 10 damage plus 10 more damage for each Energy card attached to the Defending Pokémon. | Barrier (Psychic,Psychic): | Discard 1 Psychic Energy card attached to Mewtwo in order to prevent all effects of attacks, including damage, done to Mewtwo during your opponent's next turn.",
                "Psychic ×2", null, "3"));

        // Modern sets - Scarlet & Violet
        sampleCards.add(createCard("Miraidon ex", "sv1", "81", "Lightning", "Double Rare", "220",
                "Tandem Unit: Once during your turn, you may search your deck for up to 2 Lightning Pokémon, reveal them, and put them into your hand.",
                "Photon Blaster (Lightning,Lightning,Colorless): 220 | During your next turn, this Pokémon can't attack.",
                "Fighting ×2", null, "2"));

        sampleCards.add(createCard("Koraidon ex", "sv1", "38", "Fighting", "Double Rare", "230",
                "Dino Cry: Once during your turn, you may search your deck for up to 2 Basic Fighting Pokémon and put them onto your Bench.",
                "Wild Impact (Fighting,Fighting,Colorless): 230 | During your next turn, this Pokémon can't attack.",
                "Grass ×2", null, "2"));

        sampleCards.add(createCard("Iono", "sv1", "185", "Trainer", "Uncommon", null,
                null,
                "Shuffle your hand into your deck. Then, each player draws a card for each of their remaining Prize cards.",
                null, null, null));

        // Sword & Shield era
        sampleCards.add(createCard("Dragapult VMAX", "swsh1", "93", "Psychic", "Rare Holo VMAX", "320",
                null,
                "Shred (Psychic,Colorless): 60 | This attack's damage isn't affected by any effects on your opponent's Active Pokémon. | Max Phantom (Psychic,Psychic,Colorless): 130 | This attack does 50 damage to 2 of your opponent's Benched Pokémon.",
                "Darkness ×2", "Fighting -30", "2"));

        sampleCards.add(createCard("Zacian V", "swsh1", "138", "Metal", "Rare Holo V", "220",
                "Intrepid Sword: Once during your turn, you may draw 3 cards.",
                "Brave Blade (Metal,Metal,Colorless): 230 | During your next turn, this Pokémon can't attack.",
                "Fire ×2", "Grass -30", "2"));

        // Popular trainers
        sampleCards.add(createCard("Professor's Research", "swsh1", "178", "Trainer", "Uncommon", null,
                null,
                "Discard your hand and draw 7 cards.",
                null, null, null));

        sampleCards.add(createCard("Boss's Orders", "swsh2", "154", "Trainer", "Rare", null,
                null,
                "Switch 1 of your opponent's Benched Pokémon with their Active Pokémon.",
                null, null, null));

        // XY Era
        sampleCards.add(createCard("Mega Charizard EX", "xy2", "13", "Fire", "Rare Holo EX", "220",
                null,
                "Wild Blaze (Fire,Fire,Colorless,Colorless): 300 | Discard the top 5 cards of your deck.",
                "Water ×2", null, "2"));

        sampleCards.add(createCard("Greninja BREAK", "xy9", "41", "Water", "Rare BREAK", "170",
                "Giant Water Shuriken: Once during your turn, you may discard a Water Energy from your hand. If you do, put 6 damage counters on 1 of your opponent's Pokémon.",
                null,
                "Grass ×2", null, "1"));

        // Sun & Moon
        sampleCards.add(createCard("Tapu Koko GX", "sm1", "47", "Lightning", "Rare Holo GX", "170",
                "Aero Trail: When you attach a Lightning Energy from your hand to this Pokémon, you may switch it with your Active Pokémon.",
                "Flying Flip (Lightning): 20× | Flip 4 coins. This attack does 20 damage for each heads. | Tapu Thunder GX (Lightning,Lightning,Colorless): 50× | This attack does 50 damage times the amount of Energy attached to all of your opponent's Pokémon.",
                "Fighting ×2", "Metal -20", "1"));

        // More popular cards
        sampleCards.add(createCard("Dedenne GX", "sm10", "57", "Lightning", "Rare Holo GX", "160",
                "Dedechange: When you play this Pokémon from your hand onto your Bench, you may discard your hand and draw 6 cards.",
                "Tingly Return GX (Lightning): | Put this Pokémon and all cards attached to it into your hand.",
                "Fighting ×2", "Metal -20", "1"));

        sampleCards.add(createCard("Mew", "base1", "53", "Psychic", "Rare", "50",
                "Psychic: As long as Mew is your Active Pokémon, your opponent can't play Trainer cards from their hand.",
                "Psywave (Psychic): 10× | Does 10 damage times the number of Energy cards attached to the Defending Pokémon.",
                "Psychic ×2", null, "1"));

        sampleCards.add(createCard("Eevee", "sv1", "149", "Colorless", "Common", "60",
                null,
                "Tackle (Colorless): 10 | Call for Family (Colorless): Search your deck for up to 3 Pokémon that evolve from Eevee and put them onto your Bench.",
                "Fighting ×2", null, "1"));

        sampleCards.add(createCard("Gardevoir ex", "sv1", "86", "Psychic", "Double Rare", "230",
                "Psychic Embrace: Once during your turn, you may attach a Psychic Energy card from your discard pile to 1 of your Psychic Pokémon.",
                "Miracle Force (Psychic,Psychic): 190 | During your next turn, this Pokémon can't use Miracle Force.",
                "Metal ×2", null, "2"));

        // Save all cards
        pokemonRepository.saveAll(sampleCards);

        log.info("Successfully loaded {} sample Pokemon cards", sampleCards.size());
    }

    private PokemonCard createCard(String name, String set, String setNumber, String type,
                                   String rarity, String hp, String abilities, String attacks,
                                   String weakness, String resistance, String retreatCost) {
        PokemonCard card = new PokemonCard();
        card.setName(name);
        card.setSet(set);
        card.setSetNumber(setNumber);
        card.setType(type);
        card.setRarity(rarity);
        card.setHp(hp);
        card.setAbilities(abilities);
        card.setAttacks(attacks);
        card.setWeakness(weakness);
        card.setResistance(resistance);
        card.setRetreatCost(retreatCost);
        card.setCondition("Near Mint");
        card.setQuantity(0);
        return card;
    }
}