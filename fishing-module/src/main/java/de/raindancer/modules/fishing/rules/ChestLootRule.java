package de.raindancer.modules.fishing.rules;

import de.raindancer.modules.fishing.model.Bait;
import de.raindancer.modules.fishing.model.Catalog;
import de.raindancer.modules.fishing.model.FishKind;
import de.raindancer.modules.fishing.model.Reward;
import de.raindancer.modules.fishing.model.RodSkin;
import de.raindancer.core.content.Rarity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * What is in a sea chest: money, a few fish no better than the chest, things from a pool that gets richer each tier,
 * and from an Abyss chest up a prize — diamonds, then netherite. The plainer things of the low chests stop at Pearl, and
 * a chest's own tier weighs most in its pool, so a Void chest is not mostly pearls and bait.
 */
public final class ChestLootRule implements IFishingRule {

    private record Entry(Rarity from, Rarity to, int weight, String material, int least, int most, int bookLevels,
                         Bait bait) {

        boolean in(Rarity tier) {
            return tier.atLeast(from) && to.atLeast(tier);
        }

        /** The chest's own things weigh most, the tier below's next. */
        int weightIn(Rarity tier) {
            int below = tier.ordinal() - from.ordinal();
            return below == 0 ? weight * 3 : below == 1 ? weight * 2 : weight;
        }

        Reward roll(Random random) {
            if (bait != null) {
                return new Reward.Bait(bait, least + random.nextInt(most - least + 1));
            }
            if (bookLevels > 0) {
                return new Reward.Book(Math.min(30, bookLevels + random.nextInt(Math.max(1, bookLevels / 2) + 1)));
            }
            return new Reward.Item(material, least + random.nextInt(most - least + 1));
        }
    }

    private static Entry item(Rarity from, int weight, String material, int least, int most) {
        return new Entry(from, Rarity.MYTHIC, weight, material, least, most, 0, null);
    }

    /** Something only the low chests hold: past Pearl it is not worth the lid. */
    private static Entry cheap(Rarity from, int weight, String material, int least, int most) {
        return new Entry(from, Rarity.RARE, weight, material, least, most, 0, null);
    }

    private static Entry book(Rarity from, int weight, int levels) {
        return new Entry(from, Rarity.MYTHIC, weight, "enchanted_book", 1, 1, levels, null);
    }

    /** The module's own bait of this tier, from its own chest up to two tiers past it. */
    private static Entry bait(Bait bait, int weight, int least, int most) {
        Rarity to = Rarity.values()[Math.min(Rarity.MYTHIC.ordinal(), bait.tier().ordinal() + 2)];
        return new Entry(bait.tier(), to, weight, "bait", least, most, 0, bait);
    }

    private static final List<Entry> POOL = List.of(
            // No string, lily pads, nuggets, iron, lapis, stray emeralds or experience bottles: what a chest holds is
            // worth the lid, from the Driftwood chest up — bait, books, pearls, food for the road, now and then a diamond.
            bait(Bait.WRIGGLER, 35, 4, 8),
            cheap(Rarity.COMMON, 15, "ender_pearl", 1, 2),
            cheap(Rarity.COMMON, 6, "golden_apple", 1, 1),
            cheap(Rarity.COMMON, 15, "golden_carrot", 4, 8),
            cheap(Rarity.COMMON, 8, "name_tag", 1, 1),
            cheap(Rarity.COMMON, 5, "diamond", 1, 1),
            book(Rarity.COMMON, 15, 8),
            bait(Bait.SHIMMER, 25, 3, 6),
            cheap(Rarity.UNCOMMON, 12, "ender_pearl", 2, 4),
            cheap(Rarity.UNCOMMON, 10, "saddle", 1, 1),
            cheap(Rarity.UNCOMMON, 10, "diamond", 1, 2),
            book(Rarity.UNCOMMON, 12, 14),
            bait(Bait.GILDED, 20, 2, 4),
            item(Rarity.RARE, 15, "diamond", 1, 2),
            cheap(Rarity.RARE, 8, "ender_pearl", 4, 8),
            item(Rarity.RARE, 8, "nautilus_shell", 1, 1),
            item(Rarity.RARE, 6, "golden_apple", 1, 1),
            book(Rarity.RARE, 12, 18),
            bait(Bait.ABYSS, 12, 2, 4),
            item(Rarity.EPIC, 14, "diamond", 2, 4),
            item(Rarity.EPIC, 8, "nautilus_shell", 1, 2),
            item(Rarity.EPIC, 5, "heart_of_the_sea", 1, 1),
            item(Rarity.EPIC, 6, "golden_apple", 1, 2),
            book(Rarity.EPIC, 12, 24),
            book(Rarity.EPIC, 10, 27),
            bait(Bait.STARLURE, 8, 1, 3),
            item(Rarity.LEGENDARY, 10, "netherite_scrap", 1, 2),
            item(Rarity.LEGENDARY, 10, "diamond", 4, 8),
            item(Rarity.LEGENDARY, 6, "heart_of_the_sea", 1, 1),
            item(Rarity.LEGENDARY, 3, "trident", 1, 1),
            item(Rarity.LEGENDARY, 4, "netherite_upgrade_smithing_template", 1, 1),
            item(Rarity.LEGENDARY, 3, "enchanted_golden_apple", 1, 1),
            book(Rarity.LEGENDARY, 12, 30),
            book(Rarity.LEGENDARY, 4, 30),
            bait(Bait.VOIDLURE, 6, 1, 2),
            item(Rarity.MYTHIC, 10, "netherite_ingot", 1, 2),
            item(Rarity.MYTHIC, 8, "diamond_block", 2, 5),
            item(Rarity.MYTHIC, 6, "netherite_scrap", 3, 6),
            item(Rarity.MYTHIC, 2, "nether_star", 1, 1),
            item(Rarity.MYTHIC, 6, "enchanted_golden_apple", 1, 1),
            item(Rarity.MYTHIC, 6, "shulker_shell", 2, 4),
            item(Rarity.MYTHIC, 4, "totem_of_undying", 1, 1),
            book(Rarity.MYTHIC, 3, 30),
            item(Rarity.MYTHIC, 2, "elytra", 1, 1));

    /** The prize an Abyss chest and better always holds, one of its tier's, drawn evenly. */
    private static final java.util.Map<Rarity, List<Entry>> PRIZE = java.util.Map.of(
            Rarity.EPIC, List.of(item(Rarity.EPIC, 1, "diamond", 3, 6)),
            Rarity.LEGENDARY, List.of(item(Rarity.LEGENDARY, 1, "diamond", 6, 10),
                    item(Rarity.LEGENDARY, 1, "diamond_block", 1, 2),
                    item(Rarity.LEGENDARY, 1, "netherite_scrap", 2, 4)),
            Rarity.MYTHIC, List.of(item(Rarity.MYTHIC, 1, "netherite_ingot", 1, 3)));

    /** What a chest's money is worth against a Driftwood chest's. */
    private static final int[] MONEY = {1, 3, 8, 20, 60, 200};

    private final Catalog catalog;

    public ChestLootRule(Catalog catalog) {
        this.catalog = catalog;
    }

    /** Out of 1000: how often a chest holds the token of the skin that only its tier gives. */
    static final int SKIN_PERMILLE = 60;

    /** How many things besides money and fish come out of a chest of this tier. */
    public int rolls(Rarity tier) {
        return 2 + tier.ordinal();
    }

    /** A chance of an extra find per hundred percent of it: 140 is one for sure and a 40% chance of a second. */
    static int extraRolls(de.raindancer.modules.fishing.model.Perks perks, Random random) {
        double chance = perks.get(de.raindancer.modules.fishing.model.Perk.CHEST_ROLL) / 100.0;
        if (chance <= 0) {
            return 0;
        }
        int sure = (int) chance;
        return sure + (random.nextDouble() < chance - sure ? 1 : 0);
    }

    /**
     * Opens a chest.
     *
     * @param moneyBase what a Driftwood chest pays, about; zero for no money at all
     */
    public List<Reward> open(Rarity tier, long moneyBase, Random random) {
        return open(tier, moneyBase, random, de.raindancer.modules.fishing.model.Perks.NONE);
    }

    /** @param perks the opener's skill tree: more money, and a chance of extra finds */
    public List<Reward> open(Rarity tier, long moneyBase, Random random, de.raindancer.modules.fishing.model.Perks perks) {
        List<Reward> rewards = new ArrayList<>();
        if (moneyBase > 0) {
            long money = Math.round(moneyBase * MONEY[tier.ordinal()] * (0.8 + random.nextDouble() * 0.4)
                    * perks.more(de.raindancer.modules.fishing.model.Perk.CHEST_MONEY));
            rewards.add(new Reward.Money(Math.max(1, money)));
        }
        List<FishKind> fish = catalog.fish().stream().filter(kind -> !kind.tier().atLeast(tier)
                || kind.tier() == tier).toList();
        if (!fish.isEmpty()) {
            FishKind kind = fish.get(random.nextInt(fish.size()));
            int amount = 1 + random.nextInt(3);
            double more = perks.get(de.raindancer.modules.fishing.model.Perk.CHEST_FISH) / 100.0 * amount;
            amount += (int) more + (random.nextDouble() < more - (int) more ? 1 : 0);
            rewards.add(new Reward.Fish(kind, amount));
        }
        List<Entry> prizes = PRIZE.getOrDefault(tier, List.of());
        if (!prizes.isEmpty()) {
            rewards.add(prizes.get(random.nextInt(prizes.size())).roll(random));
        }
        List<Entry> pool = POOL.stream().filter(entry -> entry.in(tier)).toList();
        int total = pool.stream().mapToInt(entry -> entry.weightIn(tier)).sum();
        for (int n = 0; n < rolls(tier) + extraRolls(perks, random); n++) {
            int point = random.nextInt(total);
            for (Entry entry : pool) {
                point -= entry.weightIn(tier);
                if (point < 0) {
                    rewards.add(entry.roll(random));
                    break;
                }
            }
        }
        if (random.nextDouble() * 100 < perks.get(de.raindancer.modules.fishing.model.Perk.CHEST_BAIT)) {
            rewards.add(baitFor(tier, random));
        }
        for (RodSkin skin : RodSkin.values()) {
            if (skin.chest() == tier && random.nextInt(1000)
                    < SKIN_PERMILLE * perks.more(de.raindancer.modules.fishing.model.Perk.SKIN_LUCK)) {
                rewards.add(new Reward.Skin(skin));
            }
        }
        return rewards;
    }

    /** Bait Box: a stack of the best bait this chest's tier would hold. */
    private static Reward baitFor(Rarity tier, Random random) {
        Bait best = Bait.WRIGGLER;
        for (Bait bait : Bait.values()) {
            if (tier.atLeast(bait.tier())) {
                best = bait;
            }
        }
        return new Reward.Bait(best, 2 + random.nextInt(3));
    }

    @Override
    public String describe() {
        return "what comes out of a sea chest of each tier";
    }
}
