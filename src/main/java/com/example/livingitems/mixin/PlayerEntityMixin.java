package com.example.livingitems.mixin;

import com.example.livingitems.LivingData;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ускоряет добычу блоков тем инструментом, который «полюбил» этот материал. */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(method = "getBlockBreakingSpeed", at = @At("RETURN"), cancellable = true)
    private void livingitems$affinityBoost(BlockState block, CallbackInfoReturnable<Float> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        ItemStack stack = self.getMainHandStack();
        float mult = LivingData.breakMultiplier(stack, block);
        if (mult != 1.0f) {
            cir.setReturnValue(cir.getReturnValueF() * mult);
        }
    }
}
