package com.pokemonbinder.pokemonbinderspring.Pokemon;

import jakarta.persistence.*;

@Entity
@Table(name = "Pokemon_Cards")
public class PokemonCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String set;
    private String setNumber;
    private String name;

    @Column(columnDefinition = "TEXT")
    private String type;

    private String rarity;

    @Column(columnDefinition = "TEXT")
    private String abilities;

    @Column(columnDefinition = "TEXT")
    private String attacks;

    @Column(columnDefinition = "TEXT")
    private String weakness;

    @Column(columnDefinition = "TEXT")
    private String resistance;

    @Column(columnDefinition = "TEXT")
    private String retreatCost;

    private String condition;
    private int quantity;
    private String hp;

    // NEW: Image URLs from Pokemon TCG API
    @Column(length = 500)
    private String imageUrlSmall;  // Small image (typically 250x350px)

    @Column(length = 500)
    private String imageUrlLarge;  // Large image (typically 734x1024px)

    // Getters and Setters
    public String getHp() { return hp; }
    public void setHp(String hp) { this.hp = hp; }

    public Long getId() { return id; }

    public String getSet() { return set; }
    public void setSet(String set) { this.set = set; }

    public String getSetNumber() { return setNumber; }
    public void setSetNumber(String setNumber) { this.setNumber = setNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }

    public String getAbilities() { return abilities; }
    public void setAbilities(String abilities) { this.abilities = abilities; }

    public String getAttacks() { return attacks; }
    public void setAttacks(String attacks) { this.attacks = attacks; }

    public String getWeakness() { return weakness; }
    public void setWeakness(String weakness) { this.weakness = weakness; }

    public String getResistance() { return resistance; }
    public void setResistance(String resistance) { this.resistance = resistance; }

    public String getRetreatCost() { return retreatCost; }
    public void setRetreatCost(String retreatCost) { this.retreatCost = retreatCost; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // NEW: Image URL getters and setters
    public String getImageUrlSmall() { return imageUrlSmall; }
    public void setImageUrlSmall(String imageUrlSmall) { this.imageUrlSmall = imageUrlSmall; }

    public String getImageUrlLarge() { return imageUrlLarge; }
    public void setImageUrlLarge(String imageUrlLarge) { this.imageUrlLarge = imageUrlLarge; }
}