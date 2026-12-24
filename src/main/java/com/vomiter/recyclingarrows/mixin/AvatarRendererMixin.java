package com.vomiter.recyclingarrows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = AvatarRenderer.class)
public class AvatarRendererMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;addLayer(Lnet/minecraft/client/renderer/entity/layers/RenderLayer;)Z"))
    private boolean recyclingarrows$skipVanillaArrowLayer(AvatarRenderer instance, RenderLayer renderLayer, Operation<Boolean> original){
        if(renderLayer instanceof ArrowLayer<?>) return false;
        return original.call(instance, renderLayer);
    }
}
