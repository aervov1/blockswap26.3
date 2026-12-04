package com.example.blockswap.mixin;

import com.example.blockswap.BlockSwapConfig;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.sound.BlockSoundGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Step / break / place / hit sounds and "has break particles" follow the fake block (client thread only). */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class BlockStateEffectsMixin {

    @Inject(method = "getSoundGroup", at = @At("HEAD"), cancellable = true, require = 0)
    private void blockswap$sounds(CallbackInfoReturnable<BlockSoundGroup> cir) {
        if (BlockSwapConfig.busy) return;
        Block fake = BlockSwapConfig.soundReplacementFor(((BlockState) (Object) this).getBlock());
        if (fake == null || !BlockSwapConfig.onClientThread()) return;
        BlockSwapConfig.busy = true;
        try {
            cir.setReturnValue(fake.getDefaultState().getSoundGroup());
        } finally {
            BlockSwapConfig.busy = false;
        }
    }

    @Inject(method = "hasBlockBreakParticles", at = @At("HEAD"), cancellable = true, require = 0)
    private void blockswap$hasParticles(CallbackInfoReturnable<Boolean> cir) {
        if (BlockSwapConfig.busy) return;
        Block fake = BlockSwapConfig.particleReplacementFor(((BlockState) (Object) this).getBlock());
        if (fake == null || !BlockSwapConfig.onClientThread()) return;
        BlockSwapConfig.busy = true;
        try {
            cir.setReturnValue(fake.getDefaultState().hasBlockBreakParticles());
        } finally {
            BlockSwapConfig.busy = false;
        }
    }
}
