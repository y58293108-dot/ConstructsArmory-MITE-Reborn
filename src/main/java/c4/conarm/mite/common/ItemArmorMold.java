/*
 * Construct's Armory (conarm) - Minecraft 1.6.4-MITE FishModLoader 3.4 Port
 * Original Library Copyright (C) 2018-2019 C4
 * Upstream Project: https://github.com/TheIllusiveC4/ConstructsArmory
 *
 * Modified in 2026-12 for Minecraft 1.6.4-MITE (MITE 196) & FishModLoader >= 3.4.0:
 * Adapted modular armor mechanics, 3D armor/accessory rendering, MITE damage/protection
 * formulas, TConstruct-MITE dynamic TinkerAddonApi linkage, and EMI integration.
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This library is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this library (see LICENSE, COPYING.LESSER, and COPYING.GPL3).
 * If not, see <https://www.gnu.org/licenses/>.
 */
package c4.conarm.mite.common;

import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import slimeknights.tconstruct.mite.lib.CastTierSystem;

import java.util.List;

public class ItemArmorMold extends Item {
    @Override public int getItemEnchantability() { return 0; }

    public static final int KIND_PATTERN = 0;
    public static final int KIND_CLAY_CAST = 1;
    public static final int KIND_METAL_CAST = 2;

    public final int moldKind;
    public final String shapeKey;
    public final String cnShapeName;
    public final int ingotCost;

    public ItemArmorMold(int id, int moldKind, String shapeKey, String cnShapeName, int ingotCost) {
        super(id, moldKind == KIND_PATTERN ? Material.wood : (moldKind == KIND_CLAY_CAST ? Material.hardened_clay : Material.gold),
                "conarm:" + (moldKind == KIND_PATTERN ? "patterns/" : (moldKind == KIND_CLAY_CAST ? "clay_casts/" : "casts/")) + shapeKey);
        this.moldKind = moldKind;
        this.shapeKey = shapeKey;
        this.cnShapeName = cnShapeName;
        this.ingotCost = ingotCost;
        String folder = moldKind == KIND_PATTERN ? "patterns/" : (moldKind == KIND_CLAY_CAST ? "clay_casts/" : "casts/");
        String suffix = moldKind == KIND_PATTERN ? "_pattern" : (moldKind == KIND_CLAY_CAST ? "_clay_cast" : "_cast");
        this.setUnlocalizedName("conarm." + shapeKey + suffix);
        this.setTextureName("conarm:" + folder + shapeKey);
        this.setMaxStackSize(moldKind == KIND_CLAY_CAST ? 16 : (moldKind == KIND_METAL_CAST ? 16 : 64));
        this.setCreativeTab(ConArmCreativeTab.tab());
        this.setCraftingDifficultyAsComponent(1.0f);
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (this.moldKind == KIND_METAL_CAST) {
            return CastTierSystem.getTierTintRgb(CastTierSystem.getCastTier(stack));
        }
        return 0xFFFFFF;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        if (this.moldKind == KIND_METAL_CAST) {
            for (int tier : CastTierSystem.ALL_METAL_CAST_TIERS) {
                list.add(CastTierSystem.withCastTier(new ItemStack(this, 1, 0), tier));
            }
            return;
        }
        list.add(new ItemStack(itemId, 1, 0));
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (this.moldKind == KIND_PATTERN) return this.cnShapeName + "模板";
        if (this.moldKind == KIND_CLAY_CAST) return this.cnShapeName + "粘土铸模 [Lv.2 一次性]";
        int tier = CastTierSystem.getCastTier(stack);
        return this.cnShapeName + CastTierSystem.getTierShortName(tier) + "铸模 [Lv." + tier + "]";
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        return getItemStackDisplayName(stack);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        info.add(EnumChatFormatting.GRAY + "部件消耗: " + this.ingotCost + "锭 (" + (this.ingotCost * 144) + "mB)");
        if (this.moldKind == KIND_PATTERN) {
            info.add(EnumChatFormatting.DARK_GRAY + "部件台/组装台制非金属件");
            info.add(EnumChatFormatting.DARK_GRAY + "部件台配2锭金属可直接制铸模");
        } else if (this.moldKind == KIND_CLAY_CAST) {
            info.add(EnumChatFormatting.GOLD + "品质: [粗陶 Lv.2] (消耗型)");
            info.add(EnumChatFormatting.GRAY + "可浇筑: 铜/银/金等Lv.2护甲件");
        } else {
            int tier = CastTierSystem.getCastTier(stack);
            info.add(EnumChatFormatting.GREEN + "品质: " + CastTierSystem.getTierBadge(tier) + EnumChatFormatting.GREEN + " 永久");
            info.add(EnumChatFormatting.AQUA + "可浇筑 ≤ Lv." + tier + " 同级及低阶护甲件");
            if (tier < CastTierSystem.TIER_VIBRANIUM) {
                info.add(EnumChatFormatting.DARK_GRAY + "部件台配2锭高阶金属可升阶");
            }
        }
    }
}
