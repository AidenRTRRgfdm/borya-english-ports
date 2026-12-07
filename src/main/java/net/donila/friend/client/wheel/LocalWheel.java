package net.donila.friend.client.wheel;

import java.util.UUID;
import java.util.function.Consumer;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelAsk;
import net.donila.friend.wheel.WheelPick;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

@ClientOnly
public final class LocalWheel {
    private record Session(IntegratedServer server, ClientPacketListener listener, UUID host) {
        boolean owns(ServerPlayer player) {
            return player != null && player.level().getServer() == server
                && player.getUUID().equals(host) && server.isSingleplayerOwner(player.nameAndId());
        }

        boolean active(Minecraft client) {
            return current == this && client.getSingleplayerServer() == server
                && client.getConnection() == listener && listener.getConnection().isConnected();
        }
    }

    private static volatile Session current;

    private LocalWheel() {}

    public static void register() {
        var platform = Platform.get().client();
        platform.playJoin((listener, client) -> {
            IntegratedServer server = client.getSingleplayerServer();
            current = server != null && listener.getConnection().isMemoryConnection()
                ? new Session(server, listener, listener.getLocalGameProfile().id()) : null;
        });
        platform.playDisconnect((listener, client) -> {
            Session session = current;
            if (session != null && session.listener == listener) current = null;
        });
        Wheel.setLocalReply(LocalWheel::reply);
    }

    public static void ask(WheelAsk request) {
        send(request, player -> Wheel.открыть(player, request));
    }

    public static void pick(WheelPick choice) {
        send(choice, player -> Wheel.выбрал(player, choice));
    }

    private static void send(CustomPacketPayload payload, Consumer<ServerPlayer> action) {
        Minecraft client = Minecraft.getInstance();
        Session session = current;
        if (session == null) {
            ClientPacketListener listener = client.getConnection();
            if (listener != null && !listener.getConnection().isMemoryConnection()) {
                Platform.get().sendToServer(payload);
            }
            return;
        }
        if (!session.active(client)) return;
        session.server.execute(() -> {
            if (current != session || !session.listener.getConnection().isConnected()) return;
            ServerPlayer player = session.server.getPlayerList().getPlayer(session.host);
            if (session.owns(player)) action.accept(player);
        });
    }

    private static boolean reply(ServerPlayer player, WheelShow response) {
        Session session = current;
        if (session == null || !session.owns(player)) return false;
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (session.active(client)) show(client, response);
        });
        return true;
    }

    public static void show(Minecraft client, WheelShow response) {
        var screen = client.screen;
        if (screen == null || screen instanceof SkillsScreen skills && skills.shouldCloseOnEsc()) {
            client.setScreen(new WheelScreen(response));
        }
    }
}
