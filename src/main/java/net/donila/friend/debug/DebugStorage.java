package net.donila.friend.debug;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** Preserves registry-aware entity data when a diagnostic captures or restores a test fixture. */
final class DebugStorage {
    static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> COAL_ORES = blockTag("coal_ores");
    static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SAPLINGS = blockTag("saplings");

    private static net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> blockTag(String path) {
        return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                net.minecraft.resources.Identifier.withDefaultNamespace(path));
    }

    static void unbreakable(net.minecraft.world.item.ItemStack stack) {
        var component = net.minecraft.core.component.DataComponents.UNBREAKABLE;
        var tooltip = net.minecraft.core.component.DataComponents.TOOLTIP_DISPLAY;
        stack.set(component, net.minecraft.util.Unit.INSTANCE);
        stack.set(tooltip, stack.getOrDefault(tooltip, net.minecraft.world.item.component.TooltipDisplay.DEFAULT).withHidden(component, true));
    }

    private DebugStorage() {}

    static CompoundTag save(Entity entity) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    static void load(Entity entity, CompoundTag tag) {
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), tag));
    }

    static Direction cardinal(int x, int y, int z) {
        return Math.abs(x) + Math.abs(y) + Math.abs(z) == 1 ? Direction.getNearest(x, y, z, null) : null;
    }
}
