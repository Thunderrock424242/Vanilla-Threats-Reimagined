package com.thunder.vanillathreatsreimagined.registry;

import com.thunder.vanillathreatsreimagined.VanillaThreatsReimagined;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class VtrItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VanillaThreatsReimagined.MOD_ID);

    public static final DeferredItem<Item> SPOILED_MEAT = ITEMS.registerSimpleItem("spoiled_meat");
    public static final DeferredItem<Item> SULFUR = ITEMS.registerSimpleItem("sulfur");
    public static final DeferredItem<Item> SALTPETER = ITEMS.registerSimpleItem("saltpeter");
    public static final DeferredItem<Item> BAT_GUANO = ITEMS.registerSimpleItem("bat_guano");
    public static final DeferredItem<Item> PLANT_FIBER = ITEMS.registerSimpleItem("plant_fiber");
    public static final DeferredItem<Item> FLAX_FIBER = ITEMS.registerSimpleItem("flax_fiber");

    private VtrItems() {
    }

    public static void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(SPOILED_MEAT);
            event.accept(SULFUR);
            event.accept(SALTPETER);
            event.accept(BAT_GUANO);
            event.accept(PLANT_FIBER);
            event.accept(FLAX_FIBER);
        }
    }

    public static void registerCompostables() {
        ComposterBlock.COMPOSTABLES.put(SPOILED_MEAT.get(), 0.3F);
        ComposterBlock.COMPOSTABLES.put(BAT_GUANO.get(), 0.65F);
        ComposterBlock.COMPOSTABLES.put(PLANT_FIBER.get(), 0.3F);
        ComposterBlock.COMPOSTABLES.put(FLAX_FIBER.get(), 0.3F);
    }
}
