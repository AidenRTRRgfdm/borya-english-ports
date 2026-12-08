package net.donila.friend.skills;

import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkillRequest(int requestId, String branch, String node) implements CustomPacketPayload {
    public static final Type<SkillRequest> TYPE = new Type<>(McFriend.id("skill_request"));
    public static final StreamCodec<FriendlyByteBuf, SkillRequest> CODEC =
        CustomPacketPayload.codec(SkillRequest::write, SkillRequest::read);

    private static SkillRequest read(FriendlyByteBuf buf) {
        return new SkillRequest(buf.readVarInt(), buf.readUtf(24), buf.readUtf(40));
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(requestId);
        buf.writeUtf(branch, 24);
        buf.writeUtf(node, 40);
    }

    public Type<SkillRequest> type() {
        return TYPE;
    }
}
