package net.donila.friend.client;

import net.donila.friend.extra.FunBorya;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;

public class FunBoryaRenderer extends HumanoidMobRenderer<FunBorya, AvatarRenderState, PlayerModel> {
    private static final Identifier SKIN = net.donila.friend.McFriend.id("textures/entity/borya2.png");
    public FunBoryaRenderer(Context context) {
        super(context, new BoryaModel(context.bakeLayer(ModelLayers.PLAYER_SLIM)), 0.5F);
        addLayer(new FaceLayer(this));
        addLayer(new net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer<>(this,
            net.minecraft.client.renderer.entity.ArmorModelSet.bake(ModelLayers.PLAYER_SLIM_ARMOR, context.getModelSet(), net.minecraft.client.model.HumanoidModel<AvatarRenderState>::new), context.getEquipmentRenderer()));
    }
    @Override public AvatarRenderState createRenderState() { return new CompanionRenderState(); }
    @Override public void extractRenderState(FunBorya entity, AvatarRenderState state, float partial) {
        super.extractRenderState(entity, state, partial);
        ((CompanionRenderState)state).capture(entity, partial);
    }
    @Override public Identifier getTextureLocation(AvatarRenderState state) { return SKIN; }
}
