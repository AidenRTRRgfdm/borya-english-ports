package net.donila.friend.client.wheel;

import java.util.UUID;
import net.donila.friend.client.LocalPlaySession;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.wheel.BoryaHighlight;
import net.donila.friend.wheel.BoryaLocator;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;

@ClientOnly
public final class ClientBoryaHighlight {
    private static final int DURATION_TICKS = 200;
    private static ClientLevel level;
    private static UUID target;
    private static int remaining;

    private ClientBoryaHighlight() {}

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(BoryaHighlight.TYPE, (highlight, context) -> {
            Minecraft client = context.client();
            var recipient = context.player();
            client.execute(() -> {
                if (client.player == recipient) show(client, highlight);
            });
        });
        BoryaLocator.setLocalReply((player, highlight) ->
            LocalPlaySession.deliver(player, client -> show(client, highlight)));
        var platform = Platform.get().client();
        platform.playDisconnect((listener, client) -> clear());
        platform.tickEnd(client -> {
            if (level != null && (client.level != level || --remaining <= 0)) clear();
        });
    }

    private static void show(Minecraft client, BoryaHighlight highlight) {
        if (client.level == null || !client.level.dimension().identifier().toString().equals(highlight.dimension())) return;
        level = client.level;
        target = highlight.entity();
        remaining = DURATION_TICKS;
    }

    private static void clear() {
        level = null;
        target = null;
        remaining = 0;
    }

    public static boolean appliesTo(LivingEntity entity) {
        return target != null && entity.level() == level && entity.getType() == ModEntities.BORYA
            && target.equals(entity.getUUID());
    }
}
