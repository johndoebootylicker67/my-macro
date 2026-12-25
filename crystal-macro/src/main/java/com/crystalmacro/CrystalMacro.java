package com.crystalmacro;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Acts only on what the crosshair is already on. No aiming or targeting. */
public class CrystalMacro {
    private final Config config;
    private final KeyMapping key;
    private boolean toggled;
    private int cooldown;

    CrystalMacro(Config config, KeyMapping key) {
        this.config = config;
        this.key = key;
    }

    private boolean allowed(Minecraft mc) {
        if (mc.hasSingleplayerServer()) {
            return !mc.getSingleplayerServer().isPublished() || config.allowAllServers;
        }
        var server = mc.getCurrentServer();
        return server != null && (config.allowAllServers || config.allowedServers.contains(server.ip));
    }

    void tick(Minecraft mc) {
        while (key.consumeClick()) toggled = !toggled;
        var player = mc.player;
        if (player == null || mc.level == null || !player.isAlive() || !allowed(mc)) {
            toggled = false;
            cooldown = 0;
            return;
        }
        if (cooldown > 0) cooldown--;
        boolean active = config.holdMode ? key.isDown() : toggled;
        if (!config.enabled || !active || cooldown > 0 || mc.gui.screen() != null) return;
        if (!player.getMainHandItem().is(Items.END_CRYSTAL)) return;
        if (player.getHealth() + player.getAbsorptionAmount() <= config.stopHealth) return;

        HitResult hit = mc.hitResult;
        if (config.autoBreak && hit instanceof EntityHitResult e && e.getEntity() instanceof EndCrystal) {
            mc.gameMode.attack(player, e.getEntity());
            player.swing(InteractionHand.MAIN_HAND);
            cooldown = config.breakDelay;
        } else if (config.autoPlace && hit instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
            var state = mc.level.getBlockState(b.getBlockPos());
            if (!state.is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK)) return;
            BlockPos above = b.getBlockPos().above();
            AABB space = new AABB(above.getX(), above.getY(), above.getZ(),
                    above.getX() + 1, above.getY() + 2, above.getZ() + 1);
            if (!mc.level.isEmptyBlock(above) || !mc.level.getEntities((Entity) null, space).isEmpty()) return;
            if (mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, b).consumesAction()) {
                player.swing(InteractionHand.MAIN_HAND);
            }
            cooldown = config.placeDelay;
        }
    }
}
