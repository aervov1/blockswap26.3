package com.example.blockswap.mixin;

import com.example.blockswap.BlockSwapConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockRenderManager.class)
public abstract class BlockRenderManagerMixin {
    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true)
    private void blockswap$swapModel(BlockState state, CallbackInfoReturnable<BlockStateModel> cir) {
        Block replacement = BlockSwapConfig.replacementFor(state.getBlock());
        if (replacement != null) {
            // Go straight to BlockModels so we don't recurse into this mixin.
            cir.setReturnValue(((BlockRenderManager) (Object) this).getModels().getModel(replacement.getDefaultState()));
        }
    }
}
