package com.thunder.vanillathreatsreimagined.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class VtrServerConfig {
    private static final List<String> DEFAULT_DISABLED_ENTITIES = List.of(
            "minecraft:skeleton",
            "minecraft:stray",
            "minecraft:zombie",
            "minecraft:husk",
            "minecraft:drowned",
            "minecraft:creeper",
            "minecraft:spider",
            "minecraft:cave_spider"
    );

    public static final ModConfigSpec SERVER_SPEC;
    public static final Server SERVER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SERVER = new Server(builder);
        SERVER_SPEC = builder.build();
    }

    private VtrServerConfig() {
    }

    public static boolean isEntityDisabled(ResourceLocation entityId) {
        return SERVER.disabledEntityIds.get().stream().anyMatch(value -> value.equals(entityId.toString()));
    }

    private static boolean isResourceLocationString(Object value) {
        return value instanceof String string && ResourceLocation.tryParse(string) != null;
    }

    public static final class Server {
        public final ModConfigSpec.BooleanValue enableThreatReimagining;
        public final ModConfigSpec.BooleanValue removeDisabledEntities;
        public final ModConfigSpec.BooleanValue removeExistingDisabledEntities;
        public final ModConfigSpec.BooleanValue enableReplacementSources;
        public final ModConfigSpec.BooleanValue enableMobDropCustomization;
        public final ModConfigSpec.BooleanValue logRuleReloads;
        public final ModConfigSpec.ConfigValue<List<? extends String>> disabledEntityIds;

        private Server(ModConfigSpec.Builder builder) {
            builder.push("gameplay");
            enableThreatReimagining = builder
                    .comment("Master switch for the no-vanilla-threats gameplay loop. When false, disabled entities are not removed and replacement source rules do not run.")
                    .define("enableThreatReimagining", true);
            removeDisabledEntities = builder
                    .comment("Cancels configured entities as they join the world. This affects vanilla and modded entities listed in disabledEntityIds.")
                    .define("removeDisabledEntities", true);
            removeExistingDisabledEntities = builder
                    .comment("Also removes disabled entities that load from disk when a world/chunk loads.")
                    .define("removeExistingDisabledEntities", true);
            enableReplacementSources = builder
                    .comment("Runs datapack-defined block source rules, such as bones from gravel or plant fiber from grass.")
                    .define("enableReplacementSources", true);
            builder.pop();

            builder.push("drops");
            enableMobDropCustomization = builder
                    .comment("Runs datapack-defined mob drop rules even when enableThreatReimagining is false.")
                    .define("enableMobDropCustomization", true);
            builder.pop();

            builder.push("entities");
            disabledEntityIds = builder
                    .comment("Entity ids removed by the threat reimagining layer. Add modded ids here, or leave empty to keep every entity spawning.")
                    .defineListAllowEmpty("disabledEntityIds", DEFAULT_DISABLED_ENTITIES, () -> "minecraft:zombie", VtrServerConfig::isResourceLocationString);
            builder.pop();

            builder.push("debug");
            logRuleReloads = builder
                    .comment("Logs every datapack rule loaded or skipped during /reload.")
                    .define("logRuleReloads", false);
            builder.pop();
        }
    }
}

