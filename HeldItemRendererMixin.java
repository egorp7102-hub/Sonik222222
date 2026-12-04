package dev.aura.mixin;

import dev.aura.ModuleManager;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                          Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                          MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                                          CallbackInfo ci) {
        if (item.getItem() instanceof ShieldItem && ModuleManager.isEnabled("low_shield")) {
            double offset = ModuleManager.getSlider("shield_offset", 45.0) / 100.0;
            matrices.translate(0.0, -0.22 * offset, 0.0);
        }
    }
}
