package io.github.alexf6.faunacriolla.item;

import io.github.alexf6.faunacriolla.entity.PoisonDartEntity;
import io.github.alexf6.faunacriolla.entity.ModEntities;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Habilidades activas de los ítems de fauna, separadas del registro de ítems.
 */
public final class ItemAbilities {

    private ItemAbilities() {
    }

    public static InteractionResult useCondorFeather(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack elytra = findRepairableElytra(player);
        if (elytra.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            elytra.setDamageValue(Math.max(0, elytra.getDamageValue() - 65));
            stack.consume(1, player);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    private static ItemStack findRepairableElytra(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(Items.ELYTRA) && chest.isDamaged()) {
            return chest;
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(Items.ELYTRA) && offhand.isDamaged()) {
            return offhand;
        }
        return ItemStack.EMPTY;
    }

    public static InteractionResult usePoisonDart(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            PoisonDartEntity dart = new PoisonDartEntity(ModEntities.POISON_DART, player, level);
            dart.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
            dart.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.1F, 1.0F);
            level.addFreshEntity(dart);
            stack.consume(1, player);
            player.getCooldowns().addCooldown(stack, 12);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.8F, 1.45F);
        }
        return InteractionResult.SUCCESS;
    }
}
