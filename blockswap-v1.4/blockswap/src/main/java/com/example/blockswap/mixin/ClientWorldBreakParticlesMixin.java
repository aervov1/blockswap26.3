package com.example.blockswap.mixin;

import com.example.blockswap.BlockSwapConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Block-breaking burst particles use the fake block's texture. */
@Mixin(ClientWorld.class)
public abstract class ClientWorldBreakParticlesMixin {
    @ModifyVariable(method = "addBlockBreakParticles", at = @At("HEAD"), argsOnly = true, require = 0)
    private BlockState blockswap$breakParticleState(BlockState state) {
        Block fake = BlockSwapConfig.particleReplacementFor(state.getBlock());
        return fake == null ? state : fake.getDefaultState();
    }
}
