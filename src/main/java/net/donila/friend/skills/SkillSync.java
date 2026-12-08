package net.donila.friend.skills;

import java.util.function.BiPredicate;
import net.donila.friend.platform.Platform;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class SkillSync {
    private static volatile BiPredicate<ServerPlayer, SkillSnapshot> localReply = (player, snapshot) -> false;

    private SkillSync() {}

    static void register() {
        var platform = Platform.get();
        var network = platform.network();
        network.s2c(SkillSnapshot.TYPE, SkillSnapshot.CODEC);
        network.c2s(SkillRequest.TYPE, SkillRequest.CODEC);
        network.onServer(SkillRequest.TYPE, (request, ctx) ->
            ctx.execute(() -> handle(ctx.player(), request)));
        platform.events().playerJoin((player, server) -> send(player, snapshot(0, false)));
        platform.events().serverTickEnd(SkillSync::tick);
    }

    public static void setLocalReply(BiPredicate<ServerPlayer, SkillSnapshot> receiver) {
        localReply = receiver;
    }

    private static SkillSnapshot snapshot(int id, boolean accepted) {
        return new SkillSnapshot(id, accepted, WorldSkills.get().save(new CompoundTag(), null));
    }

    private static void send(ServerPlayer player, SkillSnapshot snapshot) {
        if (!localReply.test(player, snapshot) && Platform.get().canSend(player, SkillSnapshot.TYPE)) {
            Platform.get().sendToPlayer(player, snapshot);
        }
    }

    private static void broadcast(MinecraftServer server, ServerPlayer buyer, SkillSnapshot snapshot) {
        WorldSkills world = WorldSkills.get();
        world.lastBroadcast = snapshot.progress();
        world.lastRevision = world.revision.get();
        var update = new SkillSnapshot(0, false, snapshot.progress());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            send(player, player == buyer ? snapshot : update);
        }
    }

    private static void tick(MinecraftServer server) {
        WorldSkills world = WorldSkills.get();
        if (server.getPlayerList().getPlayers().isEmpty()) return;
        // Ordinary passage of time changes the point meter each tick. Sample it every
        // five seconds; other gameplay changes are coalesced at the end of their tick.
        if (world.revision.get() == world.lastRevision && server.getTickCount() % 100 != 0) return;
        var snapshot = snapshot(0, false);
        world.lastRevision = world.revision.get();
        if (!snapshot.progress().equals(world.lastBroadcast)) broadcast(server, null, snapshot);
    }

    /** Called on the server thread by both the packet handler and integrated-host transport. */
    public static void handle(ServerPlayer player, SkillRequest request) {
        MinecraftServer server = player.level().getServer();
        if (server == null || server.getPlayerList().getPlayer(player.getUUID()) != player) return;
        int id = request.requestId();
        if (id == 0 && request.branch().equals("mine_window")) {
            if (OpenSkills.шахта() && !player.isSpectator()) {
                if (request.node().equals("opened")) MineProgress.окноШахтыОткрылось();
                if (request.node().equals("returned")) MineProgress.вИгре();
            }
            return;
        }
        if (id == 0 && request.branch().isEmpty() && request.node().isEmpty()) {
            send(player, snapshot(0, false));
        } else if (id > 0) {
            boolean accepted = player.isAlive() && !player.isSpectator()
                && SkillRules.purchase(request.branch(), request.node());
            var response = snapshot(id, accepted);
            if (accepted) broadcast(server, player, response);
            else send(player, response);
        }
    }
}
