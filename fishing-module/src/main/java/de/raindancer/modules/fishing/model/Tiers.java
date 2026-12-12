package de.raindancer.modules.fishing.model;

import de.raindancer.core.content.Rarity;

import java.util.Locale;
import java.util.Optional;

/** What fishing hangs on Core's rarity ladder: a sea chest per step, and the experience a catch of it gives. */
public final class Tiers {

    private static final String[] CHESTS = {"driftwood", "reef", "pearl", "abyss", "leviathan", "void"};

    private Tiers() {
    }

    /** The sea chest's id, which is also the name its model files carry. */
    public static String chestId(Rarity tier) {
        return CHESTS[tier.step()];
    }

    /** "Driftwood Chest", "Void Chest". */
    public static String chestName(Rarity tier) {
        String id = chestId(tier);
        return id.substring(0, 1).toUpperCase(Locale.ROOT) + id.substring(1) + " Chest";
    }

    /** Fishing experience for catching something of this tier: 5, doubling with each step. */
    public static int experience(Rarity tier) {
        return 5 << tier.step();
    }

    /** A rarity id ("epic") or a chest id ("abyss"), the way catalogues, profiles and chest blocks store them. */
    public static Optional<Rarity> parse(String text) {
        Optional<Rarity> rarity = Rarity.parse(text);
        if (rarity.isPresent() || text == null) {
            return rarity;
        }
        String wanted = text.trim().toLowerCase(Locale.ROOT);
        for (Rarity tier : Rarity.values()) {
            if (chestId(tier).equals(wanted)) {
                return Optional.of(tier);
            }
        }
        return Optional.empty();
    }
}
