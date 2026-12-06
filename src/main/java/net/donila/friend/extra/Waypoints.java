package net.donila.friend.extra;

import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.TreeMap;
import net.donila.friend.McFriend;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

final class Waypoints extends SavedData {
    final Map<String, BlockPos> places = new TreeMap<>();
    private Waypoints() {}
    private Waypoints(Map<String,BlockPos> saved) { places.putAll(saved); }
    static final SavedDataType<Waypoints> TYPE = new SavedDataType<>(McFriend.id("waypoints"), Waypoints::new,
        Codec.unboundedMap(Codec.STRING, BlockPos.CODEC).xmap(Waypoints::new, data -> data.places),null);
}
