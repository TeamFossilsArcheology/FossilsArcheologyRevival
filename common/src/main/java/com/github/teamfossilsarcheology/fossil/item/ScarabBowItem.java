package com.github.teamfossilsarcheology.fossil.item;

import com.github.teamfossilsarcheology.fossil.enchantment.EnchantmentUtil;
import com.github.teamfossilsarcheology.fossil.entity.ScarabBowArrow;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public class ScarabBowItem extends BowItem {
    private static final float SAVE_ARROW_CHANCE = 0.66f;

    public ScarabBowItem(Properties properties) {
        super(properties);
    }

    private AbstractArrow createArrow(ArrowItem arrowItem, Level level, ItemStack projectileStack, Player player) {
        AbstractArrow abstractArrow = arrowItem.createArrow(level, projectileStack, player);
        if (abstractArrow instanceof ScarabBowArrow arrow) {
            arrow.fossilsArcheologyRevival$setShotFromScarabBow(true);
        }
        return abstractArrow;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (livingEntity instanceof Player player) {
            int infinity = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack);
            boolean creative = player.getAbilities().instabuild || infinity > 0;
            ItemStack projectileStack = player.getProjectile(stack);
            if (!projectileStack.isEmpty() || creative) {
                if (projectileStack.isEmpty()) {
                    projectileStack = new ItemStack(Items.ARROW);
                }

                int i = getUseDuration(stack) - timeCharged;
                float f = getPowerForTime(i);
                if (f >= 0.1) {
                    boolean bl2 = creative && projectileStack.is(Items.ARROW);
                    boolean specialArrow = projectileStack.is(Items.SPECTRAL_ARROW) || projectileStack.is(Items.TIPPED_ARROW);
                    boolean canSaveArrow = infinity > 1 && specialArrow;
                    //Only the server knows the result of the roll. The client keeps the arrow until the server syncs the inventory
                    boolean saveArrow = canSaveArrow && (level.isClientSide || player.getRandom().nextFloat() < SAVE_ARROW_CHANCE);
                    if (!level.isClientSide) {
                        ArrowItem arrowItem = (ArrowItem)(projectileStack.getItem() instanceof ArrowItem ? projectileStack.getItem() : Items.ARROW);
                        AbstractArrow abstractArrow = createArrow(arrowItem, level, projectileStack, player);
                        abstractArrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, f * 3.0F, 1.0F);
                        if (f == 1.0F) {
                            abstractArrow.setCritArrow(true);
                        }

                        int j = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
                        if (j > 0) {
                            abstractArrow.setBaseDamage(abstractArrow.getBaseDamage() + j * 0.5 + 0.5);
                        }

                        int k = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
                        if (k > 0) {
                            abstractArrow.setKnockback(k);
                        }

                        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
                            abstractArrow.setSecondsOnFire(100);
                            if (abstractArrow instanceof ScarabBowArrow arrow) {
                                arrow.fossilsArcheologyRevival$setImprovedFlame(EnchantmentUtil.hasImprovedFlame(stack));
                            }
                        }

                        stack.hurtAndBreak(1, player, player2 -> player2.broadcastBreakEvent(player.getUsedItemHand()));
                        if (bl2 || saveArrow || player.getAbilities().instabuild && specialArrow) {
                            abstractArrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                        }

                        level.addFreshEntity(abstractArrow);
                    }

                    level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.ARROW_SHOOT,
                            SoundSource.PLAYERS,
                            1.0F,
                            1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + f * 0.5F
                    );
                    if (!bl2 && !saveArrow && !player.getAbilities().instabuild) {
                        projectileStack.shrink(1);
                        if (projectileStack.isEmpty()) {
                            player.getInventory().removeItem(projectileStack);
                        }
                    }

                    player.awardStat(Stats.ITEM_USED.get(this));
                }
            }
        }
    }

    @Override
    public int getEnchantmentValue() {
        return 8;
    }
}
