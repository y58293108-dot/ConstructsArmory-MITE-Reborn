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

import c4.conarm.mite.lib.ArmorTraits;
import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;

import java.util.List;

public class ItemArmorPart extends Item implements IMultiLayerTinkerItem {
    @Override public int getItemEnchantability() { return 0; }

    public final String partKey;
    public final String cnPartName;
    public final String enPartName;
    public final int ingotCost;
    public final int role;
    public final int coreArmorType;

    private Icon iconBase;
    private Icon iconContrast;
    private Icon iconMetal;
    private Icon iconSpec;
    private Icon iconCactus;
    private Icon iconPaper;

    public ItemArmorPart(int id, String partKey, String cnPartName, String enPartName, int ingotCost, int role, int coreArmorType) {
        super(id, "conarm:parts/" + partKey, 256);
        this.setMaterial(Material.iron);
        this.partKey = partKey;
        this.cnPartName = cnPartName;
        this.enPartName = enPartName;
        this.ingotCost = ingotCost;
        this.role = role;
        this.coreArmorType = coreArmorType;
        this.setMaxStackSize(64);
        this.setUnlocalizedName("conarm." + partKey);
        this.setTextureName("conarm:parts/" + partKey);
        this.setCreativeTab(ConArmCreativeTab.tab());
        this.setCraftingDifficultyAsComponent(1.0f);
    }

    public boolean isCorePart() {
        return this.role == 0;
    }

    public int getMoltenMbCost() {
        return this.ingotCost * 144;
    }

    public int getHalfIngotCost() {
        return this.ingotCost * 2;
    }

    @Override
    public void registerIcons(IconRegister reg) {
        this.iconBase = reg.registerIcon("conarm:parts/" + this.partKey);
        this.iconContrast = reg.registerIcon("conarm:parts/" + this.partKey + "_contrast");
        this.iconMetal = reg.registerIcon("conarm:parts/" + this.partKey + "_metal");
        this.iconSpec = reg.registerIcon("conarm:parts/" + this.partKey + "_spec");
        this.iconCactus = reg.registerIcon("conarm:parts/" + this.partKey + "_cactus");
        this.iconPaper = reg.registerIcon("conarm:parts/" + this.partKey + "_paper");
        this.itemIcon = this.iconBase;
    }

    public Icon getIconForMaterial(ArmoryMaterial mat) {
        if (mat.hasMetallicSheen() && this.iconMetal != null) return this.iconMetal;
        if ("_cactus".equals(mat.texVariant) && this.iconCactus != null) return this.iconCactus;
        if ("_paper".equals(mat.texVariant) && this.iconPaper != null) return this.iconPaper;
        if ("_contrast".equals(mat.texVariant) && this.iconContrast != null) return this.iconContrast;
        return this.iconBase;
    }

    @Override
    public Icon getIconFromSubtype(int subtype) {
        return getIconForMaterial(ArmoryMaterials.get(subtype));
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        ArmoryMaterial mat = ArmoryMaterials.get(stack != null ? stack.getItemSubtype() : ArmoryMaterials.IRON);
        if ("_cactus".equals(mat.texVariant) || "_paper".equals(mat.texVariant)) {
            return 0xFFFFFF;
        }
        return mat.color;
    }

    @Override
    public int getLayerCount(ItemStack stack) {
        return 1;
    }

    @Override
    public Icon getLayerIcon(ItemStack stack, int layer) {
        return getIconForMaterial(ArmoryMaterials.get(stack != null ? stack.getItemSubtype() : ArmoryMaterials.IRON));
    }

    @Override
    public int getLayerColor(ItemStack stack, int layer) {
        return getColorFromItemStack(stack, 0);
    }

    @Override
    public Icon getSpecularIcon(ItemStack stack, int layer) {
        ArmoryMaterial mat = ArmoryMaterials.get(stack != null ? stack.getItemSubtype() : ArmoryMaterials.IRON);
        return mat.hasMetallicSheen() ? this.iconSpec : null;
    }

    @Override
    public int getSpecularColor(ItemStack stack, int layer) {
        ArmoryMaterial mat = ArmoryMaterials.get(stack != null ? stack.getItemSubtype() : ArmoryMaterials.IRON);
        return mat.specularColor;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        ArmoryMaterial mat = ArmoryMaterials.get(stack != null ? stack.getItemSubtype() : 0);
        return mat.cnName + "制" + this.cnPartName;
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        return getItemStackDisplayName(stack);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner.ensureScanned();
        for (ArmoryMaterial mat : ArmoryMaterials.all()) {
            if (ArmoryMaterials.isAvailable(mat.id)) {
                list.add(new ItemStack(this, 1, mat.id));
            }
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        ArmoryMaterial mat = ArmoryMaterials.get(stack.getItemSubtype());
        info.add(EnumChatFormatting.GRAY + "消耗: " + this.ingotCost + "锭 (" + getMoltenMbCost() + "mB)");
        String[] trList = new String[0];
        if (this.role == 0) {
            info.add(EnumChatFormatting.AQUA + "基底耐久: " + mat.coreDurability + " | 防御: " + mat.coreDefense);
            trList = mat.coreTraits;
        } else if (this.role == 1) {
            info.add(EnumChatFormatting.GREEN + "系数 x" + mat.plateModifier + " 耐久" + (mat.plateDurability >= 0 ? "+" : "") + mat.plateDurability);
            info.add(EnumChatFormatting.GREEN + "护甲韧性: +" + mat.plateToughness);
            trList = mat.otherTraits;
        } else if (this.role == 2) {
            info.add(EnumChatFormatting.YELLOW + "夹板耐久基数: +" + mat.trimExtraDurability);
            trList = mat.otherTraits;
        } else {
            float polTough = Math.max(mat.plateToughness, mat.coreDefense * 0.18f);
            info.add(EnumChatFormatting.YELLOW + "配沙子抛光韧性至 " + String.format("%.1f", polTough));
        }

        if (trList.length > 0) {
            if (!ConArmTooltipHelper.isShiftDownSafe()) {
                StringBuilder sb = new StringBuilder();
                for (String tr : trList) {
                    ArmorTraits.TraitInfo ti = ArmorTraits.get(tr);
                    if (ti != null) {
                        if (sb.length() > 0) sb.append(" · ");
                        sb.append(ti.cnName);
                    }
                }
                ConArmTooltipHelper.addWrapped(info, EnumChatFormatting.GOLD + "特性: ", EnumChatFormatting.GOLD + "  ", sb.toString(), 16);
                info.add(EnumChatFormatting.DARK_GRAY + "[按住 Shift 查看特性]");
            } else {
                for (String tr : trList) {
                    ArmorTraits.TraitInfo ti = ArmorTraits.get(tr);
                    if (ti != null) {
                        info.add(EnumChatFormatting.GOLD + "◆ " + ti.cnName);
                        ConArmTooltipHelper.addWrapped(info, EnumChatFormatting.GRAY + "  ", EnumChatFormatting.GRAY + "  ", ti.cnDesc, 19);
                    }
                }
            }
        }
    }
}
