package net.donila.friend.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class Gear {
    private Gear() {}

    public static ToolMaterial material(ItemStack stack) {
        if (!(stack.is(ItemTags.SWORDS) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES) || stack.is(ItemTags.AXES))) return null;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (id.startsWith("wooden_")) return ToolMaterial.WOOD;
        if (id.startsWith("stone_") || id.startsWith("copper_")) return ToolMaterial.STONE;
        if (id.startsWith("golden_")) return ToolMaterial.GOLD;
        if (id.startsWith("iron_")) return ToolMaterial.IRON;
        if (id.startsWith("diamond_")) return ToolMaterial.DIAMOND;
        return ToolMaterial.NETHERITE;
    }

    public static boolean armor(ItemStack stack) { return stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.CHEST_ARMOR) || stack.is(ItemTags.LEG_ARMOR) || stack.is(ItemTags.FOOT_ARMOR); }

    public static String armorMaterial(ItemStack stack) {
        Equippable equipment = stack.get(DataComponents.EQUIPPABLE);
        return equipment == null ? "" : equipment.assetId().map(key -> key.identifier().getPath()).orElse("");
    }

    public static EquipmentSlot slot(ItemStack stack) { return stack.get(DataComponents.EQUIPPABLE).slot(); }

    public static double protection(ItemStack stack) {
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        EquipmentSlot slot = slot(stack);
        return mods.compute(Attributes.ARMOR, 0, slot) + mods.compute(Attributes.ARMOR_TOUGHNESS, 0, slot);
    }
}
