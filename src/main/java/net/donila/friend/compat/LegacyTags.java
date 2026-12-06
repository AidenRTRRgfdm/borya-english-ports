package net.donila.friend.compat;

import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class LegacyTags {
    public static final MapCodec<CompoundTag> ROOT = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

    private LegacyTags() {}

    public static <T extends SavedData> SavedDataType<T> saved(String name, Supplier<T> factory,
            BiFunction<CompoundTag, HolderLookup.Provider, T> reader, Function<T, CompoundTag> writer) {
        return new SavedDataType<>(Identifier.withDefaultNamespace(name), factory,
                CompoundTag.CODEC.xmap(tag -> reader.apply(tag, null), writer), null);
    }
}
