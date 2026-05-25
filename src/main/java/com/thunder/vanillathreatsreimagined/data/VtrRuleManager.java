package com.thunder.vanillathreatsreimagined.data;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class VtrRuleManager {
    private static Map<ResourceLocation, MobDropRule> mobDropRules = Map.of();
    private static Map<ResourceLocation, List<BlockSourceRule>> blockSourceRules = Map.of();

    private VtrRuleManager() {
    }

    public static Optional<MobDropRule> mobDropRule(ResourceLocation entityId) {
        return Optional.ofNullable(mobDropRules.get(entityId));
    }

    public static List<BlockSourceRule> blockSourceRules(ResourceLocation blockId) {
        return blockSourceRules.getOrDefault(blockId, List.of());
    }

    static void setMobDropRules(Map<ResourceLocation, MobDropRule> rules) {
        mobDropRules = Map.copyOf(rules);
    }

    static void setBlockSourceRules(Map<ResourceLocation, List<BlockSourceRule>> rules) {
        blockSourceRules = Map.copyOf(rules);
    }

    public static int mobDropRuleCount() {
        return mobDropRules.size();
    }

    public static int blockSourceRuleCount() {
        return blockSourceRules.values().stream().mapToInt(List::size).sum();
    }
}

