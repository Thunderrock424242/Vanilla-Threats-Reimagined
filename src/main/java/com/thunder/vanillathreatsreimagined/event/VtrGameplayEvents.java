package com.thunder.vanillathreatsreimagined.event;

import com.thunder.vanillathreatsreimagined.config.VtrServerConfig;
import com.thunder.vanillathreatsreimagined.data.BlockSourceRule;
import com.thunder.vanillathreatsreimagined.data.BlockSourceRuleReloadListener;
import com.thunder.vanillathreatsreimagined.data.MobDropRuleReloadListener;
import com.thunder.vanillathreatsreimagined.data.VtrRuleManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.List;

public final class VtrGameplayEvents {
    @SubscribeEvent
    public void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new MobDropRuleReloadListener());
        event.addListener(new BlockSourceRuleReloadListener());
    }

    @SubscribeEvent
    public void removeDisabledEntity(EntityJoinLevelEvent event) {
        if (!VtrServerConfig.SERVER.enableThreatReimagining.get() || !VtrServerConfig.SERVER.removeDisabledEntities.get()) {
            return;
        }
        if (event.loadedFromDisk() && !VtrServerConfig.SERVER.removeExistingDisabledEntities.get()) {
            return;
        }
        if (event.getLevel().isClientSide()) {
            return;
        }

        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity) || entity instanceof Player) {
            return;
        }

        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (VtrServerConfig.isEntityDisabled(entityId)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void customizeMobDrops(LivingDropsEvent event) {
        if (!VtrServerConfig.SERVER.enableMobDropCustomization.get()) {
            return;
        }

        LivingEntity entity = event.getEntity();
        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        VtrRuleManager.mobDropRule(entityId).ifPresent(rule -> {
            if (rule.replaceVanilla()) {
                event.getDrops().clear();
            }

            boolean playerKill = event.getSource().getEntity() instanceof Player || event.getSource().getDirectEntity() instanceof Player || event.isRecentlyHit();
            for (ItemStack stack : rule.rollDrops(entity.getRandom(), playerKill)) {
                event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), stack));
            }
        });
    }

    @SubscribeEvent
    public void addReplacementSourceDrops(BlockEvent.BreakEvent event) {
        if (!VtrServerConfig.SERVER.enableThreatReimagining.get() || !VtrServerConfig.SERVER.enableReplacementSources.get()) {
            return;
        }
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) {
            return;
        }
        if (event.getPlayer().isCreative()) {
            return;
        }

        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(event.getState().getBlock());
        List<BlockSourceRule> rules = VtrRuleManager.blockSourceRules(blockId);
        if (rules.isEmpty()) {
            return;
        }

        BlockPos pos = event.getPos();
        for (BlockSourceRule rule : rules) {
            for (ItemStack stack : rule.rollDrops(level.getRandom())) {
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, stack);
            }
        }
    }
}

