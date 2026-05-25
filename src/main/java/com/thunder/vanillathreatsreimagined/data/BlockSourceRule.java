package com.thunder.vanillathreatsreimagined.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record BlockSourceRule(ResourceLocation blockId, List<DropEntry> drops) {
    public List<ItemStack> rollDrops(RandomSource random) {
        List<ItemStack> rolled = new ArrayList<>();
        for (DropEntry drop : drops) {
            drop.rollInto(rolled, random, true);
        }
        return rolled;
    }

    public static Optional<BlockSourceRule> parse(JsonObject json) {
        ResourceLocation blockId = DropEntry.parseId(GsonHelper.getAsString(json, "block"), "block");
        if (BuiltInRegistries.BLOCK.getOptional(blockId).isEmpty()) {
            return Optional.empty();
        }

        JsonArray dropArray = GsonHelper.getAsJsonArray(json, "drops");
        List<DropEntry> drops = new ArrayList<>();
        for (int i = 0; i < dropArray.size(); i++) {
            if (!dropArray.get(i).isJsonObject()) {
                throw new JsonParseException("drops[" + i + "] must be an object");
            }
            drops.add(DropEntry.parse(dropArray.get(i).getAsJsonObject()));
        }
        return Optional.of(new BlockSourceRule(blockId, List.copyOf(drops)));
    }
}

