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

import c4.conarm.mite.lib.ArmorBuilder;
import c4.conarm.mite.lib.ArmorModifiers;
import c4.conarm.mite.lib.ArmorTraits;
import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.CreativeTabs;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ItemTinkersArmor extends ItemArmor implements IMultiLayerTinkerItem {
    public static final String[] SLOT_FOLDERS = new String[]{"helmet", "chestplate", "leggings", "boots"};
    public static final String[] SLOT_CN_NAMES = new String[]{"头盔", "胸甲", "护腿", "靴子"};
    public static final String[] LEVEL_CN_NAMES = new String[]{"拙劣", "舒适", "惯用", "典范", "大师", "宗师", "神圣"};
    private static final int[] REPRESENTATIVE_SHOWCASE_MATS = new int[]{
            ArmoryMaterials.WOOD, ArmoryMaterials.IRON, ArmoryMaterials.COBALT, ArmoryMaterials.MANYULLYN,
            ArmoryMaterials.COPPER, ArmoryMaterials.BRONZE, ArmoryMaterials.STEEL, ArmoryMaterials.SILVER,
            ArmoryMaterials.ANCIENT_METAL, ArmoryMaterials.MITHRIL, ArmoryMaterials.ADAMANTIUM,
            ArmoryMaterials.NICKEL, ArmoryMaterials.TUNGSTEN, ArmoryMaterials.URU, ArmoryMaterials.VIBRANIUM,
            ArmoryMaterials.STERLINGSILVER, ArmoryMaterials.AETHERIUM, ArmoryMaterials.HELLSTEEL,
            ArmoryMaterials.CELESTIAL, ArmoryMaterials.PRIMORDIAL
    };

    private Icon coreBase, coreContrast, coreMetal, coreSpec, coreCactus, corePaper;
    private Icon brokenBase, brokenContrast, brokenMetal, brokenSpec, brokenCactus, brokenPaper;
    private Icon plateBase, plateContrast, plateMetal, plateSpec, plateCactus, platePaper;
    private Icon trimBase, trimContrast, trimMetal, trimSpec, trimCactus, trimPaper;
    private final Map<String, Icon> modifierIcons = new HashMap<>();

    public ItemTinkersArmor(int id, int armorType) {
        super(id, Material.iron, armorType, false);
        String slotKey = SLOT_FOLDERS[armorType];
        this.setUnlocalizedName("conarm." + slotKey);
        this.setTextureName("conarm:" + slotKey + "/core");
        this.setCreativeTab(ConArmCreativeTab.tab());
        this.setMaxStackSize(1);
    }

    @Override
    public String getArmorType() {
        switch (this.armorType) {
            case 0: return "helmet";
            case 1: return "chestplate";
            case 2: return "leggings";
            default: return "boots";
        }
    }

    @Override
    public int getNumComponentsForDurability() {
        switch (this.armorType) {
            case 0: return 5;
            case 1: return 8;
            case 2: return 7;
            default: return 4;
        }
    }

    @Override
    public boolean hasQuality() {
        return false;
    }

    @Override
    public boolean isRepairable() {
        return false;
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return false;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (stack != null && ArmorBuilder.getData(stack) != null) {
            return ArmorBuilder.getMaxDurability(stack);
        }
        return super.getMaxDamage(stack);
    }

    @Override
    public int getMaterialProtection() {
        return 8;
    }

    /**
     * Right-clicking Tinkers' Armor in hand immediately equips it (or swaps with currently worn armor)!
     */
    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        if (player == null || player.inventory == null) return false;
        ItemStack held = player.getHeldItemStack();
        if (held == null || held.getItem() != this) return false;

        int armorInvIdx = 3 - this.armorType; // 1.6.4 armorInventory: 3=helmet, 2=chestplate, 1=leggings, 0=boots
        ItemStack currentlyWorn = player.inventory.armorInventory[armorInvIdx];

        if (!player.worldObj.isRemote) {
            player.inventory.armorInventory[armorInvIdx] = held.copy();
            player.inventory.mainInventory[player.inventory.currentItem] = (currentlyWorn != null) ? currentlyWorn.copy() : null;
            player.inventory.onInventoryChanged();
            player.worldObj.playSoundAtEntity(player, "random.pop", 0.55f, 1.15f);
        }
        return true;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        if (stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey("display")) {
            NBTTagCompound disp = stack.getTagCompound().getCompoundTag("display");
            if (disp.hasKey("Name") && !disp.getString("Name").isEmpty()) {
                return disp.getString("Name");
            }
        }
        ArmoryMaterial core = ArmoryMaterials.get(ArmorBuilder.getCoreMaterial(stack));
        String prefix = ArmorBuilder.isBroken(stack) ? (EnumChatFormatting.RED + "[已损坏] ") : "";
        return prefix + core.cnName + "匠魂" + SLOT_CN_NAMES[this.armorType];
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        return getItemStackDisplayName(stack);
    }

    @Override
    public void registerIcons(IconRegister reg) {
        String dir = "conarm:" + SLOT_FOLDERS[this.armorType] + "/";
        this.coreBase = reg.registerIcon(dir + "core");
        this.coreContrast = reg.registerIcon(dir + "core_contrast");
        this.coreMetal = reg.registerIcon(dir + "core_metal");
        this.coreSpec = reg.registerIcon(dir + "core_spec");
        this.coreCactus = reg.registerIcon(dir + "core_cactus");
        this.corePaper = reg.registerIcon(dir + "core_paper");

        this.brokenBase = reg.registerIcon(dir + "broken_core");
        this.brokenContrast = reg.registerIcon(dir + "broken_core_contrast");
        this.brokenMetal = reg.registerIcon(dir + "broken_core_metal");
        this.brokenSpec = reg.registerIcon(dir + "broken_core_spec");
        this.brokenCactus = reg.registerIcon(dir + "broken_core_cactus");
        this.brokenPaper = reg.registerIcon(dir + "broken_core_paper");

        this.plateBase = reg.registerIcon(dir + "plate");
        this.plateContrast = reg.registerIcon(dir + "plate_contrast");
        this.plateMetal = reg.registerIcon(dir + "plate_metal");
        this.plateSpec = reg.registerIcon(dir + "plate_spec");
        this.plateCactus = reg.registerIcon(dir + "plate_cactus");
        this.platePaper = reg.registerIcon(dir + "plate_paper");

        this.trimBase = reg.registerIcon(dir + "trim");
        this.trimContrast = reg.registerIcon(dir + "trim_contrast");
        this.trimMetal = reg.registerIcon(dir + "trim_metal");
        this.trimSpec = reg.registerIcon(dir + "trim_spec");
        this.trimCactus = reg.registerIcon(dir + "trim_cactus");
        this.trimPaper = reg.registerIcon(dir + "trim_paper");

        this.itemIcon = this.coreBase;

        this.modifierIcons.clear();
        for (ArmorModifiers.ModifierDef def : ArmorModifiers.all()) {
            if (def.overlayKey != null && def.acceptsSlot(this.armorType)) {
                if (hasItemOverlayTexture(this.armorType, def.overlayKey)) {
                    this.modifierIcons.put(def.id, reg.registerIcon(dir + def.overlayKey));
                }
            }
        }
    }

    private static boolean hasItemOverlayTexture(int slot, String overlayKey) {
        if ("mod_amphibious_armor".equals(overlayKey) || "mod_travel_goggles_armor".equals(overlayKey)) return slot == 0;
        if ("mod_powerful_armor".equals(overlayKey) || "mod_dexterous_armor".equals(overlayKey)
                || "mod_telekinetic_armor".equals(overlayKey) || "mod_travel_cloak_armor".equals(overlayKey)
                || "mod_travel_sack_armor".equals(overlayKey)) return slot == 1;
        if ("mod_travel_belt_armor".equals(overlayKey)) return slot == 2;
        if ("mod_frostwalker_armor".equals(overlayKey) || "mod_glowing_armor".equals(overlayKey)
                || "mod_high_stride_armor".equals(overlayKey)) return slot == 3;
        return true;
    }

    private Icon pickVariant(ArmoryMaterial mat, Icon base, Icon metal, Icon contrast, Icon cactus, Icon paper) {
        if (mat.hasMetallicSheen() && metal != null) return metal;
        if ("_cactus".equals(mat.texVariant) && cactus != null) return cactus;
        if ("_paper".equals(mat.texVariant) && paper != null) return paper;
        if ("_contrast".equals(mat.texVariant) && contrast != null) return contrast;
        return base;
    }

    private List<Icon> collectActiveModIcons(ItemStack stack) {
        List<Icon> out = new ArrayList<>();
        NBTTagCompound d = ArmorBuilder.getData(stack);
        if (d == null || !d.hasKey("Modifiers")) return out;
        NBTTagCompound mods = d.getCompoundTag("Modifiers");
        for (ArmorModifiers.ModifierDef def : ArmorModifiers.all()) {
            if (mods.getInteger(def.id) > 0 && this.modifierIcons.containsKey(def.id)) {
                out.add(this.modifierIcons.get(def.id));
            }
        }
        return out;
    }

    private ArmoryMaterial resolveLayerMat(ItemStack stack, int layer) {
        if (layer == 0) return ArmoryMaterials.get(ArmorBuilder.getCoreMaterial(stack));
        if (layer == 1) return ArmoryMaterials.get(ArmorBuilder.getTrimMaterial(stack));
        if (layer == 2) return ArmoryMaterials.get(ArmorBuilder.getPlateMaterial(stack));
        return null;
    }

    @Override
    public int getLayerCount(ItemStack stack) {
        return 3 + collectActiveModIcons(stack).size();
    }

    @Override
    public Icon getLayerIcon(ItemStack stack, int layer) {
        ArmoryMaterial mat = resolveLayerMat(stack, layer);
        if (layer == 0 && mat != null) {
            return ArmorBuilder.isBroken(stack)
                    ? pickVariant(mat, brokenBase, brokenMetal, brokenContrast, brokenCactus, brokenPaper)
                    : pickVariant(mat, coreBase, coreMetal, coreContrast, coreCactus, corePaper);
        }
        if (layer == 1 && mat != null) return pickVariant(mat, trimBase, trimMetal, trimContrast, trimCactus, trimPaper);
        if (layer == 2 && mat != null) return pickVariant(mat, plateBase, plateMetal, plateContrast, plateCactus, platePaper);
        List<Icon> extras = collectActiveModIcons(stack);
        int idx = layer - 3;
        return (idx >= 0 && idx < extras.size()) ? extras.get(idx) : this.coreBase;
    }

    @Override
    public int getLayerColor(ItemStack stack, int layer) {
        ArmoryMaterial mat = resolveLayerMat(stack, layer);
        if (mat == null) return 0xFFFFFF;
        if ("_cactus".equals(mat.texVariant) || "_paper".equals(mat.texVariant)) return 0xFFFFFF;
        return mat.color;
    }

    @Override
    public Icon getSpecularIcon(ItemStack stack, int layer) {
        ArmoryMaterial mat = resolveLayerMat(stack, layer);
        if (mat == null || !mat.hasMetallicSheen()) return null;
        if (layer == 0) return ArmorBuilder.isBroken(stack) ? this.brokenSpec : this.coreSpec;
        if (layer == 1) return this.trimSpec;
        if (layer == 2) return this.plateSpec;
        return null;
    }

    @Override
    public int getSpecularColor(ItemStack stack, int layer) {
        ArmoryMaterial mat = resolveLayerMat(stack, layer);
        return mat != null ? mat.specularColor : 0xFFFFFF;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slotIdx, boolean isHeld) {
        slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan.stripVanillaEnchantTags(stack);
        super.onUpdate(stack, world, entity, slotIdx, isHeld);
        if (entity instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) entity;
            ItemStack worn = p.inventory.armorInventory[3 - this.armorType];
            if (worn == stack) {
                ArmorTraits.onArmorTick(world, p, stack, this.armorType);
            }
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int matId : REPRESENTATIVE_SHOWCASE_MATS) {
            if (ArmoryMaterials.isAvailable(matId)) {
                list.add(ArmorBuilder.buildArmor(this, this.armorType, matId, matId, matId));
            }
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        NBTTagCompound d = ArmorBuilder.getData(stack);
        if (d == null) return;

        boolean broken = ArmorBuilder.isBroken(stack);
        int maxDur = ArmorBuilder.getMaxDurability(stack);
        int remDur = broken ? 0 : Math.max(0, maxDur - stack.getItemDamage());
        ArmoryMaterial core = ArmoryMaterials.get(d.getInteger("CoreMat"));
        ArmoryMaterial plate = ArmoryMaterials.get(d.getInteger("PlateMat"));
        ArmoryMaterial trim = ArmoryMaterials.get(d.getInteger("TrimMat"));

        if (broken) {
            info.add(EnumChatFormatting.RED + "[已损坏 - 用" + core.cnName + "修复]");
        }
        info.add(EnumChatFormatting.WHITE + "耐久: " + (broken ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                + remDur + "/" + maxDur
                + EnumChatFormatting.GRAY + " | 槽: " + EnumChatFormatting.YELLOW + d.getInteger("FreeModifiers"));
        info.add(EnumChatFormatting.BLUE + String.format("保护: +%.2f(%.1f级) | 韧:+%.1f",
                ArmorBuilder.getBaseMiteProtection(stack),
                ArmorBuilder.getEquivalentMiteTier(stack, this.armorType),
                ArmorBuilder.getToughness(stack)));
        ConArmTooltipHelper.addWrapped(info, EnumChatFormatting.GRAY + "部件: " + EnumChatFormatting.WHITE,
                EnumChatFormatting.WHITE + "  ",
                core.cnName + "+" + plate.cnName + "+" + trim.cnName, 16);

        int lvl = d.getInteger("ArmorLevel");
        int xp = d.getInteger("ArmorXP");
        String lvlName = LEVEL_CN_NAMES[Math.max(0, Math.min(LEVEL_CN_NAMES.length - 1, lvl))];
        info.add(EnumChatFormatting.AQUA + "熟练: " + lvlName + " Lv." + lvl
                + (lvl < 6 ? (" (" + xp + "/" + ArmorBuilder.getXpRequiredForNextLevel(lvl) + ")") : " (满级)"));

        List<String> traits = ArmorBuilder.getTraits(stack);
        boolean shift = ConArmTooltipHelper.isShiftDownSafe();
        if (!shift) {
            if (!traits.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (String tr : traits) {
                    ArmorTraits.TraitInfo ti = ArmorTraits.get(tr);
                    if (ti != null) {
                        if (sb.length() > 0) sb.append(" · ");
                        sb.append(ti.cnName);
                    }
                }
                ConArmTooltipHelper.addWrapped(info, EnumChatFormatting.GOLD + "特性: ", EnumChatFormatting.GOLD + "  ", sb.toString(), 16);
            }
        } else {
            for (String tr : traits) {
                ArmorTraits.TraitInfo ti = ArmorTraits.get(tr);
                if (ti != null) {
                    info.add(EnumChatFormatting.GOLD + "◆ " + ti.cnName);
                    ConArmTooltipHelper.addWrapped(info, EnumChatFormatting.GRAY + "  ", EnumChatFormatting.GRAY + "  ", ti.cnDesc, 19);
                }
            }
        }

        NBTTagCompound mods = d.getCompoundTag("Modifiers");
        for (ArmorModifiers.ModifierDef md : ArmorModifiers.all()) {
            int ml = mods.getInteger(md.id);
            if (ml > 0) {
                String roman = ml == 1 ? "" : (" " + toRoman(ml));
                String label = "reinforced_armor".equals(md.id) && ml >= 5 ? "不毁" : (md.cnName + roman);
                info.add(EnumChatFormatting.LIGHT_PURPLE + "✦ " + label);
                if (shift) {
                    ConArmTooltipHelper.addWrapped(info, EnumChatFormatting.DARK_GRAY + "  ", EnumChatFormatting.DARK_GRAY + "  ", md.cnDesc, 19);
                }
            }
        }
        if (!shift && !traits.isEmpty()) {
            info.add(EnumChatFormatting.DARK_GRAY + "[按住 Shift 查看特性详情]");
        }
    }

    private static String toRoman(int n) {
        switch (n) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            default: return String.valueOf(n);
        }
    }
}
