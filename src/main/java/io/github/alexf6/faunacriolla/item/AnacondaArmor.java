package io.github.alexf6.faunacriolla.item;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.ModTags;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Material del pantalón de anaconda: protege como la malla y deja moverse más rápido agachado. */
final class AnacondaArmor {

    /** Equivale a dos niveles de Paso sigiloso, y se suma a él. */
    private static final double SNEAKING_SPEED = 0.3;

    static final ArmorMaterial MATERIAL = new ArmorMaterial(
            14,
            Map.of(ArmorType.LEGGINGS, 4),
            12,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            ModTags.REPAIRS_ANACONDA_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, FaunaCriollaMod.id("anaconda")));

    private AnacondaArmor() {
    }

    static ItemAttributeModifiers leggingsAttributes() {
        return MATERIAL.createAttributes(ArmorType.LEGGINGS).withModifierAdded(
                Attributes.SNEAKING_SPEED,
                new AttributeModifier(FaunaCriollaMod.id("anaconda_leggings"), SNEAKING_SPEED,
                        AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.LEGS);
    }
}
