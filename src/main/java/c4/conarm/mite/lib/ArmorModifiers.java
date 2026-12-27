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
package c4.conarm.mite.lib;

import c4.conarm.mite.common.ConArmContent;
import c4.conarm.mite.common.ItemArmorPart;
import c4.conarm.mite.common.ItemTinkersArmor;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ArmorModifiers {
    // Slot bitmask: 1=Helmet(0), 2=Chest(1), 4=Legs(2), 8=Boots(3), 15=All
    public static final int SLOT_HELM = 1;
    public static final int SLOT_CHEST = 2;
    public static final int SLOT_LEGS = 4;
    public static final int SLOT_BOOTS = 8;
    public static final int SLOT_ALL = 15;

    public static final class ModifierDef {
        public final String id;
        public final String cnName;
        public final String enName;
        public final String cnDesc;
        public final int color;
        public final int maxLevel;
        public final int slotMask;
        public final boolean isAccessory;
        public final boolean hasModelOverlay;
        public final String overlayKey;

        public ModifierDef(String id, String cnName, String enName, String cnDesc, int color,
                           int maxLevel, int slotMask, boolean isAccessory, boolean hasModelOverlay, String overlayKey) {
            this.id = id;
            this.cnName = cnName;
            this.enName = enName;
            this.cnDesc = cnDesc;
            this.color = color;
            this.maxLevel = maxLevel;
            this.slotMask = slotMask;
            this.isAccessory = isAccessory;
            this.hasModelOverlay = hasModelOverlay;
            this.overlayKey = overlayKey;
        }

        public boolean acceptsSlot(int armorType) {
            return (this.slotMask & (1 << armorType)) != 0;
        }
    }

    private static final Map<String, ModifierDef> DEFS = new LinkedHashMap<>();
    private static final List<ModifierDef> ALL_DEFS = new ArrayList<>();

    static {
        reg("diamond_armor", "钻石强化", "Diamond", "+200耐久、+0.5级防御(胸甲+0.17)、+0.5韧性", 0x55FFFF, 1, SLOT_ALL, false, true, "mod_diamond_armor");
        reg("emerald_armor", "绿宝石强化", "Emerald", "+50%总耐久、+1.0韧性", 0x41F384, 1, SLOT_ALL, false, true, "mod_emerald_armor");
        reg("reinforced_armor", "加固", "Reinforced", "每级+20%不损耗耐久，5级达成【不毁】！", 0x5A3F7A, 5, SLOT_ALL, false, true, "mod_reinforced_armor");
        reg("resistant_armor", "保护强化", "Resistant", "防护强化大板：每级+0.25级防御(满4级=+1级护甲)与韧性", 0xA0B0C8, 4, SLOT_ALL, false, true, "mod_resistant_armor");
        reg("fire_resistant_armor", "火焰保护", "Fire Resistant", "防火强化大板：大幅降低火焰与岩浆伤害", 0xFF7A28, 4, SLOT_ALL, false, true, "mod_fire_resistant_armor");
        reg("blast_resistant_armor", "爆炸保护", "Blast Resistant", "防爆强化大板：大幅减免苦力怕与爆炸伤害", 0x5A7D5A, 4, SLOT_ALL, false, true, "mod_blast_resistant_armor");
        reg("projectile_resistant_armor", "弹射物保护", "Projectile Resistant", "防射强化大板：大幅减免弓箭与投射物伤害", 0xD2C29D, 4, SLOT_ALL, false, true, "mod_projectile_resistant_armor");
        reg("polished_armor", "抛光升级", "Polished", "抛光工具+沙子：将护甲韧性提升至抛光材质水准（不占槽）", 0xE8E8B0, 1, SLOT_ALL, false, true, "mod_polished_armor");
        reg("mending_armor", "修补苔藓", "Mending Moss", "吸收经验随时间自动修复护甲耐久", 0x49A835, 3, SLOT_ALL, false, true, "mod_mending_armor");
        reg("soulbound_armor", "灵魂绑定", "Soulbound", "下界之星：死亡后护甲保留在身上不掉落（不占槽）", 0xFFF5CC, 1, SLOT_ALL, false, true, "mod_soulbound_armor");
        reg("concealed_armor", "隐形墨水", "Concealed", "隐藏穿戴时的3D护甲外观模型（不占槽）", 0x88B8FF, 1, SLOT_ALL, false, false, null);
        reg("amphibious_armor", "水陆两栖", "Amphibious", "头盔专属：水下持续补充氧气呼吸", 0x4FD2C0, 1, SLOT_HELM, false, true, "mod_amphibious_armor");
        reg("glowing_armor", "微光夜行", "Glowing", "靴子专属：深入漆黑洞穴时自动赋予微光视野", 0xFFE866, 1, SLOT_BOOTS, false, true, "mod_glowing_armor");
        reg("frostwalker_armor", "冰霜行者", "Frost Walker", "靴子专属：水面结冰，岩浆表层凝结为不稳定黑曜石", 0x8CD8FF, 1, SLOT_BOOTS, false, true, "mod_frostwalker_armor");
        reg("high_stride_armor", "高跨步", "High Stride", "靴子专属：自动跨上1格高方块无需跳跃", 0xB8986C, 1, SLOT_BOOTS, false, true, "mod_high_stride_armor");
        reg("speedy_armor", "急速", "Speedy", "红石充能：每级提升8%移动速度（最高3级）", 0xCC2222, 3, SLOT_ALL, false, true, "mod_speedy_armor");
        reg("powerful_armor", "力量护手", "Powerful", "胸甲专属：近战攻击伤害提升 +2.0", 0xE8E0D5, 2, SLOT_CHEST, false, true, "mod_powerful_armor");
        reg("dexterous_armor", "轻巧护手", "Dexterous", "胸甲专属：挖掘与挥击速度提升 +20%", 0xFF4444, 2, SLOT_CHEST, false, true, "mod_dexterous_armor");
        reg("telekinetic_armor", "灵性护手", "Telekinetic", "胸甲专属：自动吸附远距离挖掘战利品并扩大交互", 0x3366DD, 1, SLOT_CHEST, false, true, "mod_telekinetic_armor");
        reg("parasitic_armor", "寄生骨殖", "Parasitic", "满生命值时缓慢汲取生机自动修补护甲", 0x5A2E3A, 1, SLOT_ALL, false, true, "mod_parasitic_armor");
        reg("shulkerweight_armor", "潜影轻羽", "Shulkerweight", "潜行时大幅降低重力与摔落速度", 0xC288D8, 1, SLOT_ALL, false, true, "mod_shulkerweight_armor");
        reg("sticky_armor", "蛛网黏着", "Sticky", "近战攻击你的敌人会被蛛网黏液迟缓", 0xDDDDDD, 1, SLOT_ALL, false, true, "mod_sticky_armor");
        reg("extratrait_armor", "特性刻印", "Embossed Trait", "金苹果+任意材质基底：将该材质特性永久刻印上护甲（不占槽）", 0xFFD700, 1, SLOT_ALL, false, false, null);
        // 8 Traveler's Accessories (with 3D models & keybindings!)
        reg("travel_goggles_armor", "旅行者护目镜（远眺）", "Traveler's Goggles", "头盔配饰：按住 C 键开启望远镜平滑光学缩放", 0x8F6238, 1, SLOT_HELM, true, false, "mod_travel_goggles_armor");
        reg("night_vision_armor", "旅行者护目镜（夜视）", "Night Vision Goggles", "头盔配饰：按 G 键自由开关夜视仪效果", 0x44CC66, 1, SLOT_HELM, true, false, "mod_travel_goggles_armor");
        reg("soul_sight_armor", "旅行者护目镜（灵魂窥视）", "Soul Sight Goggles", "头盔配饰：按 G 键感应周围敌对生物方位灵魂粒子", 0x77E8FF, 1, SLOT_HELM, true, false, "mod_travel_goggles_armor");
        reg("travel_sack_armor", "旅行者背包", "Traveler's Knapsack", "胸甲配饰：按 B 键随时打开 27 格随身旅行者行囊", 0x9C6B3B, 1, SLOT_CHEST, true, false, "mod_travel_sack_armor");
        reg("travel_sneak_armor", "旅行者披风（隐身）", "Stealth Cloak", "胸甲配饰：潜行且开启(G键)时进入光学隐身状态", 0x4A5568, 1, SLOT_CHEST, true, false, "mod_travel_cloak_armor");
        reg("travel_slowfall_armor", "旅行者披风（缓落）", "Slowfall Cloak", "胸甲配饰：空中自动展开羽翼披风缓降并免疫摔落", 0xA0AEC0, 1, SLOT_CHEST, true, false, "mod_travel_cloak_armor");
        reg("travel_belt_armor", "旅行者腰带（存储）", "Traveler's Belt", "护腿配饰：按 Z 键一键切换第二套 9 格快捷栏！", 0x8B5A2B, 1, SLOT_LEGS, true, false, "mod_travel_belt_armor");
        reg("potion_belt_armor", "旅行者腰带（酿造）", "Potion Belt", "护腿配饰：按 P 键打开 7 格随身药水腰带界面", 0xB84A62, 1, SLOT_LEGS, true, false, "mod_travel_belt_armor");
    }

    private static void reg(String id, String cn, String en, String desc, int color,
                            int maxLvl, int slotMask, boolean acc, boolean has3d, String overlay) {
        ModifierDef d = new ModifierDef(id, cn, en, desc, color, maxLvl, slotMask, acc, has3d, overlay);
        DEFS.put(id, d);
        ALL_DEFS.add(d);
    }

    public static ModifierDef get(String id) {
        return DEFS.get(id);
    }

    public static List<ModifierDef> all() {
        return Collections.unmodifiableList(ALL_DEFS);
    }

    /**
     * Evaluates whether the modifier slots in Armor Forge match one of the 28 Modifiers/Accessories
     * and returns a newly modified preview copy of armorStack (or null if invalid/insufficient slots).
     * Also populates consumeCounts[0..2] with how many items to consume from modInputs[0..2].
     */
    public static ItemStack tryApplyModifier(ItemStack armorStack, ItemStack[] modInputs, int[] consumeCounts) {
        if (armorStack == null || !(armorStack.getItem() instanceof ItemTinkersArmor)) return null;
        ItemTinkersArmor armor = (ItemTinkersArmor) armorStack.getItem();
        int armorType = armor.armorType;
        NBTTagCompound origData = ArmorBuilder.getData(armorStack);
        if (origData == null) return null;

        // Gather non-null inputs
        List<Integer> activeSlots = new ArrayList<>();
        for (int i = 0; i < modInputs.length; i++) {
            if (modInputs[i] != null && modInputs[i].stackSize > 0) {
                activeSlots.add(i);
            }
        }
        if (activeSlots.isEmpty()) return null;

        // 1. Check Polishing: Polishing Kit + Sand (0 FreeModifiers cost!)
        int polSlot = -1, sandSlot = -1;
        for (int idx : activeSlots) {
            ItemStack s = modInputs[idx];
            if (s.getItem() == ConArmContent.polishingKit) polSlot = idx;
            else if (s.itemID == Block.sand.blockID) sandSlot = idx;
        }
        if (polSlot >= 0 && sandSlot >= 0 && activeSlots.size() == 2) {
            int polMat = modInputs[polSlot].getItemSubtype();
            if (origData.getInteger("PolishedMat") == polMat) return null;
            ItemStack copy = armorStack.copy();
            NBTTagCompound d = ArmorBuilder.getOrCreateData(copy, armorType);
            d.setInteger("PolishedMat", polMat);
            d.getCompoundTag("Modifiers").setInteger("polished_armor", 1);
            ArmorBuilder.recalculateStats(copy, armorType);
            consumeCounts[polSlot] = 1;
            consumeCounts[sandSlot] = 1;
            return copy;
        }

        // 2. Check Embossing (extratrait_armor): Golden Apple + Any Armor Core Part (0 FreeModifiers cost, max 1)
        int gappleSlot = -1, corePartSlot = -1;
        for (int idx : activeSlots) {
            ItemStack s = modInputs[idx];
            if (s.itemID == Item.appleGold.itemID) gappleSlot = idx;
            else if (s.getItem() instanceof ItemArmorPart && ((ItemArmorPart) s.getItem()).isCorePart()) corePartSlot = idx;
        }
        if (gappleSlot >= 0 && corePartSlot >= 0 && activeSlots.size() == 2) {
            if (origData.getInteger("EmbossMat") >= 0) return null;
            int embMat = modInputs[corePartSlot].getItemSubtype();
            ItemStack copy = armorStack.copy();
            NBTTagCompound d = ArmorBuilder.getOrCreateData(copy, armorType);
            d.setInteger("EmbossMat", embMat);
            d.getCompoundTag("Modifiers").setInteger("extratrait_armor", 1);
            ArmorBuilder.recalculateStats(copy, armorType);
            consumeCounts[gappleSlot] = 1;
            consumeCounts[corePartSlot] = 1;
            return copy;
        }

        // 3. Check 2-item combinations (Reinforced = Obsidian + Gold Ingot/Cast; Glowing = Glowstone + EnderEye; Amphibious = Glass + Waterlily/Sponge)
        if (activeSlots.size() == 2) {
            ItemStack a = modInputs[activeSlots.get(0)];
            ItemStack b = modInputs[activeSlots.get(1)];
            String matched2 = matchTwoItemModifier(a, b);
            if (matched2 != null) {
                return applyStandardModifier(armorStack, armorType, matched2, activeSlots, consumeCounts, 1, 1);
            }
        }

        // 4. Single-slot item modifiers & accessories
        if (activeSlots.size() == 1) {
            int slot = activeSlots.get(0);
            ItemStack in = modInputs[slot];
            String modId = matchSingleItemModifier(in);
            if (modId == null) return null;
            int neededCount = 1;
            if ("speedy_armor".equals(modId) && in.itemID == Item.redstone.itemID) {
                neededCount = Math.min(in.stackSize, 9);
                if (in.stackSize < 9) return null;
            }
            return applyStandardModifier(armorStack, armorType, modId, activeSlots, consumeCounts, neededCount, 0);
        }

        return null;
    }

    private static String matchTwoItemModifier(ItemStack a, ItemStack b) {
        if ((a.itemID == Block.obsidian.blockID && b.itemID == Item.ingotGold.itemID)
                || (b.itemID == Block.obsidian.blockID && a.itemID == Item.ingotGold.itemID)) {
            return "reinforced_armor";
        }
        if ((a.itemID == Item.glowstone.itemID && b.itemID == Item.eyeOfEnder.itemID)
                || (b.itemID == Item.glowstone.itemID && a.itemID == Item.eyeOfEnder.itemID)
                || (a.itemID == Block.glowStone.blockID && b.itemID == Item.eyeOfEnder.itemID)
                || (b.itemID == Block.glowStone.blockID && a.itemID == Item.eyeOfEnder.itemID)) {
            return "glowing_armor";
        }
        if ((a.itemID == Block.glass.blockID && (b.itemID == Block.waterlily.blockID || b.itemID == Block.sponge.blockID))
                || (b.itemID == Block.glass.blockID && (a.itemID == Block.waterlily.blockID || a.itemID == Block.sponge.blockID))) {
            return "amphibious_armor";
        }
        if ((a.itemID == Item.enderPearl.itemID && b.itemID == Item.feather.itemID)
                || (b.itemID == Item.enderPearl.itemID && a.itemID == Item.feather.itemID)) {
            return "shulkerweight_armor";
        }
        if ((a.itemID == Item.bone.itemID && b.itemID == Item.ghastTear.itemID)
                || (b.itemID == Item.bone.itemID && a.itemID == Item.ghastTear.itemID)) {
            return "parasitic_armor";
        }
        return null;
    }

    private static String matchSingleItemModifier(ItemStack in) {
        Item it = in.getItem();
        int id = in.itemID;
        if (id == Item.diamond.itemID) return "diamond_armor";
        if (id == Item.emerald.itemID) return "emerald_armor";
        if (id == Item.netherStar.itemID) return "soulbound_armor";
        if (id == Block.pistonBase.blockID || id == Block.pistonStickyBase.blockID) return "high_stride_armor";
        if (id == Block.blockRedstone.blockID || id == Item.redstone.itemID) return "speedy_armor";
        if (id == Block.web.blockID) return "sticky_armor";
        if (id == Block.cobblestoneMossy.blockID) return "mending_armor";

        // Check tconstruct_mite moss & necroticBone via class/field name safe match
        try {
            Class<?> gc = Class.forName("port.tconstruct.game.GameContent");
            Object moss = gc.getField("moss").get(null);
            if (moss == it) return "mending_armor";
            Object nec = gc.getField("necroticBone").get(null);
            if (nec == it) return "parasitic_armor";
        } catch (Throwable ignored) {}

        if (it == ConArmContent.resistMat) return "resistant_armor";
        if (it == ConArmContent.resistMatFire) return "fire_resistant_armor";
        if (it == ConArmContent.resistMatBlast) return "blast_resistant_armor";
        if (it == ConArmContent.resistMatProj) return "projectile_resistant_armor";
        if (it == ConArmContent.gauntletAttack) return "powerful_armor";
        if (it == ConArmContent.gauntletSpeed) return "dexterous_armor";
        if (it == ConArmContent.gauntletReach) return "telekinetic_armor";
        if (it == ConArmContent.invisibleInk) return "concealed_armor";
        if (it == ConArmContent.frostySoles) return "frostwalker_armor";
        if (it == ConArmContent.travelGoggles) return "travel_goggles_armor";
        if (it == ConArmContent.travelNight) return "night_vision_armor";
        if (it == ConArmContent.travelSoul) return "soul_sight_armor";
        if (it == ConArmContent.travelSack) return "travel_sack_armor";
        if (it == ConArmContent.travelSneak) return "travel_sneak_armor";
        if (it == ConArmContent.travelSlowfall) return "travel_slowfall_armor";
        if (it == ConArmContent.travelBelt) return "travel_belt_armor";
        if (it == ConArmContent.travelPotion) return "potion_belt_armor";
        return null;
    }

    private static ItemStack applyStandardModifier(ItemStack armorStack, int armorType, String modId,
                                                   List<Integer> slots, int[] consumeCounts, int c0, int c1) {
        ModifierDef def = DEFS.get(modId);
        if (def == null || !def.acceptsSlot(armorType)) return null;

        ItemStack copy = armorStack.copy();
        NBTTagCompound d = ArmorBuilder.getOrCreateData(copy, armorType);
        NBTTagCompound mods = d.getCompoundTag("Modifiers");
        int curLvl = mods.getInteger(modId);
        if (curLvl >= def.maxLevel) return null;

        // Check accessory exclusivity on the same armor piece (1 accessory per piece, except cloak+knapsack cannot share chest)
        if (def.isAccessory) {
            for (ModifierDef other : ALL_DEFS) {
                if (other.isAccessory && !other.id.equals(modId) && mods.getInteger(other.id) > 0) {
                    return null;
                }
            }
        }

        // Protection exclusivity (only one of general/fire/blast/proj resistant per piece, just like ConArm)
        if (modId.endsWith("resistant_armor")) {
            for (String p : new String[]{"resistant_armor", "fire_resistant_armor", "blast_resistant_armor", "projectile_resistant_armor"}) {
                if (!p.equals(modId) && mods.getInteger(p) > 0) return null;
            }
        }

        boolean freeModifier = "soulbound_armor".equals(modId) || "concealed_armor".equals(modId);
        int freeSlots = d.getInteger("FreeModifiers");
        if (!freeModifier && freeSlots <= 0) return null;

        mods.setInteger(modId, curLvl + 1);
        if (!freeModifier) {
            d.setInteger("UsedModifiers", d.getInteger("UsedModifiers") + 1);
        }
        if (def.isAccessory && !d.hasKey("ToggleActive")) {
            d.setBoolean("ToggleActive", true);
        }
        ArmorBuilder.recalculateStats(copy, armorType);

        consumeCounts[slots.get(0)] = c0;
        if (slots.size() > 1) consumeCounts[slots.get(1)] = c1;
        return copy;
    }

    public static void tickFrostWalker(World world, EntityPlayer player) {
        int px = MathHelper.floor_double(player.posX);
        int py = MathHelper.floor_double(player.posY);
        int pz = MathHelper.floor_double(player.posZ);
        int radius = 2;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 1) continue;
                int x = px + dx;
                int z = pz + dz;
                if (!world.isAirBlock(x, py, z)) continue;
                int belowId = world.getBlockId(x, py - 1, z);
                int belowMeta = world.getBlockMetadata(x, py - 1, z);
                if ((belowId == Block.waterStill.blockID || belowId == Block.waterMoving.blockID) && belowMeta == 0) {
                    world.setBlock(x, py - 1, z, Block.ice.blockID, 0, 3);
                } else if ((belowId == Block.lavaStill.blockID || belowId == Block.lavaMoving.blockID) && belowMeta == 0
                        && ConArmContent.softObsidian != null) {
                    world.setBlock(x, py - 1, z, ConArmContent.softObsidian.blockID, 0, 3);
                    world.scheduleBlockUpdate(x, py - 1, z, ConArmContent.softObsidian.blockID, 60 + world.rand.nextInt(40));
                }
            }
        }
    }
}
