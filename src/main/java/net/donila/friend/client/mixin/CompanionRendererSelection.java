package net.donila.friend.client.mixin;

import java.util.Map;
import net.donila.friend.client.CompanionRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
abstract class CompanionRendererSelection {
    @Shadow private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;

    // Vanilla dispatches avatar render states to the player renderer before consulting the entity type.
    @Inject(
        method = "getRenderer(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;)Lnet/minecraft/client/renderer/entity/EntityRenderer;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void selectCompanionRenderer(EntityRenderState state, CallbackInfoReturnable<EntityRenderer<?, ?>> result) {
        if (state instanceof CompanionRenderState) {
            EntityRenderer<?, ?> renderer = renderers.get(state.entityType);
            if (renderer != null) result.setReturnValue(renderer);
        }
    }
}
