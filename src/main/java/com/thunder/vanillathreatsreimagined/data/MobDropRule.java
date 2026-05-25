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

public record MobDropRule(ResourceLocation entityId, boolean replaceVanilla, List<DropEntry> drops) {
    public List<ItemStack> rollDrops(RandomSource random, boolean playerKill) {
        List<ItemStack> rolled = new ArrayList<>();
        for (DropEntry drop : drops) {
            drop.rollInto(rolled, random, playerKill);
        }
        return rolled;
    }

    public static Optional<MobDropRule> parse(JsonObject json) {
        ResourceLocation entityId = DropEntry.parseId(GsonHelper.getAsString(json, "entity"), "entity");
        if (BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).isEmpty()) {
            return Optional.empty();
        }

        boolean replaceVanilla = GsonHelper.getAsBoolean(json, "replace_vanilla", false);
        JsonArray dropArray = GsonHelper.getAsJsonArray(json, "drops");
        List<DropEntry> drops = new ArrayList<>();
        for (int i = 0; i < dropArray.size(); i++) {
            if (!dropArray.get(i).isJsonObject()) {
                throw new JsonParseException("drops[" + i + "] must be an object");
            }
            drops.add(DropEntry.parse(dropArray.get(i).getAsJsonObject()));
        }
        return Optional.of(new MobDropRule(entityId, replaceVanilla, List.copyOf(drops)));
    }
}

