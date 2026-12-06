package com.github.teamfossilsarcheology.fossil.item;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

public class ScarabUpgradeTemplate {
    private static final ResourceLocation EMPTY_SLOT_HELMET = new ResourceLocation("item/empty_armor_slot_helmet");
    private static final ResourceLocation EMPTY_SLOT_CHESTPLATE = new ResourceLocation("item/empty_armor_slot_chestplate");
    private static final ResourceLocation EMPTY_SLOT_LEGGINGS = new ResourceLocation("item/empty_armor_slot_leggings");
    private static final ResourceLocation EMPTY_SLOT_BOOTS = new ResourceLocation("item/empty_armor_slot_boots");
    private static final ResourceLocation EMPTY_SLOT_HOE = new ResourceLocation("item/empty_slot_hoe");
    private static final ResourceLocation EMPTY_SLOT_AXE = new ResourceLocation("item/empty_slot_axe");
    private static final ResourceLocation EMPTY_SLOT_SWORD = new ResourceLocation("item/empty_slot_sword");
    private static final ResourceLocation EMPTY_SLOT_SHOVEL = new ResourceLocation("item/empty_slot_shovel");
    private static final ResourceLocation EMPTY_SLOT_PICKAXE = new ResourceLocation("item/empty_slot_pickaxe");
    private static final ResourceLocation EMPTY_SLOT_DIAMOND = new ResourceLocation("item/empty_slot_diamond");

    private static Component description(String key, ChatFormatting format) {
        return Component.translatable(Util.makeDescriptionId("item", FossilMod.location("smithing_template.scarab_upgrade." + key))).withStyle(format);
    }

    private ScarabUpgradeTemplate() {
    }

    private static Component slotDescription(String key) {
        return Component.translatable(Util.makeDescriptionId("item", FossilMod.location("smithing_template.scarab_upgrade." + key)));
    }

    public static SmithingTemplateItem create() {
        return new SmithingTemplateItem(
                description("applies_to", ChatFormatting.BLUE),
                description("ingredients", ChatFormatting.BLUE),
                Component.translatable(Util.makeDescriptionId("upgrade", FossilMod.location("scarab_upgrade"))).withStyle(ChatFormatting.GRAY),
                slotDescription("base_slot_description"),
                slotDescription("additions_slot_description"),
                List.of(EMPTY_SLOT_HELMET, EMPTY_SLOT_SWORD, EMPTY_SLOT_CHESTPLATE, EMPTY_SLOT_PICKAXE, EMPTY_SLOT_LEGGINGS,
                        EMPTY_SLOT_AXE, EMPTY_SLOT_BOOTS, EMPTY_SLOT_HOE, EMPTY_SLOT_SHOVEL),
                List.of(EMPTY_SLOT_DIAMOND)
        );
    }
}
