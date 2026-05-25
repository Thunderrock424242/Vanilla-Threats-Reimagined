package com.thunder.vanillathreatsreimagined.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.thunder.vanillathreatsreimagined.VanillaThreatsReimagined;
import com.thunder.vanillathreatsreimagined.config.VtrServerConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BlockSourceRuleReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();

    public BlockSourceRuleReloadListener() {
        super(GSON, "vtr/block_source_rules");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, List<BlockSourceRule>> rules = new HashMap<>();

        files.forEach((fileId, json) -> {
            try {
                JsonObject object = GsonHelper.convertToJsonObject(json, "block source rule");
                BlockSourceRule.parse(object).ifPresentOrElse(rule -> {
                    rules.computeIfAbsent(rule.blockId(), ignored -> new ArrayList<>()).add(rule);
                    if (VtrServerConfig.SERVER.logRuleReloads.get()) {
                        VanillaThreatsReimagined.LOGGER.info("Loaded block source rule {} for {}", fileId, rule.blockId());
                    }
                }, () -> VanillaThreatsReimagined.LOGGER.debug("Skipped block source rule {} because its block is not registered", fileId));
            } catch (RuntimeException exception) {
                VanillaThreatsReimagined.LOGGER.warn("Skipping invalid block source rule {}", fileId, exception);
            }
        });

        Map<ResourceLocation, List<BlockSourceRule>> immutableRules = new HashMap<>();
        rules.forEach((blockId, blockRules) -> immutableRules.put(blockId, List.copyOf(blockRules)));
        VtrRuleManager.setBlockSourceRules(immutableRules);
        VanillaThreatsReimagined.LOGGER.info("Loaded {} Vanilla Threats Reimagined block source rules", VtrRuleManager.blockSourceRuleCount());
    }
}

