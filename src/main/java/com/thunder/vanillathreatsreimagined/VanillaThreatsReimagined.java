package com.thunder.vanillathreatsreimagined;

import com.mojang.logging.LogUtils;
import com.thunder.vanillathreatsreimagined.config.VtrServerConfig;
import com.thunder.vanillathreatsreimagined.event.VtrGameplayEvents;
import com.thunder.vanillathreatsreimagined.registry.VtrItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(VanillaThreatsReimagined.MOD_ID)
public final class VanillaThreatsReimagined {
    public static final String MOD_ID = "vanilla_threats_reimagined";
    public static final Logger LOGGER = LogUtils.getLogger();

    public VanillaThreatsReimagined(IEventBus modEventBus, ModContainer modContainer) {
        VtrItems.ITEMS.register(modEventBus);
        modEventBus.addListener(VtrItems::addCreativeTabContents);
        modEventBus.addListener(this::commonSetup);

        modContainer.registerConfig(ModConfig.Type.SERVER, VtrServerConfig.SERVER_SPEC);

        NeoForge.EVENT_BUS.register(new VtrGameplayEvents());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(VtrItems::registerCompostables);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
