package de.raindancer.modules.fishing.model;

import de.raindancer.core.content.Rarity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Every fish, dish and duo there is, in the order the catalogue lists them. */
public record Catalog(List<FishKind> fish, List<Dish> dishes, List<Duo> duos) {

    public Catalog {
        fish = List.copyOf(fish);
        dishes = List.copyOf(dishes);
        duos = duos == null ? List.of() : List.copyOf(duos);
    }

    public Catalog(List<FishKind> fish, List<Dish> dishes) {
        this(fish, dishes, List.of());
    }

    public Optional<Duo> duo(String id) {
        return duos.stream().filter(duo -> duo.id().equals(id)).findFirst();
    }

    public Optional<FishKind> fish(String id) {
        return fish.stream().filter(kind -> kind.id().equals(id)).findFirst();
    }

    public Optional<Dish> dish(String id) {
        return dishes.stream().filter(dish -> dish.id().equals(id)).findFirst();
    }

    /** What bites in this water at exactly this tier. */
    public List<FishKind> in(Water water, Rarity tier) {
        return fish.stream().filter(kind -> kind.tier() == tier && kind.livesIn(water)).toList();
    }

    public List<FishKind> in(Water water) {
        return fish.stream().filter(kind -> kind.livesIn(water)).toList();
    }

    public List<FishKind> ofTier(Rarity tier) {
        return fish.stream().filter(kind -> kind.tier() == tier).toList();
    }

    /** The tiers that have at least one fish in this water, lowest first. */
    public List<Rarity> tiersIn(Water water) {
        return tiersIn(water, null);
    }

    /** What bites in this water in this biome at exactly this tier; a null biome is anywhere. */
    public List<FishKind> in(Water water, String biome, Rarity tier) {
        return fish.stream().filter(kind -> kind.tier() == tier && kind.bitesIn(water, biome)).toList();
    }

    /** The tiers with at least one fish in this water in this biome, lowest first. */
    public List<Rarity> tiersIn(Water water, String biome) {
        List<Rarity> found = new ArrayList<>();
        for (Rarity tier : Rarity.values()) {
            if (!in(water, biome, tier).isEmpty()) {
                found.add(tier);
            }
        }
        return found;
    }

    /** Fish grouped by tier, best last — the order a collection page lists them in. */
    public Map<Rarity, List<FishKind>> byTier() {
        Map<Rarity, List<FishKind>> grouped = new LinkedHashMap<>();
        for (Rarity tier : Rarity.values()) {
            grouped.put(tier, ofTier(tier).stream().sorted(Comparator.comparing(FishKind::name)).toList());
        }
        return grouped;
    }
}
