package net.donila.friend.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.SimpleContainer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import java.util.Optional;
import java.util.stream.Stream;

public final class GameData {
    private GameData() {}
    public static final EntityDataSerializer<CompoundTag> TAG = new EntityDataSerializer<>() {
        public net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.RegistryFriendlyByteBuf, CompoundTag> codec() { return ByteBufCodecs.COMPOUND_TAG; }
        public CompoundTag copy(CompoundTag value) { return value.copy(); }
    };
    static { EntityDataSerializers.registerSerializer(TAG); }

    public static CompoundTag writeStack(HolderLookup.Provider lookup, ItemStack stack) {
        return (CompoundTag)ItemStack.CODEC.encodeStart(lookup.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }
    public static Optional<ItemStack> readStack(HolderLookup.Provider lookup, CompoundTag tag) {
        return ItemStack.CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE), tag).result();
    }
    public static ListTag saveBag(SimpleContainer bag, HolderLookup.Provider lookup) {
        ListTag result = new ListTag();
        for (int i=0; i<bag.getContainerSize(); i++) if (!bag.getItem(i).isEmpty()) result.add(writeStack(lookup, bag.getItem(i)));
        return result;
    }
    public static void loadBag(SimpleContainer bag, ListTag items, HolderLookup.Provider lookup) {
        bag.clearContent();
        for (Tag entry : items) if (entry instanceof CompoundTag tag) readStack(lookup, tag).ifPresent(bag::addItem);
    }
    public static Stream<MobEffectInstance> foodEffects(ItemStack stack) {
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        if (consumable == null) return Stream.empty();
        return consumable.onConsumeEffects().stream().filter(ApplyStatusEffectsConsumeEffect.class::isInstance).map(ApplyStatusEffectsConsumeEffect.class::cast).flatMap(effect -> effect.effects().stream());
    }
    public static void notifySound(net.minecraft.world.entity.player.Player player, SoundEvent what, SoundSource source, float volume, float pitch) {
        if (!(player instanceof ServerPlayer who)) return;
        who.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(what), source, who.getX(), who.getY(), who.getZ(), volume, pitch, who.getRandom().nextLong()));
    }
    public static BlockPos respawnPos(ServerPlayer player) {
        return player.getRespawnConfig() == null ? null : player.getRespawnConfig().respawnData().pos();
    }
    public static ResourceKey<Level> respawnDimension(ServerPlayer player) {
        return player.getRespawnConfig() == null ? null : player.getRespawnConfig().respawnData().dimension();
    }
}
