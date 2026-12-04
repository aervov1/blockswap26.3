package com.example.blockswap.mixin;

import com.example.blockswap.BlockSwapConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.particle.BlockStateParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Walking / sprinting / landing particles use the fake block's texture. */
@Mixin(BlockStateParticleEffect.class)
public abstract class BlockStateParticleEffectMixin {
    @Inject(method = "getBlockState", at = @At("RETURN"), cancellable = true, require = 0)
    private void blockswap$particleState(CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        if (state == null) return;
        Block fake = BlockSwapConfig.particleReplacementFor(state.getBlock());
        if (fake == null || !BlockSwapConfig.onClientThread()) return;
        cir.setReturnValue(fake.getDefaultState());
    }
}
