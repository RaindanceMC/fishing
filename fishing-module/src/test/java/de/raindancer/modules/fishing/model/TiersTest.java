package de.raindancer.modules.fishing.model;

import de.raindancer.core.content.Rarity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TiersTest {

    @Test
    @DisplayName("every step of Core's ladder has its sea chest and catch experience, as before the move")
    void chestsAndExperience() {
        assertThat(Rarity.values()).extracting(Tiers::chestName).containsExactly("Driftwood Chest", "Reef Chest",
                "Pearl Chest", "Abyss Chest", "Leviathan Chest", "Void Chest");
        assertThat(Rarity.values()).extracting(Tiers::experience).containsExactly(5, 10, 20, 40, 80, 160);
    }

    @Test
    @DisplayName("stored rarity ids and chest ids both still read")
    void parse() {
        assertThat(Tiers.parse("legendary")).contains(Rarity.LEGENDARY);
        assertThat(Tiers.parse("ABYSS")).contains(Rarity.EPIC);
        assertThat(Tiers.parse("gold")).isEmpty();
        assertThat(Tiers.parse(null)).isEmpty();
    }
}
