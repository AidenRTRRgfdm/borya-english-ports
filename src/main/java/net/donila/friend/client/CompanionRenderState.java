package net.donila.friend.client;

import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.client.wheel.ClientBoryaHighlight;
import net.donila.friend.talk.Speaks;

public final class CompanionRenderState extends AvatarRenderState {
    LivingEntity subject;
    float partial;
    boolean pointing;
    String speech = "";

    void capture(LivingEntity entity, float partialTick) {
        subject = entity;
        partial = partialTick;
        if (ClientBoryaHighlight.appliesTo(entity)) outlineColor = 0xFFFFD05A;
        showHat = showJacket = showLeftPants = showRightPants = showLeftSleeve = showRightSleeve = true;
        var offhand = entity.getOffhandItem();
        pointing = (entity instanceof BoryaEntity b && b.показывает()) || offhand.is(ItemTags.FLOWERS)
            || offhand.is(ItemTags.FISHES) || offhand.is(ItemTags.SWORDS) || offhand.is(ItemTags.AXES);
        if (entity.isUsingItem() && entity.getUseItem().is(Items.BOW)) rightArmPose = ArmPose.BOW_AND_ARROW;
        if (entity.isUsingItem() && entity.getUsedItemHand() == InteractionHand.OFF_HAND && entity.getUseItem().is(Items.SHIELD)) leftArmPose = ArmPose.BLOCK;
        speech = entity instanceof Speaks speaker ? speaker.bubble().текст() : "";
    }
}
