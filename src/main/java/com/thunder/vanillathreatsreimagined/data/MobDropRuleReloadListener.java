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

import java.util.HashMap;
import java.util.Map;

public final class MobDropRuleReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();

    public MobDropRuleReloadListener() {
        super(GSON, "vtr/mob_drop_rules");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, MobDropRule> rules = new HashMap<>();

        files.forEach((fileId, json) -> {
            try {
                JsonObject object = GsonHelper.convertToJsonObject(json, "mob drop rule");
                MobDropRule.parse(object).ifPresentOrElse(rule -> {
                    rules.put(rule.entityId(), rule);
                    if (VtrServerConfig.SERVER.logRuleReloads.get()) {
                        VanillaThreatsReimagined.LOGGER.info("Loaded mob drop rule {} for {}", fileId, rule.entityId());
                    }
                }, () -> VanillaThreatsReimagined.LOGGER.debug("Skipped mob drop rule {} because its entity is not registered", fileId));
            } catch (RuntimeException exception) {
                VanillaThreatsReimagined.LOGGER.warn("Skipping invalid mob drop rule {}", fileId, exception);
            }
        });

        VtrRuleManager.setMobDropRules(rules);
        VanillaThreatsReimagined.LOGGER.info("Loaded {} Vanilla Threats Reimagined mob drop rules", rules.size());
    }
}

