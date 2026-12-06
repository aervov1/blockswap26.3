package com.example.blockswap.mixin;

import com.example.blockswap.BlockSwapConfig;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shows the fake block's name for swapped items (tooltips, hotbar name, etc). */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void blockswap$swapName(CallbackInfoReturnable<Text> cir) {
        ItemStack self = (ItemStack) (Object) this;
        Block fake = BlockSwapConfig.fakeBlockForItem(self.getItem());
        if (fake == null) return;
        if (self.contains(DataComponentTypes.CUSTOM_NAME)) return;   // respect anvil-renamed items
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || !mc.isOnThread()) return;                  // leave server-side logic alone
        cir.setReturnValue(fake.getName());
    }
}
