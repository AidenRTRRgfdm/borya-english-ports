package net.donila.friend.wheel;

import java.util.Comparator;
import java.util.List;
import java.util.function.BiPredicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.OwnLoading;
import net.donila.friend.platform.Platform;
import net.donila.friend.task.Уход;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public final class BoryaLocator {
    static final WheelShow.Ответ OPTION = new WheelShow.Ответ(
        Wheel.HIGHLIGHT, "Highlight Borya", true, "Find Borya and highlight him through walls for 10 seconds.");
    private static final List<String> DIRECTIONS = List.of(
        "north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest");
    private static volatile BiPredicate<ServerPlayer, BoryaHighlight> localReply = (player, highlight) -> false;

    private BoryaLocator() {}

    public static void setLocalReply(BiPredicate<ServerPlayer, BoryaHighlight> receiver) {
        localReply = receiver;
    }

    static boolean locate(ServerPlayer player) {
        ServerLevel here = player.level();
        var server = here.getServer();
        if (server == null || server.getPlayerList().getPlayer(player.getUUID()) != player) return false;

        var nearby = here.getEntities(ModEntities.BORYA, BoryaEntity::isAlive).stream()
            .min(Comparator.comparingDouble(player::distanceToSqr));
        if (nearby.isPresent()) {
            BoryaEntity borya = nearby.get();
            var reply = new BoryaHighlight(borya.getUUID(), here.dimension().identifier().toString());
            if (!localReply.test(player, reply) && Platform.get().canSend(player, BoryaHighlight.TYPE)) {
                Platform.get().sendToPlayer(player, reply);
            }
            long distance = Math.round(player.distanceTo(borya));
            String message = "Borya is at " + coordinates(borya.blockPosition()) + " ("
                + distance + (distance == 1 ? " block" : " blocks") + ", " + direction(player, borya) + ").";
            player.sendOverlayMessage(Component.literal(message));
            return true;
        }

        for (ServerLevel level : server.getAllLevels()) {
            if (level == here) continue;
            var others = level.getEntities(ModEntities.BORYA, BoryaEntity::isAlive);
            if (!others.isEmpty()) {
                String message = "Borya is in " + dimensionName(level) + " at " + coordinates(others.get(0).blockPosition()) + ".";
                player.sendOverlayMessage(Component.literal(message));
                return true;
            }
        }

        if (Уход.ушёл(here)) {
            player.sendOverlayMessage(Component.literal("Borya has left this world."));
            return true;
        }
        if (lastKnown(player, here)) return true;
        for (ServerLevel level : server.getAllLevels()) {
            if (level != here && lastKnown(player, level)) return true;
        }
        player.sendOverlayMessage(Component.literal("Borya's location is unknown. No last-known position is available."));
        return true;
    }

    private static boolean lastKnown(ServerPlayer player, ServerLevel level) {
        var records = OwnLoading.rememberedChunks(level);
        if (records.isEmpty()) return false;
        // The existing persistence stores a chunk, not the entity's position or altitude.
        long packed = records.values().stream().min(Comparator.comparingDouble(chunk -> {
            double dx = ChunkPos.getX(chunk) * 16 + 8 - player.getX();
            double dz = ChunkPos.getZ(chunk) * 16 + 8 - player.getZ();
            return dx * dx + dz * dz;
        })).orElseThrow();
        int x = ChunkPos.getX(packed) * 16 + 8;
        int z = ChunkPos.getZ(packed) * 16 + 8;
        String message = "Last known location: near X " + x + ", Z " + z + " in " + dimensionName(level) + ".";
        player.sendOverlayMessage(Component.literal(message));
        return true;
    }

    private static String coordinates(BlockPos pos) {
        return "X " + pos.getX() + ", Y " + pos.getY() + ", Z " + pos.getZ();
    }

    private static String dimensionName(ServerLevel level) {
        String id = level.dimension().identifier().toString();
        return switch (id) {
            case "minecraft:overworld" -> "the Overworld";
            case "minecraft:the_nether" -> "the Nether";
            case "minecraft:the_end" -> "the End";
            default -> id;
        };
    }

    private static String direction(ServerPlayer player, BoryaEntity borya) {
        double dx = borya.getX() - player.getX();
        double dz = borya.getZ() - player.getZ();
        if (dx * dx + dz * dz < 1.0) {
            double dy = borya.getY() - player.getY();
            if (Math.abs(dy) < 1.0) return "beside you";
            return dy > 0 ? "above you" : "below you";
        }
        int octant = (int)Math.round(Math.atan2(dx, -dz) / (Math.PI / 4.0));
        return DIRECTIONS.get(Math.floorMod(octant, DIRECTIONS.size()));
    }
}
