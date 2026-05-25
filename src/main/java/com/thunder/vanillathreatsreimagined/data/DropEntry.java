package com.thunder.vanillathreatsreimagined.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public record DropEntry(ResourceLocation itemId, Item item, int min, int max, double chance, boolean requiresPlayerKill) {
    public void rollInto(Collection<ItemStack> stacks, RandomSource random, boolean playerKill) {
        if (requiresPlayerKill && !playerKill) {
            return;
        }
        if (random.nextDouble() > chance) {
            return;
        }

        int count = min == max ? min : min + random.nextInt(max - min + 1);
        if (count > 0) {
            stacks.add(new ItemStack(item, count));
        }
    }

    public static DropEntry parse(JsonObject json) {
        ResourceLocation itemId = parseId(GsonHelper.getAsString(json, "item"), "item");
        Item item = BuiltInRegistries.ITEM.getOptional(itemId)
                .orElseThrow(() -> new JsonParseException("Unknown item id " + itemId));
        int min = Math.max(0, GsonHelper.getAsInt(json, "min", 1));
        int max = Math.max(min, GsonHelper.getAsInt(json, "max", min));
        double chance = Math.max(0.0D, Math.min(1.0D, GsonHelper.getAsDouble(json, "chance", 1.0D)));
        boolean requiresPlayerKill = GsonHelper.getAsBoolean(json, "requires_player_kill", false);
        return new DropEntry(itemId, item, min, max, chance, requiresPlayerKill);
    }

    static ResourceLocation parseId(String value, String fieldName) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) {
            throw new JsonParseException("Invalid " + fieldName + " resource location: " + value);
        }
        return id;
    }
}
