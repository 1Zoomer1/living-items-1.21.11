package com.example.livingitems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LivingItemsMod implements ModInitializer {
    public static final String MOD_ID = "livingitems";

    private static final class Track {
        int slot = -1;
        boolean hasPos;
        double x, y, z;
    }

    private static final Map<UUID, Track> TRACKS = new HashMap<>();

    @Override
    public void onInitialize() {
        LivingComponents.init();

        // Добыча блоков -> опыт инструмента
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (world.isClient()) return;
            LivingData.recordBreak(world.getTime(), player.getMainHandStack(), state);
        });

        // Удар -> «оружие не спит»
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient() && !player.isSpectator()) {
                LivingData.recordAttack(world.getTime(), player.getStackInHand(hand));
            }
            return ActionResult.PASS;
        });

        // Убийство -> история побед
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (source.getAttacker() instanceof ServerPlayerEntity p) {
                LivingData.recordKill(p.getMainHandStack(), entity);
            }
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (ServerPlayerEntity p : world.getPlayers()) {
                tickPlayer(world, p);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                TRACKS.remove(handler.getPlayer().getUuid()));
    }

    private static void tickPlayer(ServerWorld world, ServerPlayerEntity p) {
        Track t = TRACKS.computeIfAbsent(p.getUuid(), k -> new Track());
        ItemStack held = p.getMainHandStack();

        // 1) Смена слота хотбара = «достал предмет»
        int slot = p.getInventory().getSelectedSlot();
        if (t.slot != slot) {
            if (t.slot != -1) LivingData.onDraw(world, p, held);
            t.slot = slot;
        }

        // 2) Песчаный след от лопаты
        double x = p.getX(), y = p.getY(), z = p.getZ();
        boolean moved = t.hasPos && p.isOnGround() && !p.isSpectator()
                && (square(x - t.x) + square(y - t.y) + square(z - t.z)) > 0.01;
        t.x = x;
        t.y = y;
        t.z = z;
        t.hasPos = true;

        if (moved && !held.isEmpty()) {
            int lvl = LivingData.level(held, Affinity.SAND);
            if (lvl > 0 && p.age % (lvl >= 2 ? 2 : 3) == 0) {
                world.spawnParticles(
                        new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()),
                        x, y + 0.05, z,
                        1 + lvl, 0.15, 0.02, 0.15, 0.02);
            }
        }
    }

    private static double square(double d) {
        return d * d;
    }
}
