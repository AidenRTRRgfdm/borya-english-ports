package net.donila.friend.skills;

import java.util.Objects;
import net.donila.friend.McFriend;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SkillSnapshot(int requestId, boolean accepted, CompoundTag progress) implements CustomPacketPayload {
    public static final Type<SkillSnapshot> TYPE = new Type<>(McFriend.id("skill_snapshot"));
    public static final StreamCodec<FriendlyByteBuf, SkillSnapshot> CODEC =
        CustomPacketPayload.codec(SkillSnapshot::write, SkillSnapshot::read);

    private static SkillSnapshot read(FriendlyByteBuf buf) {
        return new SkillSnapshot(buf.readVarInt(), buf.readBoolean(), Objects.requireNonNull(buf.readNbt()));
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(requestId);
        buf.writeBoolean(accepted);
        buf.writeNbt(progress);
    }

    public Type<SkillSnapshot> type() {
        return TYPE;
    }
}
