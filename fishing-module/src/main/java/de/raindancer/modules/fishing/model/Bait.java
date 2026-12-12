package de.raindancer.modules.fishing.model;

import de.raindancer.core.content.Rarity;

import java.util.Locale;
import java.util.Optional;

/**
 * Bait, held in the off hand: every cast takes one, and that cast bites the way the bait promises.
 *
 * @param waitFactor    how long the bite takes, against no bait
 * @param chestPermille added to the chance of a sea chest, out of 1000
 * @param rareFactor    weight of rare and better fish and chests
 * @param epicFactor    weight of epic and better
 * @param legendFactor  weight of legendary and better
 * @param mythicFactor  weight of mythic alone
 */
public enum Bait {
    WRIGGLER("Wriggler Bait", Rarity.COMMON, 0.65, 0, 1.0, 1.0, 1.0, "Fish bite a third sooner."),
    SHIMMER("Shimmer Bait", Rarity.UNCOMMON, 1.0, 0, 1.6, 1.0, 1.0, "Rare fish and better bite more often."),
    GILDED("Gilded Bait", Rarity.RARE, 1.0, 30, 1.0, 1.0, 1.0, "Sea chests bite far more often."),
    ABYSS("Abyss Bait", Rarity.EPIC, 0.9, 0, 1.0, 2.5, 1.0, "Epic catches and better bite more than twice as often."),
    STARLURE("Starlure", Rarity.LEGENDARY, 0.85, 10, 1.0, 1.0, 3.0,
            "Legendary and mythic catches bite three times as often."),
    VOIDLURE("Voidlure", Rarity.MYTHIC, 1.0, 0, 1.0, 1.0, 1.0, 4.0,
            "Mythic catches bite four times as often.");

    private final String title;
    private final Rarity tier;
    private final double waitFactor;
    private final int chestPermille;
    private final double rareFactor;
    private final double epicFactor;
    private final double legendFactor;
    private final double mythicFactor;
    private final String promise;

    Bait(String title, Rarity tier, double waitFactor, int chestPermille, double rareFactor, double epicFactor,
         double legendFactor, double mythicFactor, String promise) {
        this.title = title;
        this.tier = tier;
        this.waitFactor = waitFactor;
        this.chestPermille = chestPermille;
        this.rareFactor = rareFactor;
        this.epicFactor = epicFactor;
        this.legendFactor = legendFactor;
        this.mythicFactor = mythicFactor;
        this.promise = promise;
    }

    Bait(String title, Rarity tier, double waitFactor, int chestPermille, double rareFactor, double epicFactor,
         double legendFactor, String promise) {
        this(title, tier, waitFactor, chestPermille, rareFactor, epicFactor, legendFactor, 1.0, promise);
    }

    public String title() {
        return title;
    }

    /** Its colour, and how hard it is to make. */
    public Rarity tier() {
        return tier;
    }

    public double waitFactor() {
        return waitFactor;
    }

    public int chestPermille() {
        return chestPermille;
    }

    /** What a catch of this tier weighs on the odds with this bait on the hook. */
    public double weight(Rarity catchTier) {
        double weight = 1.0;
        if (catchTier.atLeast(Rarity.RARE)) {
            weight *= rareFactor;
        }
        if (catchTier.atLeast(Rarity.EPIC)) {
            weight *= epicFactor;
        }
        if (catchTier.atLeast(Rarity.LEGENDARY)) {
            weight *= legendFactor;
        }
        if (catchTier == Rarity.MYTHIC) {
            weight *= mythicFactor;
        }
        return weight;
    }

    public String promise() {
        return promise;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String itemId() {
        return "bait-" + id();
    }

    public static Optional<Bait> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        String wanted = text.trim().toLowerCase(Locale.ROOT);
        for (Bait bait : values()) {
            if (bait.id().equals(wanted)) {
                return Optional.of(bait);
            }
        }
        return Optional.empty();
    }
}
