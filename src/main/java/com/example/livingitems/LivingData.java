package com.example.livingitems;

import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public final class LivingData {
    /** Через сколько тиков бездействия меч «просыпается» (48000 = 2 игровых дня). */
    public static final long IDLE_TICKS = 48000L;
    /** Прирост скорости добычи за один уровень особенности. */
    public static final float SPEED_PER_LEVEL = 0.15f;
    /** Сколько действий нужно для уровней 1, 2, 3. */
    public static final int[] THRESHOLDS = {50, 200, 600};

    private static final String[] ROMAN = {"", "I", "II", "III"};

    private static final SoundEvent[] EERIE = {
            sound("particle.soul_escape"),
            sound("entity.vex.ambient"),
            sound("block.amethyst_block.resonate"),
            sound("entity.allay.ambient_without_item"),
            sound("block.bell.resonate"),
            sound("entity.warden.heartbeat")
    };

    private static SoundEvent sound(String id) {
        return SoundEvent.of(Identifier.ofVanilla(id));
    }

    private LivingData() {}

    // ---------- чтение ----------

    public static int levelFor(int count) {
        int lvl = 0;
        for (int t : THRESHOLDS) if (count >= t) lvl++;
        return lvl;
    }

    public static int level(ItemStack stack, Affinity a) {
        LivingState st = stack.get(LivingComponents.LIVING);
        return st == null ? 0 : levelFor(st.count(a));
    }

    public static String roman(int level) {
        return ROMAN[Math.max(0, Math.min(level, 3))];
    }

    public static float breakMultiplier(ItemStack stack, BlockState state) {
        if (stack.isEmpty() || !stack.contains(DataComponentTypes.TOOL)) return 1.0f;
        LivingState st = stack.get(LivingComponents.LIVING);
        if (st == null) return 1.0f;
        Affinity a = Affinity.of(state);
        if (a == null) return 1.0f;
        int lvl = levelFor(st.count(a));
        return lvl == 0 ? 1.0f : 1.0f + SPEED_PER_LEVEL * lvl;
    }

    private static boolean isWeapon(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES);
    }

    // ---------- запись ----------

    public static void recordBreak(long time, ItemStack stack, BlockState state) {
        if (stack.isEmpty()) return;
        ToolComponent tool = stack.get(DataComponentTypes.TOOL);
        if (tool == null || !tool.isCorrectForDrops(state)) return;
        Affinity a = Affinity.of(state);
        if (a == null) return;

        LivingState st = stack.get(LivingComponents.LIVING);
        if (st == null) st = LivingState.fresh(time);

        int old = st.count(a);
        int now = old + 1;
        st = st.withCount(a, now).withLastUse(time);

        int newLvl = levelFor(now);
        if (newLvl > levelFor(old)) {
            st = st.addHistory(time, "Освоил умение «" + a.title + " " + roman(newLvl) + "»");
        }
        stack.set(LivingComponents.LIVING, st);
    }

    public static void recordAttack(long time, ItemStack stack) {
        if (stack.isEmpty() || !isWeapon(stack)) return;
        LivingState st = stack.get(LivingComponents.LIVING);
        if (st == null) st = LivingState.fresh(time);
        stack.set(LivingComponents.LIVING, st.withLastUse(time));
    }

    public static void recordKill(ItemStack stack, LivingEntity killed) {
        if (stack.isEmpty() || !isWeapon(stack)) return;
        LivingState st = stack.get(LivingComponents.LIVING);
        if (st == null) return; // удар всегда создаёт состояние раньше
        long time = st.lastUse();
        int kills = st.kills() + 1;
        st = st.withKills(kills);

        String name = killed.getName().getString();
        if (kills == 1) st = st.addHistory(time, "Одержал первую победу над: " + name);
        else if (kills == 25) st = st.addHistory(time, "Побед уже 25 — оружие почуяло вкус боя");
        else if (kills == 100) st = st.addHistory(time, "Сотня побед. О нём начинают слагать легенды");
        stack.set(LivingComponents.LIVING, st);
    }

    /** Вызывается, когда игрок выбрал в хотбаре слот с предметом (достал его). */
    public static void onDraw(ServerWorld world, ServerPlayerEntity player, ItemStack stack) {
        if (stack.isEmpty() || !stack.isIn(ItemTags.SWORDS)) return;
        long now = world.getTime();

        LivingState st = stack.get(LivingComponents.LIVING);
        if (st == null) {
            stack.set(LivingComponents.LIVING, LivingState.fresh(now));
            return;
        }

        long idle = now - st.lastUse();
        if (idle < IDLE_TICKS) return;

        // Меч проснулся!
        SoundEvent s = EERIE[world.random.nextInt(EERIE.length)];
        float pitch = 0.7f + world.random.nextFloat() * 0.6f;
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                s, SoundCategory.PLAYERS, 1.0f, pitch);
        world.spawnParticles(ParticleTypes.SOUL, player.getX(), player.getBodyY(0.6), player.getZ(),
                10, 0.35, 0.4, 0.35, 0.02);

        long days = Math.max(1, idle / 24000L);
        st = st.withWakes(st.wakes() + 1).withLastUse(now)
                .addHistory(now, "Проснулся после " + days + " дн. сна");
        stack.set(LivingComponents.LIVING, st);

        player.sendMessage(Text.literal("Клинок шепчет… он помнит тебя.")
                .formatted(Formatting.DARK_PURPLE, Formatting.ITALIC), true);
    }
}
