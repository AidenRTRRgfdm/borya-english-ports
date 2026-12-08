package net.donila.friend.client;

import java.util.UUID;
import java.util.function.Consumer;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

@ClientOnly
public final class LocalPlaySession {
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

    private LocalPlaySession() {}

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
    }

    public static boolean isHost(ClientPacketListener listener) {
        Session session = current;
        return session != null && session.listener == listener;
    }

    public static boolean send(CustomPacketPayload payload, Consumer<ServerPlayer> action) {
        Minecraft client = Minecraft.getInstance();
        Session session = current;
        if (session == null) {
            ClientPacketListener listener = client.getConnection();
            if (listener != null && !listener.getConnection().isMemoryConnection()) {
                Platform.get().sendToServer(payload);
                return true;
            }
            return false;
        }
        if (!session.active(client)) return false;
        session.server.execute(() -> {
            if (current != session || !session.listener.getConnection().isConnected()) return;
            ServerPlayer player = session.server.getPlayerList().getPlayer(session.host);
            if (session.owns(player)) action.accept(player);
        });
        return true;
    }

    public static boolean deliver(ServerPlayer player, Consumer<Minecraft> receive) {
        Session session = current;
        if (session == null || !session.owns(player)) return false;
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (session.active(client)) receive.accept(client);
        });
        return true;
    }

}
