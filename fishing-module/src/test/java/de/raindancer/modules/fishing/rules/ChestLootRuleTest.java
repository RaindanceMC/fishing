package de.raindancer.modules.fishing.rules;

import de.raindancer.modules.fishing.model.Reward;
import de.raindancer.core.content.Rarity;
import de.raindancer.modules.fishing.store.CatalogReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class ChestLootRuleTest {

    private final ChestLootRule rule = new ChestLootRule(CatalogReader.shipped());

    private double averageMoney(Rarity tier) {
        Random random = new Random(2);
        long total = 0;
        for (int n = 0; n < 500; n++) {
            total += rule.open(tier, 100, random).stream().filter(Reward.Money.class::isInstance)
                    .mapToLong(reward -> ((Reward.Money) reward).amount()).sum();
        }
        return total / 500.0;
    }

    @Test
    @DisplayName("a better chest pays better, every tier over the one below")
    void betterChestsPayMore() {
        double previous = 0;
        for (Rarity tier : Rarity.values()) {
            double average = averageMoney(tier);
            assertThat(average).as(tier.name()).isGreaterThan(previous);
            previous = average;
        }
    }

    @Test
    @DisplayName("every chest holds money, at least one fish no better than itself, and nothing empty")
    void everyChestIsWorthOpening() {
        Random random = new Random(4);
        for (Rarity tier : Rarity.values()) {
            for (int n = 0; n < 200; n++) {
                List<Reward> rewards = rule.open(tier, 100, random);
                assertThat(rewards).anyMatch(Reward.Money.class::isInstance);
                assertThat(rewards).anyMatch(reward -> reward instanceof Reward.Fish);
                assertThat(rewards).noneMatch(reward -> reward instanceof Reward.Fish fish
                        && fish.kind().tier().ordinal() > tier.ordinal());
                for (Reward reward : rewards) {
                    switch (reward) {
                        case Reward.Money money -> assertThat(money.amount()).isPositive();
                        case Reward.Item item -> assertThat(item.amount()).isPositive();
                        case Reward.Book book -> assertThat(book.levels()).isBetween(1, 30);
                        case Reward.Fish fish -> assertThat(fish.amount()).isPositive();
                        case Reward.Skin token -> assertThat(token.skin().chest()).isEqualTo(tier);
                        case Reward.Bait bait -> {
                            assertThat(bait.amount()).isPositive();
                            assertThat(tier.atLeast(bait.bait().tier())).as(tier + " " + bait).isTrue();
                        }
                    }
                }
            }
        }
    }

    @Test
    @DisplayName("more things come out of a better chest")
    void betterChestsHoldMore() {
        assertThat(rule.rolls(Rarity.MYTHIC)).isGreaterThan(rule.rolls(Rarity.COMMON));
    }

    private double booksPerChest(Rarity tier) {
        Random random = new Random(12);
        long books = 0;
        for (int n = 0; n < 4000; n++) {
            books += rule.open(tier, 100, random).stream().filter(Reward.Book.class::isInstance).count();
        }
        return books / 4000.0;
    }

    @Test
    @DisplayName("Abyss, Leviathan and Void chests hold more enchanted books than the rest of their pool gives: the better chests' extra prize")
    void booksInTheBetterChests() {
        assertThat(booksPerChest(Rarity.EPIC)).isGreaterThan(1.4);
        assertThat(booksPerChest(Rarity.LEGENDARY)).isGreaterThan(1.75);
        assertThat(booksPerChest(Rarity.MYTHIC)).isGreaterThan(1.55);
        assertThat(booksPerChest(Rarity.RARE)).as("the plainer chests are left as they were").isLessThan(0.8);
    }

    @Test
    @DisplayName("a skin token comes only out of its own chest tier, now and then")
    void skinTokens() {
        Random random = new Random(11);
        for (Rarity tier : Rarity.values()) {
            int tokens = 0;
            for (int n = 0; n < 4000; n++) {
                for (Reward reward : rule.open(tier, 100, random)) {
                    if (reward instanceof Reward.Skin token) {
                        assertThat(token.skin().chest()).isEqualTo(tier);
                        tokens++;
                    }
                }
            }
            boolean gives = java.util.Arrays.stream(de.raindancer.modules.fishing.model.RodSkin.values())
                    .anyMatch(skin -> skin.chest() == tier);
            if (gives) {
                assertThat(tokens).as(tier + " tokens").isBetween(160, 340);
            } else {
                assertThat(tokens).as(tier + " tokens").isZero();
            }
        }
    }

    private static final java.util.Set<String> PRIZES = java.util.Set.of("diamond", "diamond_block",
            "netherite_scrap", "netherite_ingot", "netherite_upgrade_smithing_template", "nether_star", "elytra");
    private static final java.util.Set<String> CHEAP = java.util.Set.of("string", "lily_pad", "iron_ingot",
            "gold_nugget", "lapis_lazuli", "emerald", "experience_bottle", "prismarine_crystals", "name_tag");

    @Test
    @DisplayName("an Abyss chest or better always holds diamonds or netherite, and never the cheap stuff of the low chests")
    void bigChestsAreBig() {
        Random random = new Random(21);
        for (Rarity tier : List.of(Rarity.EPIC, Rarity.LEGENDARY, Rarity.MYTHIC)) {
            for (int n = 0; n < 500; n++) {
                List<Reward> rewards = rule.open(tier, 100, random);
                assertThat(rewards).as(tier + " " + rewards).anyMatch(reward -> reward instanceof Reward.Item item
                        && PRIZES.contains(item.material()));
                assertThat(rewards).as(tier + " " + rewards).noneMatch(reward -> reward instanceof Reward.Item item
                        && CHEAP.contains(item.material()));
            }
        }
    }

    private static int count(List<Reward> rewards, String material) {
        return rewards.stream().filter(reward -> reward instanceof Reward.Item item && item.material().equals(material))
                .mapToInt(reward -> ((Reward.Item) reward).amount()).sum();
    }

    @Test
    @DisplayName("a Void chest averages at least one netherite ingot, a Leviathan chest a handful of diamonds")
    void topChestsPayInNetherite() {
        Random random = new Random(22);
        double ingots = 0;
        double diamonds = 0;
        for (int n = 0; n < 1000; n++) {
            List<Reward> mythic = rule.open(Rarity.MYTHIC, 100, random);
            ingots += count(mythic, "netherite_ingot");
            List<Reward> legendary = rule.open(Rarity.LEGENDARY, 100, random);
            diamonds += count(legendary, "diamond") + 9 * count(legendary, "diamond_block");
        }
        assertThat(ingots / 1000).isGreaterThanOrEqualTo(1.0);
        assertThat(diamonds / 1000).isGreaterThanOrEqualTo(6.0);
    }

    @Test
    @DisplayName("the opener's tree: Heavy Purse pays more, Lucky Lid now and then finds one thing more")
    void treePerks() {
        var tree = de.raindancer.modules.fishing.model.FishingTree.shipped();
        var purse = de.raindancer.modules.fishing.model.Perks.from(tree, java.util.Map.of("heavy_purse", 3));
        Random a = new Random(40);
        Random b = new Random(40);
        long plain = 0;
        long rich = 0;
        for (int n = 0; n < 300; n++) {
            plain += money(rule.open(Rarity.RARE, 100, a));
            rich += money(rule.open(Rarity.RARE, 100, b, purse));
        }
        assertThat((double) rich / plain).isCloseTo(1.24, org.assertj.core.data.Offset.offset(0.02));

        var lid = de.raindancer.modules.fishing.model.Perks.from(tree, java.util.Map.of("gambler", 1, "lucky_lid", 3));
        Random random = new Random(41);
        int extra = 0;
        for (int n = 0; n < 2000; n++) {
            extra += ChestLootRule.extraRolls(lid, random);
        }
        assertThat(extra).isBetween(1300, 1500);
        assertThat(ChestLootRule.extraRolls(de.raindancer.modules.fishing.model.Perks.from(tree, java.util.Map.of("hoarder", 1)), random)).isZero();
    }

    private static final java.util.Set<String> TRASH = java.util.Set.of("string", "lily_pad", "iron_ingot",
            "gold_nugget", "lapis_lazuli", "emerald", "prismarine_crystals", "experience_bottle");

    @Test
    @DisplayName("no chest, not even a Driftwood one, holds trash: string, lily pads, nuggets, iron, lapis, a few emeralds, experience bottles")
    void noTrash() {
        Random random = new Random(50);
        for (Rarity tier : Rarity.values()) {
            for (int n = 0; n < 1000; n++) {
                assertThat(rule.open(tier, 100, random)).as(tier.name()).noneMatch(reward ->
                        reward instanceof Reward.Item item && TRASH.contains(item.material()));
            }
        }
    }

    @Test
    @DisplayName("every chest tier can hold bait, of its own tier or below")
    void baitInChests() {
        Random random = new Random(51);
        for (Rarity tier : Rarity.values()) {
            boolean seen = false;
            for (int n = 0; n < 500 && !seen; n++) {
                seen = rule.open(tier, 100, random).stream().anyMatch(Reward.Bait.class::isInstance);
            }
            assertThat(seen).as(tier.name()).isTrue();
        }
    }

    private int countOf(Class<? extends Reward> type, de.raindancer.modules.fishing.model.Perks perks, Rarity tier,
                        long seed) {
        Random random = new Random(seed);
        int total = 0;
        for (int n = 0; n < 4000; n++) {
            for (Reward reward : rule.open(tier, 100, random, perks)) {
                if (type.isInstance(reward)) {
                    total += reward instanceof Reward.Fish fish ? fish.amount() : 1;
                }
            }
        }
        return total;
    }

    @Test
    @DisplayName("Lucky Shine finds more skin tokens, Deep Pockets more fish, Bait Box more bait")
    void newChestPerks() {
        var tree = de.raindancer.modules.fishing.model.FishingTree.shipped();
        var none = de.raindancer.modules.fishing.model.Perks.NONE;
        assertThat(countOf(Reward.Skin.class, de.raindancer.modules.fishing.model.Perks.from(tree, java.util.Map.of("lucky_shine", 2)), Rarity.EPIC, 60))
                .isGreaterThan(countOf(Reward.Skin.class, none, Rarity.EPIC, 60) * 13 / 10);
        assertThat(countOf(Reward.Fish.class, de.raindancer.modules.fishing.model.Perks.from(tree, java.util.Map.of("deep_pockets", 2)), Rarity.RARE, 61))
                .isGreaterThan(countOf(Reward.Fish.class, none, Rarity.RARE, 61) * 13 / 10);
        assertThat(countOf(Reward.Bait.class, de.raindancer.modules.fishing.model.Perks.from(tree, java.util.Map.of("bait_box", 3)), Rarity.EPIC, 62))
                .isGreaterThan(countOf(Reward.Bait.class, none, Rarity.EPIC, 62) + 1000);
    }

    private static long money(List<Reward> rewards) {
        return rewards.stream().filter(Reward.Money.class::isInstance).mapToLong(r -> ((Reward.Money) r).amount()).sum();
    }
}
