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

/** Material de las botas de caimán: protegen como el hierro y agilizan el paso por el agua. */
final class CaimanArmor {

    /** Equivale a un nivel de Agilidad acuática, y se suma a ella. */
    private static final double WATER_EFFICIENCY = 0.33;

    static final ArmorMaterial MATERIAL = new ArmorMaterial(
            14,
            Map.of(ArmorType.BOOTS, 2),
            10,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            ModTags.REPAIRS_CAIMAN_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, FaunaCriollaMod.id("caiman")));

    private CaimanArmor() {
    }

    static ItemAttributeModifiers bootsAttributes() {
        return MATERIAL.createAttributes(ArmorType.BOOTS).withModifierAdded(
                Attributes.WATER_MOVEMENT_EFFICIENCY,
                new AttributeModifier(FaunaCriollaMod.id("caiman_boots"), WATER_EFFICIENCY,
                        AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.FEET);
    }
}
