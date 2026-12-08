package net.donila.friend.client.skills;

import java.util.function.Consumer;
import net.donila.friend.client.LocalPlaySession;
import net.donila.friend.platform.ClientOnly;
import net.donila.friend.platform.Platform;
import net.donila.friend.skills.SkillRequest;
import net.donila.friend.skills.SkillSnapshot;
import net.donila.friend.skills.SkillSync;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;

@ClientOnly
public final class ClientSkills {
    private record Purchase(int id, Screen screen, Consumer<Boolean> outcome, long started) {}

    // These fields belong to the client thread. The Fabric sender identifies the
    // connection that received a snapshot, including while changing servers.
    private static ClientPacketListener listener;
    private static PacketSender sender;
    private static boolean received;
    private static boolean requested;
    private static boolean mineWindowOpen;
    private static int nextId;
    private static Purchase pending;

    private ClientSkills() {}

    public static void register() {
        ClientPlayConnectionEvents.JOIN.register((connection, responseSender, client) -> {
            clear();
            listener = connection;
            sender = responseSender;
            if (LocalPlaySession.isHost(connection)) {
                received = true;
            } else {
                WorldSkills.beginClientView();
            }
            refresh();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> {
            if (connection == listener) clear();
        });
        ClientPlayNetworking.registerGlobalReceiver(SkillSnapshot.TYPE, (snapshot, context) -> {
            PacketSender source = context.responseSender();
            context.client().execute(() -> {
                if (sender == source && !LocalPlaySession.isHost(listener)) receive(context.client(), snapshot);
            });
        });
        SkillSync.setLocalReply((player, snapshot) ->
            LocalPlaySession.deliver(player, client -> receive(client, snapshot)));
        Platform.get().client().tickEnd(client -> {
            if (listener == null) return;
            if (!requested && !received) refresh();
            if (pending != null && Util.getMillis() - pending.started() > 8000L) {
                complete(client, false);
            }
        });
    }

    private static void clear() {
        listener = null;
        sender = null;
        pending = null;
        received = false;
        requested = false;
        mineWindowOpen = false;
        WorldSkills.clearClientView();
    }

    private static boolean connected(Minecraft client) {
        return listener != null && client.getConnection() == listener && listener.getConnection().isConnected();
    }

    private static boolean send(SkillRequest request) {
        if (!connected(Minecraft.getInstance())) return false;
        if (!LocalPlaySession.isHost(listener) && !Platform.get().canSendToServer(SkillRequest.TYPE)) return false;
        return LocalPlaySession.send(request, player -> SkillSync.handle(player, request));
    }

    private static void refresh() {
        requested = send(new SkillRequest(0, "", ""));
    }

    private static void receive(Minecraft client, SkillSnapshot snapshot) {
        if (!connected(client)) return;
        if (!LocalPlaySession.isHost(listener)) WorldSkills.applyClientSnapshot(snapshot.progress());
        received = true;
        if (pending != null && pending.id() == snapshot.requestId()) complete(client, snapshot.accepted());
    }

    public static void buy(Screen screen, String branch, String node, Consumer<Boolean> outcome) {
        Minecraft client = Minecraft.getInstance();
        if (client.screen != screen || !connected(client)) return;
        if (!received || pending != null) {
            outcome.accept(false);
            return;
        }
        nextId = nextId == Integer.MAX_VALUE ? 1 : nextId + 1;
        pending = new Purchase(nextId, screen, outcome, Util.getMillis());
        if (!send(new SkillRequest(nextId, branch, node))) complete(client, false);
    }

    private static void complete(Minecraft client, boolean accepted) {
        Purchase purchase = pending;
        pending = null;
        if (connected(client) && client.screen == purchase.screen()) purchase.outcome().accept(accepted);
    }

    static void mineOpened() {
        mineWindowOpen = send(new SkillRequest(0, "mine_window", "opened"));
    }

    public static void returnedToGame() {
        if (mineWindowOpen) {
            mineWindowOpen = false;
            send(new SkillRequest(0, "mine_window", "returned"));
        }
    }
}
