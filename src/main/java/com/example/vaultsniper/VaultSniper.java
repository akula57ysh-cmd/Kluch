package com.example.vaultsniper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VaultBlock;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.block.enums.VaultState;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public class VaultSniper implements ClientModInitializer {
    private int cooldown = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(c -> {
            if (cooldown > 0) cooldown--;
            if (cooldown > 0) return;
            if (c.player == null || c.world == null || c.interactionManager == null) return;
            if (c.currentScreen != null) return;
            if (!c.player.getMainHandStack().isOf(Items.OMINOUS_TRIAL_KEY)) return;
            if (!(c.crosshairTarget instanceof BlockHitResult hit)
                    || hit.getType() != HitResult.Type.BLOCK) return;

            BlockPos pos = hit.getBlockPos();
            BlockState st = c.world.getBlockState(pos);
            if (!st.isOf(Blocks.VAULT)) return;
            if (!st.get(VaultBlock.OMINOUS)) return;
            if (st.get(VaultBlock.VAULT_STATE) != VaultState.ACTIVE) return;

            if (!(c.world.getBlockEntity(pos) instanceof VaultBlockEntity v)) return;
            if (!v.getSharedData().getDisplayItem().isOf(Items.HEAVY_CORE)) return;

            c.interactionManager.interactBlock(c.player, Hand.MAIN_HAND, hit);
            c.player.swingHand(Hand.MAIN_HAND);
            cooldown = 20;
        });
    }
                                               }
