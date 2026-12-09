package net.donila.friend.wheel;

import java.util.UUID;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BoryaHighlight(UUID entity, String dimension) implements CustomPacketPayload {
    public static final Type<BoryaHighlight> TYPE = new Type<>(McFriend.id("borya_highlight"));
    public static final StreamCodec<FriendlyByteBuf, BoryaHighlight> CODEC =
        CustomPacketPayload.codec(BoryaHighlight::write, BoryaHighlight::read);

    private void write(FriendlyByteBuf buf) {
        buf.writeUUID(entity);
        buf.writeUtf(dimension);
    }

    private static BoryaHighlight read(FriendlyByteBuf buf) {
        return new BoryaHighlight(buf.readUUID(), buf.readUtf());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
