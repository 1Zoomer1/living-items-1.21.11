package com.example.livingitems;

import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class LivingComponents {
    public static final ComponentType<LivingState> LIVING = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(LivingItemsMod.MOD_ID, "living"),
            ComponentType.<LivingState>builder().codec(LivingState.CODEC).build());

    private LivingComponents() {}

    /** Вызов нужен, чтобы класс загрузился и компонент зарегистрировался. */
    public static void init() {}
}
