package net.donila.friend.extra;

import net.donila.friend.McFriend;
import net.donila.friend.platform.Platform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A temporary, separately registered actor. Story quests and saved companions use mcfriend:borya. */
public final class FunBorya extends PathfinderMob implements net.donila.friend.face.Faced {
    private static final net.minecraft.network.syncher.EntityDataAccessor<net.minecraft.nbt.CompoundTag> FACE =
        net.minecraft.network.syncher.SynchedEntityData.defineId(FunBorya.class, net.donila.friend.compat.GameData.TAG);
    private final net.donila.friend.face.Eyes eyes = new net.donila.friend.face.Eyes(this, FACE);

    @Override public net.donila.friend.face.Eyes eyes() { return eyes; }
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(FACE, net.donila.friend.face.Eyes.начало());
    }
    @Override public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (eyes != null) eyes.число(key);
    }
    @Override public void onSyncedDataUpdated(java.util.List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> updates) {
        super.onSyncedDataUpdated(updates);
        if (eyes != null) eyes.числа(updates);
    }

    private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE, McFriend.id("fun_borya"));
    public static final EntityType<FunBorya> TYPE = net.minecraft.core.Registry.register(
        BuiltInRegistries.ENTITY_TYPE, KEY, EntityType.Builder.of(FunBorya::new, MobCategory.MISC)
            .sized(0.6f, 1.8f).clientTrackingRange(10).noSave().build(KEY));
    public FunBorya(EntityType<? extends FunBorya> type, Level level) { super(type, level); }
    public static void register() {
        Platform.get().registry().entityAttributes(TYPE, () -> createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.28)
            .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 2));
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.75));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }
    @Override public void tick() {
        super.tick();
        eyes.tick();
        if (level() instanceof ServerLevel && tickCount >= 2400) discard();
    }
}
