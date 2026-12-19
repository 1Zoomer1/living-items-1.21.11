package com.example.livingitems;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

/** «Память» предмета. Хранится в компоненте данных livingitems:living прямо на ItemStack. */
public record LivingState(int stone, int earth, int sand, int wood,
                          int kills, int wakes, long born, long lastUse,
                          List<String> history) {

    public static final int MAX_HISTORY = 12;

    public static final Codec<LivingState> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.optionalFieldOf("stone", 0).forGetter(LivingState::stone),
            Codec.INT.optionalFieldOf("earth", 0).forGetter(LivingState::earth),
            Codec.INT.optionalFieldOf("sand", 0).forGetter(LivingState::sand),
            Codec.INT.optionalFieldOf("wood", 0).forGetter(LivingState::wood),
            Codec.INT.optionalFieldOf("kills", 0).forGetter(LivingState::kills),
            Codec.INT.optionalFieldOf("wakes", 0).forGetter(LivingState::wakes),
            Codec.LONG.optionalFieldOf("born", 0L).forGetter(LivingState::born),
            Codec.LONG.optionalFieldOf("last_use", 0L).forGetter(LivingState::lastUse),
            Codec.STRING.listOf().optionalFieldOf("history", List.of()).forGetter(LivingState::history)
    ).apply(inst, LivingState::new));

    public static LivingState fresh(long now) {
        return new LivingState(0, 0, 0, 0, 0, 0, now, now, List.of())
                .addHistory(now, "Впервые взят в руки владельцем");
    }

    public int count(Affinity a) {
        return switch (a) {
            case STONE -> stone;
            case EARTH -> earth;
            case SAND -> sand;
            case WOOD -> wood;
        };
    }

    public LivingState withCount(Affinity a, int v) {
        return switch (a) {
            case STONE -> new LivingState(v, earth, sand, wood, kills, wakes, born, lastUse, history);
            case EARTH -> new LivingState(stone, v, sand, wood, kills, wakes, born, lastUse, history);
            case SAND -> new LivingState(stone, earth, v, wood, kills, wakes, born, lastUse, history);
            case WOOD -> new LivingState(stone, earth, sand, v, kills, wakes, born, lastUse, history);
        };
    }

    public LivingState withKills(int v) {
        return new LivingState(stone, earth, sand, wood, v, wakes, born, lastUse, history);
    }

    public LivingState withWakes(int v) {
        return new LivingState(stone, earth, sand, wood, kills, v, born, lastUse, history);
    }

    public LivingState withLastUse(long t) {
        return new LivingState(stone, earth, sand, wood, kills, wakes, born, t, history);
    }

    public LivingState addHistory(long time, String text) {
        List<String> h = new ArrayList<>(history);
        h.add("День " + (time / 24000L + 1) + ": " + text);
        while (h.size() > MAX_HISTORY) h.remove(0);
        return new LivingState(stone, earth, sand, wood, kills, wakes, born, lastUse, List.copyOf(h));
    }
}
