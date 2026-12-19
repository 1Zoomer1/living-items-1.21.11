package com.example.livingitems;

import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.BlockTags;

/** Особенности, которые инструмент приобретает от добычи определённых блоков. */
public enum Affinity {
    STONE("Любовь к камню"),
    EARTH("Дружба с землёй"),
    SAND("Песчаная душа"),
    WOOD("Родство с деревом");

    public final String title;

    Affinity(String title) {
        this.title = title;
    }

    public static Affinity of(BlockState s) {
        if (s.isIn(BlockTags.SAND)) return SAND;
        if (s.isIn(BlockTags.SHOVEL_MINEABLE)) return EARTH;
        if (s.isIn(BlockTags.PICKAXE_MINEABLE)) return STONE;
        if (s.isIn(BlockTags.AXE_MINEABLE)) return WOOD;
        return null;
    }
}
