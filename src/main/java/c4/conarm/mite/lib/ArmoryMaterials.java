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

import net.minecraft.Block;
import net.minecraft.BlockLog;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.FishModLoader;
import slimeknights.tconstruct.mite.common.TinkerContent;
import slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ArmoryMaterials {
    public static final int WOOD = 0;
    public static final int STONE = 1;
    public static final int IRON = 2;
    public static final int FLINT = 3;
    public static final int CACTUS = 4;
    public static final int BONE = 5;
    public static final int OBSIDIAN = 6;
    public static final int NETHERRACK = 7;
    public static final int SLIME = 8;
    public static final int PAPER = 9;
    public static final int COBALT = 10;
    public static final int ARDITE = 11;
    public static final int MANYULLYN = 12;
    public static final int COPPER = 13;
    public static final int BRONZE = 14;
    public static final int ALUMITE = 15;
    public static final int STEEL = 16;
    public static final int BLUESLIME = 17;
    public static final int PIGIRON = 18;
    public static final int SILVER = 19;
    public static final int GOLD = 20;
    public static final int ANCIENT_METAL = 21;
    public static final int MITHRIL = 22;
    public static final int ADAMANTIUM = 23;
    public static final int RADIANT = 24;
    public static final int NICKEL = 25;
    public static final int TUNGSTEN = 26;
    public static final int URU = 27;
    public static final int VIBRANIUM = 28;
    public static final int SACRED_ANCIENT_METAL = 29;
    public static final int FAKE_VIBRANIUM = 30;
    public static final int WOLF_FUR = 31;
    public static final int ICE_CHUNK = 32;
    public static final int SPONGE = 33;
    public static final int STERLINGSILVER = 34; // 辉银: 银圣光破亡灵暗影反伤 + 镍100%免史莱姆酸蚀 + 净化失明虚弱
    public static final int AETHERIUM = 35;      // 奥利哈刚: 单部件+2强化槽 + 25%魔法减伤 + 降30%MITE饥饿消耗
    public static final int HELLSTEEL = 36;      // 熔岩钢: 免岩浆火焰 + 受击冥火反噬并回复生命
    public static final int CELESTIAL = 37;      // 钴钢: 大范围磁吸 + 20%次元闪避弹射物与重击
    public static final int PRIMORDIAL = 38;     // 泰坦金: 免酸免岩浆 + 50%免损耐久 + 星核护盾AOE真伤反震
    public static final int KNIGHTSLIME = 39;
    public static final int MAGMASLIME = 40;
    public static final int ELECTRUM = 41;
    public static final int FIREWOOD = 42;
    public static final int TWILIGHT_IRONWOOD = 43;
    public static final int TWILIGHT_STEELEAF = 44;
    public static final int TWILIGHT_KNIGHTMETAL = 45;
    public static final int TWILIGHT_FIERY = 46;
    public static final int TWILIGHT_NAGASCALE = 47;
    public static final int TWILIGHT_YETIFUR = 48;
    private static final Map<Integer, Integer> CONARM_TO_TIC_DYNAMIC = new LinkedHashMap<>();

    private static final Map<Integer, ArmoryMaterial> BY_ID = new LinkedHashMap<>();
    private static final Map<String, ArmoryMaterial> BY_FLUID = new LinkedHashMap<>();
    private static final List<ArmoryMaterial> ALL_LIST = new ArrayList<>();
    private static final List<ArmoryMaterial> BASE_BUILTINS = new ArrayList<>();

    static {
        // =====================================================================
        // Authentic MITE 196 Armor Calibration (v1.4.0):
        // - coreDefense = true MITE 196 full-set matProt (1.0 .. 11.0):
        //     Wood/Leather=2.0 (Chest 0.67), Gold/Obsidian=6.0 (Chest 2.00, 6级),
        //     Copper/Silver=7.0 (Chest 2.33, 7级), Iron/Ancient/Nickel=8.0 (Chest 2.67, 8级),
        //     Gleaming Silver=8.2 (Chest 2.73), Mithril/Orichalcum/Tungsten/Fiery=9.0 (Chest 3.00, 9级),
        //     Magma Steel=9.2 (Chest 3.07), Manyullyn=9.5 (Chest 3.17),
        //     Adamantium=10.0 (Chest 3.33, 10级), Cobalt Steel=10.3 (Chest 3.43),
        //     Titan Gold / Vibranium = 11.0 (Chest 3.67 = 11级, Full Set = 11.00)!
        // - Durability units (core 75% + plate 18% + trim 7% = 100% of MITE mat.durability;
        //   multiplied by MITE slot factors {10, 16, 14, 8} -> Iron Chest=128, Mithril=1024, Adamantium=4096, TitanGold=5120)
        // =====================================================================
        reg(new ArmoryMaterial(0, "wood", "木", "Wood", 0x8E661B, "", null,
                0.75f, 2.0f, 1.00f, 0.18f, 0.0f, 0.07f,
                new String[]{"ecological"}, new String[]{"ecological"}, "base"));
        reg(new ArmoryMaterial(1, "stone", "石", "Stone", 0x999999, "", null,
                1.20f, 3.5f, 0.90f, 0.25f, 0.0f, 0.10f,
                new String[]{"cheapskate"}, new String[]{"cheap"}, "base"));
        reg(new ArmoryMaterial(2, "iron", "铁", "Iron", 0xC4C4CA, "_contrast", "iron",
                6.00f, 8.0f, 1.00f, 1.44f, 0.0f, 0.56f,
                new String[]{"magnetic2"}, new String[]{"magnetic"}, "mite"));
        reg(new ArmoryMaterial(3, "flint", "燧石", "Flint", 0x696969, "_contrast", null,
                1.50f, 4.0f, 0.95f, 0.36f, 0.2f, 0.14f,
                new String[]{"mundane2"}, new String[]{"mundane"}, "base"));
        reg(new ArmoryMaterial(4, "cactus", "仙人掌", "Cactus", 0x00A10F, "_cactus", null,
                1.80f, 4.5f, 0.95f, 0.43f, 0.0f, 0.17f,
                new String[]{"spiny"}, new String[]{"spiny"}, "base"));
        reg(new ArmoryMaterial(5, "bone", "骨", "Bone", 0xEDE6BF, "", null,
                2.10f, 5.0f, 1.02f, 0.50f, 0.3f, 0.20f,
                new String[]{"calcic"}, new String[]{"skeletal"}, "base"));
        reg(new ArmoryMaterial(6, "obsidian", "黑曜石", "Obsidian", 0x601CC4, "_contrast", "obsidian",
                2.40f, 6.0f, 0.95f, 0.58f, 0.8f, 0.22f,
                new String[]{"duritae"}, new String[]{"duritae"}, "base"));
        reg(new ArmoryMaterial(7, "netherrack", "地狱岩", "Netherrack", 0xB84F4F, "", null,
                2.00f, 4.5f, 0.92f, 0.48f, 0.0f, 0.18f,
                new String[]{"aridiculous", "infernal"}, new String[]{"infernal"}, "base"));
        reg(new ArmoryMaterial(8, "slime", "绿史莱姆", "Slime", 0x82C873, "", null,
                4.50f, 3.0f, 0.95f, 1.08f, 0.4f, 0.42f,
                new String[]{"bouncy", "slimey_green"}, new String[]{"slimey_green"}, "base"));
        reg(new ArmoryMaterial(9, "paper", "纸", "Paper", 0xFFFFFF, "_paper", null,
                0.50f, 1.0f, 0.60f, 0.12f, 0.0f, 0.05f,
                new String[]{"writable2"}, new String[]{"writable1"}, "base"));
        reg(new ArmoryMaterial(10, "cobalt", "钴", "Cobalt", 0x2882D4, "_contrast", "cobalt",
                54.00f, 9.0f, 1.00f, 12.96f, 0.6f, 5.04f,
                new String[]{"featherweight"}, new String[]{"lightweight"}, "tic"));
        reg(new ArmoryMaterial(11, "ardite", "阿迪特", "Ardite", 0xE05414, "_contrast", "ardite",
                63.75f, 9.0f, 1.00f, 15.30f, 1.2f, 5.95f,
                new String[]{"subterranean"}, new String[]{"petravidity"}, "tic"));
        reg(new ArmoryMaterial(12, "manyullyn", "玛玉灵", "Manyullyn", 0xA93DF5, "_contrast", "manyullyn",
                90.00f, 10.5f, 1.00f, 21.60f, 1.4f, 8.40f,
                new String[]{"vengeful"}, new String[]{"prideful"}, "tic"));
        reg(new ArmoryMaterial(13, "copper", "铜", "Copper", 0xC97818, "_contrast", "copper",
                3.00f, 7.0f, 1.00f, 0.72f, 0.0f, 0.28f,
                new String[]{"ambitious"}, new String[]{"ambitious"}, "mite"));
        reg(new ArmoryMaterial(14, "bronze", "青铜", "Bronze", 0xCD8E3C, "_contrast", "bronze",
                5.40f, 8.0f, 1.00f, 1.30f, 0.4f, 0.50f,
                new String[]{"dense"}, new String[]{"dense"}, "tic"));
        reg(new ArmoryMaterial(15, "alubrass", "铝黄铜", "Alubrass", 0xE6B43C, "_contrast", "alubrass",
                4.50f, 7.5f, 1.00f, 1.08f, 0.2f, 0.42f,
                new String[]{"indomitable"}, new String[]{"indomitable"}, "tic"));
        reg(new ArmoryMaterial(16, "steel", "钢", "Steel", 0x7E848C, "_contrast", "steel",
                15.00f, 9.0f, 1.00f, 3.60f, 0.9f, 1.40f,
                new String[]{"steady"}, new String[]{"indomitable"}, "tic"));
        reg(new ArmoryMaterial(17, "blueslime", "蓝史莱姆", "Blue Slime", 0x74C8C7, "", null,
                4.00f, 3.0f, 1.10f, 0.96f, 0.4f, 0.38f,
                new String[]{"bouncy", "slimey_blue"}, new String[]{"slimey_blue"}, "tic"));
        reg(new ArmoryMaterial(18, "pigiron", "生铁", "Pig Iron", 0xF0A8A4, "_contrast", "pigiron",
                10.50f, 8.5f, 1.00f, 2.52f, 0.5f, 0.98f,
                new String[]{"baconlicious", "tasty"}, new String[]{"tasty"}, "tic"));
        reg(new ArmoryMaterial(19, "silver", "银", "Silver", 0xDCE2E8, "_contrast", "silver",
                3.00f, 7.0f, 1.00f, 0.72f, 0.2f, 0.28f,
                new String[]{"blessed"}, new String[]{"blessed"}, "mite"));
        reg(new ArmoryMaterial(20, "gold", "金", "Gold", 0xEDD02A, "_contrast", "gold",
                3.00f, 6.0f, 1.00f, 0.72f, 0.0f, 0.28f,
                new String[]{"voltaic"}, new String[]{"voltaic"}, "mite"));
        reg(new ArmoryMaterial(21, "ancient_metal", "远古金属", "Ancient Metal", 0x9CA696, "_contrast", "ancient_metal",
                12.00f, 8.0f, 1.00f, 2.88f, 0.5f, 1.12f,
                new String[]{"ancient_wisdom"}, new String[]{"ancient_wisdom"}, "mite"));
        reg(new ArmoryMaterial(22, "mithril", "秘银", "Mithril", 0xA4BBD0, "_contrast", "mithril",
                48.00f, 9.0f, 1.00f, 11.52f, 0.8f, 4.48f,
                new String[]{"arcane_aegis"}, new String[]{"arcane_aegis"}, "mite"));
        reg(new ArmoryMaterial(23, "adamantium", "艾德曼", "Adamantium", 0x7B7BA0, "_contrast", "adamantium",
                192.00f, 10.0f, 1.00f, 46.08f, 1.5f, 17.92f,
                new String[]{"adamant"}, new String[]{"adamant"}, "mite"));
        reg(new ArmoryMaterial(24, "radiant", "光辉合金", "Radiant Alloy", 0xFFF2A6, "_contrast", "radiant",
                210.00f, 11.2f, 1.00f, 50.40f, 1.8f, 19.60f,
                new String[]{"radiance"}, new String[]{"radiance"}, "tic"));
        reg(new ArmoryMaterial(25, "nickel", "镍", "Nickel", 0xB8C8E6, "_contrast", "nickel",
                6.75f, 8.0f, 1.00f, 1.62f, 0.3f, 0.63f,
                new String[]{"corrosive_ward"}, new String[]{"corrosive_ward"}, "itf"));
        reg(new ArmoryMaterial(26, "tungsten", "钨", "Tungsten", 0x585860, "_contrast", "tungsten",
                75.00f, 9.0f, 1.00f, 18.00f, 1.2f, 7.00f,
                new String[]{"refractory"}, new String[]{"refractory"}, "itf"));
        reg(new ArmoryMaterial(27, "uru", "乌鲁", "Uru", 0xB2BAE0, "_contrast", "uru",
                232.50f, 11.5f, 1.00f, 55.80f, 1.9f, 21.70f,
                new String[]{"godforged"}, new String[]{"godforged"}, "itf"));
        reg(new ArmoryMaterial(28, "vibranium", "振金", "Vibranium", 0x6886B8, "_contrast", "vibranium",
                270.00f, 12.5f, 1.00f, 64.80f, 2.2f, 25.20f,
                new String[]{"kinetic_absorb"}, new String[]{"kinetic_absorb"}, "ite"));
        reg(new ArmoryMaterial(29, "sacred_ancient_metal", "神圣远古金属", "Sacred Ancient Metal", 0xB8BA7C, "_contrast", "sacred_ancient_metal",
                15.00f, 9.0f, 1.00f, 3.60f, 0.7f, 1.40f,
                new String[]{"sacred_ward"}, new String[]{"sacred_ward"}, "itf"));
        reg(new ArmoryMaterial(30, "fake_vibranium", "伪振金", "Pseudo-Vibranium", 0x7A8EC2, "_contrast", "fake_vibranium",
                3.00f, 6.0f, 1.00f, 0.72f, 0.3f, 0.28f,
                new String[]{"resonant_echo"}, new String[]{"resonant_echo"}, "itf"));
        reg(new ArmoryMaterial(31, "wolf_fur", "狼皮", "Wolf Fur", 0xB5ACA0, "", null,
                2.40f, 5.0f, 1.05f, 0.58f, 0.2f, 0.22f,
                new String[]{"thermal_coat"}, new String[]{"thermal_coat"}, "itf"));
        reg(new ArmoryMaterial(32, "ice_chunk", "寒冰块", "Ice Chunk", 0x9FD8FF, "", null,
                1.80f, 4.5f, 0.95f, 0.43f, 0.2f, 0.17f,
                new String[]{"glacial_chill"}, new String[]{"glacial_chill"}, "itf"));
        reg(new ArmoryMaterial(33, "sponge", "海绵", "Sponge", 0xCACA4E, "", null,
                1.50f, 2.0f, 1.00f, 0.36f, 0.0f, 0.14f,
                new String[]{"absorbent"}, new String[]{"absorbent"}, "base"));
        // 5 Custom MITE Special Smeltery Alloys (+1.3 ~ +2.0 Levels above Base Ingredients, 13.0级 Endgame Peak!)
        reg(new ArmoryMaterial(34, "sterlingsilver", "辉银", "Gleaming Silver", 0xCCE6FA, "_contrast", "sterlingsilver",
                26.25f, 9.5f, 1.00f, 6.30f, 0.9f, 2.45f,
                new String[]{"holy_eclipse_armor", "corrosive_ward"}, new String[]{"holy_eclipse_armor", "corrosive_ward"}, "alloy"));
        reg(new ArmoryMaterial(35, "aetherium", "奥利哈刚", "Orichalcum", 0x5EE0D6, "_contrast", "aetherium",
                67.50f, 10.5f, 1.00f, 16.20f, 1.2f, 6.30f,
                new String[]{"astral_conduit_armor", "arcane_aegis"}, new String[]{"astral_conduit_armor", "arcane_aegis"}, "alloy"));
        reg(new ArmoryMaterial(36, "hellsteel", "熔岩钢", "Magma Steel", 0xC22820, "_contrast", "hellsteel",
                90.00f, 10.8f, 1.00f, 21.60f, 1.5f, 8.40f,
                new String[]{"hellfire_carapace_armor", "infernal"}, new String[]{"hellfire_carapace_armor"}, "alloy"));
        reg(new ArmoryMaterial(37, "celestial", "钴钢", "Cobalt Steel", 0x5E7EEF, "_contrast", "celestial",
                225.00f, 12.0f, 1.00f, 54.00f, 2.0f, 21.00f,
                new String[]{"spatial_aegis_armor", "adamant"}, new String[]{"spatial_aegis_armor"}, "alloy"));
        reg(new ArmoryMaterial(38, "primordial", "泰坦金", "Titan Gold", 0xB24CEF, "_contrast", "primordial",
                300.00f, 13.0f, 1.00f, 72.00f, 2.5f, 28.00f,
                new String[]{"singularity_aegis_armor", "corrosive_ward"}, new String[]{"singularity_aegis_armor", "corrosive_ward"}, "alloy"));
        // Additional TiC 2.13.0.183 Materials
        reg(new ArmoryMaterial(39, "knightslime", "骑士史莱姆", "KnightSlime", 0xAC65E2, "_contrast", "knightslime",
                12.00f, 8.5f, 1.00f, 2.88f, 0.6f, 1.12f,
                new String[]{"indomitable", "bouncy"}, new String[]{"indomitable"}, "tic"));
        reg(new ArmoryMaterial(40, "magmaslime", "岩浆史莱姆", "Magma Slime", 0xFF8C1A, "", null,
                4.20f, 5.0f, 1.00f, 1.00f, 0.5f, 0.40f,
                new String[]{"infernal", "bouncy"}, new String[]{"infernal"}, "tic"));
        reg(new ArmoryMaterial(41, "electrum", "琥珀金", "Electrum", 0xF0D84E, "_contrast", "electrum",
                4.50f, 7.8f, 1.00f, 1.08f, 0.3f, 0.42f,
                new String[]{"voltaic", "blessed"}, new String[]{"voltaic"}, "tic"));
        reg(new ArmoryMaterial(42, "firewood", "炽木", "Lavawood", 0xC6430E, "", null,
                4.20f, 6.0f, 1.00f, 1.00f, 0.3f, 0.40f,
                new String[]{"aridiculous"}, new String[]{"aridiculous"}, "tic"));
        // --- 6 Twilight Forest MITE (twilight_mite) Native Armor Materials ---
        reg(new ArmoryMaterial(TWILIGHT_IRONWOOD, "twilight_ironwood", "铁木", "Ironwood", 0x83764B, "_contrast", "twilight_ironwood",
                36.00f, 8.0f, 1.00f, 8.64f, 0.5f, 3.36f,
                new String[]{"twilight_vitalroot_armor"}, new String[]{"twilight_vitalroot_armor"}, "twilight"));
        reg(new ArmoryMaterial(TWILIGHT_STEELEAF, "twilight_steeleaf", "钢叶", "Steeleaf", 0x5E9648, "_contrast", "twilight_steeleaf",
                54.00f, 8.5f, 1.00f, 12.96f, 0.7f, 5.04f,
                new String[]{"twilight_synergy_armor"}, new String[]{"twilight_synergy_armor"}, "twilight"));
        reg(new ArmoryMaterial(TWILIGHT_KNIGHTMETAL, "twilight_knightmetal", "骑士金属", "Knightmetal", 0xA3B391, "_contrast", "twilight_knightmetal",
                96.00f, 9.0f, 1.00f, 23.04f, 1.0f, 8.96f,
                new String[]{"twilight_stalwart_armor"}, new String[]{"twilight_stalwart_armor"}, "twilight"));
        reg(new ArmoryMaterial(TWILIGHT_FIERY, "twilight_fiery", "炽铁", "Fiery Metal", 0xD6621E, "_contrast", "twilight_fiery",
                144.00f, 10.0f, 1.00f, 34.56f, 1.3f, 13.44f,
                new String[]{"twilight_fiery_armor", "infernal"}, new String[]{"twilight_fiery_armor"}, "twilight"));
        reg(new ArmoryMaterial(TWILIGHT_NAGASCALE, "twilight_nagascale", "娜迦鳞片", "Naga Scale", 0x3E742B, "", null,
                9.00f, 8.0f, 1.00f, 2.16f, 0.4f, 0.84f,
                new String[]{"twilight_naga_armor"}, new String[]{"twilight_naga_armor"}, "twilight"));
        reg(new ArmoryMaterial(TWILIGHT_YETIFUR, "twilight_yetifur", "雪怪毛皮", "Alpha Yeti Fur", 0x7BA4E0, "", null,
                8.50f, 8.0f, 1.00f, 2.04f, 0.4f, 0.79f,
                new String[]{"twilight_yeti_armor"}, new String[]{"twilight_yeti_armor"}, "twilight"));
    }

    private static ArmoryMaterial adaptArmoryMaterial(ArmoryMaterial m) {
        if (m == null || !TwilightHardcoreLinkage.isHardcoreTwilightLoaded()) return m;
        switch (m.key) {
            case "bronze":
                return rebuildArm(m, 9.00f, 8.5f, 2.16f, 0.5f, 0.84f);
            case "steel":
                return rebuildArm(m, 36.00f, 9.8f, 8.64f, 1.1f, 3.36f);
            case "sterlingsilver":
                return rebuildArm(m, 45.00f, 10.5f, 10.80f, 1.2f, 4.20f);
            case "twilight_ironwood":
                return rebuildArm(m, 31.50f, 8.8f, 7.56f, 0.7f, 2.94f);
            case "twilight_steeleaf":
                return rebuildArm(m, 48.00f, 9.6f, 11.52f, 0.9f, 4.48f);
            case "twilight_knightmetal":
                return rebuildArm(m, 84.00f, 10.2f, 20.16f, 1.3f, 7.84f);
            case "twilight_fiery":
                return rebuildArm(m, 120.00f, 11.8f, 28.80f, 1.7f, 11.20f);
            case "aetherium":
                return rebuildArm(m, 101.25f, 12.0f, 24.30f, 1.6f, 9.45f);
            case "manyullyn":
                return rebuildArm(m, 126.00f, 12.0f, 30.24f, 1.8f, 11.76f);
            case "hellsteel":
                return rebuildArm(m, 126.00f, 12.5f, 30.24f, 1.9f, 11.76f);
            case "uru":
                return rebuildArm(m, 240.00f, 13.0f, 57.60f, 2.2f, 22.40f);
            case "radiant":
            case "celestial":
                return rebuildArm(m, 300.00f, 14.0f, 72.00f, 2.6f, 28.00f);
            case "vibranium":
                return rebuildArm(m, 345.00f, 14.5f, 82.80f, 2.8f, 32.20f);
            case "primordial":
                return rebuildArm(m, 384.00f, 15.0f, 92.16f, 3.2f, 35.84f);
            default:
                return m;
        }
    }

    private static ArmoryMaterial rebuildArm(ArmoryMaterial m, float cDur, float cDef, float pDur, float pTough, float tDur) {
        return new ArmoryMaterial(m.id, m.key, m.cnName, m.enName, m.color, m.texVariant, m.castFluid,
                cDur, cDef, m.plateModifier, pDur, pTough, tDur, m.coreTraits, m.otherTraits, m.sourceMod);
    }

    private static void reg(ArmoryMaterial raw) {
        if (raw.id < 60) {
            BASE_BUILTINS.add(raw);
        }
        ArmoryMaterial m = adaptArmoryMaterial(raw);
        BY_ID.put(m.id, m);
        ALL_LIST.add(m);
        if (m.castFluid != null && !m.castFluid.isEmpty()) {
            BY_FLUID.put(m.castFluid, m);
        }
    }

    public static synchronized void reloadForCurrentEnvironment() {
        TwilightHardcoreLinkage.clearDetectionCache();
        List<ArmoryMaterial> dynBackup = new ArrayList<>();
        for (ArmoryMaterial cur : ALL_LIST) {
            if (cur.id >= 60) dynBackup.add(cur);
        }
        BY_ID.clear();
        BY_FLUID.clear();
        ALL_LIST.clear();
        for (ArmoryMaterial base : BASE_BUILTINS) {
            ArmoryMaterial m = adaptArmoryMaterial(base);
            BY_ID.put(m.id, m);
            ALL_LIST.add(m);
            if (m.castFluid != null && !m.castFluid.isEmpty()) {
                BY_FLUID.put(m.castFluid, m);
            }
        }
        for (ArmoryMaterial dyn : dynBackup) {
            BY_ID.put(dyn.id, dyn);
            ALL_LIST.add(dyn);
            if (dyn.castFluid != null && !dyn.castFluid.isEmpty()) {
                BY_FLUID.put(dyn.castFluid, dyn);
            }
        }
    }


    public static synchronized ArmoryMaterial registerDynamicFromTConstruct(slimeknights.tconstruct.mite.lib.TinkerMaterial tm) {
        if (tm == null) return null;
        if (BY_ID.containsKey(tm.id)) return BY_ID.get(tm.id);
        if (tm.castFluid != null && BY_FLUID.containsKey(tm.castFluid)) return BY_FLUID.get(tm.castFluid);
        List<String> mapped = new ArrayList<>();
        for (String tr : tm.headTraits) {
            if ("hellfire_leech".equals(tr)) mapped.add("infernal");
            else if ("mithril_arcane".equals(tr)) mapped.add("arcane_aegis");
            else if ("adamant_edge".equals(tr)) mapped.add("indomitable");
            else mapped.add("dense");
        }
        if (mapped.isEmpty()) mapped.add("dense");
        String[] arr = mapped.toArray(new String[0]);
        ArmoryMaterial am = new ArmoryMaterial(
                tm.id, tm.key, tm.cnName, tm.enName, tm.color,
                "_contrast", tm.castFluid,
                tm.armorCoreDurability, tm.armorCoreDefense,
                tm.armorPlateModifier, tm.armorPlateDurability, tm.armorPlateToughness,
                tm.armorTrimDurability,
                arr, arr, "dynamic"
        );
        reg(am);
        CONARM_TO_TIC_DYNAMIC.put(am.id, tm.id);
        return am;
    }

    public static List<ArmoryMaterial> all() {
        return Collections.unmodifiableList(ALL_LIST);
    }

    public static ArmoryMaterial get(int id) {
        ArmoryMaterial m = BY_ID.get(id);
        return m != null ? m : BY_ID.get(IRON);
    }

    public static ArmoryMaterial byFluid(String fluid) {
        if (fluid == null) return null;
        String clean = fluid.startsWith("molten_") ? fluid.substring(7) : fluid;
        if (clean.contains(":")) clean = clean.substring(clean.indexOf(':') + 1);
        return BY_FLUID.get(clean);
    }

    public static boolean hasModSafe(String modId) {
        try {
            return FishModLoader.hasMod(modId);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isAvailable(int id) {
        if (id == STONE) return false;
        ArmoryMaterial m = BY_ID.get(id);
        if (m == null) return false;
        switch (m.sourceMod) {
            case "base":
            case "mite":
                return true;
            case "ite":
                return hasModSafe("mite_ite") || getRepresentativeItem(id) != null;
            case "twilight":
                return hasModSafe("twilight_mite") || getRepresentativeItem(id) != null;
            case "dynamic":
                return getRepresentativeItem(id) != null;
            case "itf":
                return hasModSafe("mite-itf-reborn") || (id <= 27 && hasModSafe("tconstruct_mite")) || getRepresentativeItem(id) != null;
            case "alloy":
            case "tic":
                return id != RADIANT || getRepresentativeItem(id) != null;
            default:
                return true;
        }
    }

    private static Item reflectItemField(String clsName, String fieldName) {
        try {
            Class<?> c = Class.forName(clsName);
            Field f = c.getField(fieldName);
            Object v = f.get(null);
            if (v instanceof Item) return (Item) v;
            if (v instanceof Block) {
                Block b = (Block) v;
                return Item.itemsList[b.blockID];
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Item reflectTicMapItem(String mapField, String key) {
        if ("ingots".equals(mapField)) {
            String k = "alumite".equals(key) ? "alubrass" : key;
            Item t2 = TinkerContent.ALLOY_INGOTS.get(k);
            if (t2 != null) return t2;
        }
        return null;
    }

    /** Returns primary crafting/repair item (1 ingot or 1 unit = 2 halfIngots) for a material. */
    public static ItemStack getRepresentativeItem(int matId) {
        switch (matId) {
            case WOOD: return new ItemStack(Block.planks);
            case STONE: return new ItemStack(Block.cobblestone);
            case IRON: return new ItemStack(Item.ingotIron);
            case FLINT: return new ItemStack(Item.flint);
            case CACTUS: return new ItemStack(Block.cactus);
            case BONE: return new ItemStack(Item.bone);
            case OBSIDIAN: return new ItemStack(Block.obsidian);
            case NETHERRACK: return new ItemStack(Block.netherrack);
                        case PAPER: return new ItemStack(Item.paper);
            case COPPER: return new ItemStack(Item.ingotCopper);
            case SILVER: return new ItemStack(Item.ingotSilver);
            case GOLD: return new ItemStack(Item.ingotGold);
            case ANCIENT_METAL: return new ItemStack(Item.ingotAncientMetal);
            case MITHRIL: return new ItemStack(Item.ingotMithril);
            case ADAMANTIUM: return new ItemStack(Item.ingotAdamantium);
            case SPONGE: return new ItemStack(Block.sponge);
            case BRONZE: {
                Item it = reflectTicMapItem("ingots", "bronze");
                return it != null ? new ItemStack(it) : null;
            }
            case STEEL: {
                Item it = reflectTicMapItem("ingots", "steel");
                return it != null ? new ItemStack(it) : null;
            }
            case COBALT: {
                Item it = reflectTicMapItem("ingots", "cobalt");
                return it != null ? new ItemStack(it) : null;
            }
            case ARDITE: {
                Item it = reflectTicMapItem("ingots", "ardite");
                return it != null ? new ItemStack(it) : null;
            }
            case MANYULLYN: {
                Item it = reflectTicMapItem("ingots", "manyullyn");
                return it != null ? new ItemStack(it) : null;
            }
            case ALUMITE: {
                Item it = reflectTicMapItem("ingots", "alumite");
                return it != null ? new ItemStack(it) : null;
            }
            case PIGIRON: {
                Item it = reflectTicMapItem("ingots", "pigiron");
                return it != null ? new ItemStack(it) : null;
            }
            case BLUESLIME:
                return TinkerContent.slimeCrystalBlue != null ? new ItemStack(TinkerContent.slimeCrystalBlue) : new ItemStack(Item.slimeBall);
            case SLIME:
                return TinkerContent.slimeCrystalGreen != null ? new ItemStack(TinkerContent.slimeCrystalGreen) : new ItemStack(Item.slimeBall);
            case MAGMASLIME:
                return TinkerContent.slimeCrystalMagma != null ? new ItemStack(TinkerContent.slimeCrystalMagma) : new ItemStack(Item.magmaCream);
            case FIREWOOD:
                return TinkerContent.lavawood != null ? new ItemStack(TinkerContent.lavawood) : new ItemStack(Item.blazeRod);
            case STERLINGSILVER:
            case AETHERIUM:
            case HELLSTEEL:
            case CELESTIAL:
            case PRIMORDIAL:
            case KNIGHTSLIME:
            case ELECTRUM: {
                ArmoryMaterial m = get(matId);
                Item ing = TinkerContent.ALLOY_INGOTS.get(m.key);
                return ing != null ? new ItemStack(ing) : null;
            }
            case RADIANT: {
                Item it = reflectItemField("port.tconstruct.game.RadiantEquipment", "radiantIngot");
                if (it == null) it = reflectTicMapItem("ingots", "radiant");
                return it != null ? new ItemStack(it) : null;
            }
            case NICKEL: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "nickelIngot");
                if (it == null) it = reflectTicMapItem("ingots", "nickel");
                return it != null ? new ItemStack(it) : null;
            }
            case TUNGSTEN: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "tungstenIngot");
                if (it == null) it = reflectTicMapItem("ingots", "tungsten");
                return it != null ? new ItemStack(it) : null;
            }
            case URU: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "uruIngot");
                if (it == null) it = reflectTicMapItem("ingots", "uru");
                return it != null ? new ItemStack(it) : null;
            }
            case VIBRANIUM: {
                Item it = reflectItemField("net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit", "VIBRANIUM_INGOT");
                return it != null ? new ItemStack(it) : null;
            }
            case SACRED_ANCIENT_METAL: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "ancientMetalArmorPiece");
                return it != null ? new ItemStack(it) : null;
            }
            case FAKE_VIBRANIUM: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "vibraniumSword");
                return it != null ? new ItemStack(it) : null;
            }
            case WOLF_FUR: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "wolf_fur");
                return it != null ? new ItemStack(it) : null;
            }
            case ICE_CHUNK: {
                Item it = reflectItemField("net.oilcake.mitelros.registry.item.Items", "iceChunk");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_IRONWOOD:
                return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_IRONWOOD);
            case TWILIGHT_STEELEAF:
                return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_STEELEAF);
            case TWILIGHT_KNIGHTMETAL:
                return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_KNIGHTMETAL);
            case TWILIGHT_FIERY:
                return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_FIERY);
            case TWILIGHT_NAGASCALE:
                return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_NAGASCALE);
            case TWILIGHT_YETIFUR:
                return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_YETIFUR);
            default:
                if (CONARM_TO_TIC_DYNAMIC.containsKey(matId)) {
                    return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepresentativeItem(CONARM_TO_TIC_DYNAMIC.get(matId));
                }
                return null;
        }
    }

    /**
     * Resolves a non-metal Part Builder / Armor Station material input stack to (materialId, halfIngotUnits).
     * 1 ingot/unit = 2 halfIngots (so 4-ingot helmet_core needs 8 halfIngots = 4 planks/stones/wolf_furs).
     * Returns int[]{matId, halfIngotUnits} or null if not a valid non-metal part builder material.
     */

    public static List<ItemStack> createPartBuilderRefunds(int matId, int excessHalfUnits, ItemStack sampleInput) {
        List<ItemStack> refunds = new ArrayList<>();
        if (excessHalfUnits <= 0) return refunds;
        if (matId == WOOD) {
            int plankSub = 0;
            if (sampleInput != null && (sampleInput.itemID == Block.wood.blockID || sampleInput.itemID == Block.planks.blockID)) {
                plankSub = sampleInput.getItemSubtype() & 3;
            }
            int planks = excessHalfUnits / 2;
            while (planks > 0) {
                int batch = Math.min(64, planks);
                refunds.add(new ItemStack(Block.planks, batch, plankSub));
                planks -= batch;
            }
            int sticks = excessHalfUnits % 2;
            if (sticks > 0) {
                refunds.add(new ItemStack(Item.stick, sticks, 0));
            }
        } else if (matId == PAPER) {
            int papers = excessHalfUnits;
            while (papers > 0) {
                int batch = Math.min(64, papers);
                refunds.add(new ItemStack(Item.paper, batch, 0));
                papers -= batch;
            }
        }
        return refunds;
    }

    public static int[] matchNonMetalPartInput(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        int id = stack.itemID;
        if (id == Block.planks.blockID) return new int[]{WOOD, 2};
        if (id == Block.wood.blockID || (id >= 0 && id < Block.blocksList.length && Block.blocksList[id] instanceof BlockLog)) return new int[]{WOOD, 8};
        if (id == Item.stick.itemID) return new int[]{WOOD, 1};
        // Authentic MITE 196: Stone armor parts disabled!
        if (id == Item.flint.itemID) return new int[]{FLINT, 2};
        if (id == Block.cactus.blockID) return new int[]{CACTUS, 2};
        if (id == Item.bone.itemID) return new int[]{BONE, 2};
        if (id == Block.obsidian.blockID) return new int[]{OBSIDIAN, 2};
        if (id == Block.netherrack.blockID || id == Item.netherrackBrick.itemID) return new int[]{NETHERRACK, 2};
        if (id == Item.slimeBall.itemID) return new int[]{SLIME, 2};
        if (id == Item.paper.itemID) return new int[]{PAPER, 1};
        if (id == Item.book.itemID) return new int[]{PAPER, 3};
        if (id == Block.sponge.blockID) return new int[]{SPONGE, 2};

        Item wolfFur = reflectItemField("net.oilcake.mitelros.registry.item.Items", "wolf_fur");
        if (wolfFur != null && id == wolfFur.itemID) return new int[]{WOLF_FUR, 2};

        Item iceChunk = reflectItemField("net.oilcake.mitelros.registry.item.Items", "iceChunk");
        if (iceChunk != null && id == iceChunk.itemID) return new int[]{ICE_CHUNK, 2};
        if (id == Block.ice.blockID) return new int[]{ICE_CHUNK, 2};
        if (TinkerContent.slimeCrystalGreen != null && id == TinkerContent.slimeCrystalGreen.itemID) return new int[]{SLIME, 2};
        if (TinkerContent.slimeCrystalBlue != null && id == TinkerContent.slimeCrystalBlue.itemID) return new int[]{BLUESLIME, 2};
        if (TinkerContent.slimeCrystalMagma != null && id == TinkerContent.slimeCrystalMagma.itemID) return new int[]{MAGMASLIME, 2};
        if (TinkerContent.lavawood != null && id == TinkerContent.lavawood.blockID) return new int[]{FIREWOOD, 2};
        Item nagaScale = slimeknights.tconstruct.mite.lib.TinkerMaterials.reflectTwilightItem("naga_scale");
        if (nagaScale != null && id == nagaScale.itemID) return new int[]{TWILIGHT_NAGASCALE, 2};
        Item yetiFur = slimeknights.tconstruct.mite.lib.TinkerMaterials.reflectTwilightItem("alpha_yeti_fur");
        if (yetiFur != null && id == yetiFur.itemID) return new int[]{TWILIGHT_YETIFUR, 2};
        Item steeleaf = slimeknights.tconstruct.mite.lib.TinkerMaterials.reflectTwilightItem("steeleaf_ingot");
        if (steeleaf != null && id == steeleaf.itemID) return new int[]{TWILIGHT_STEELEAF, 2};

        return null;
    }

    /**
     * Returns repair units (in 1/9ths of an ingot: nugget = 1, ingot/unit = 9, block = 81)
     * if stack matches the target materialId for repairing an armor piece!
     */
    public static int getRepairUnits(ItemStack stack, int matId) {
        if (stack == null || stack.getItem() == null) return 0;
        int id = stack.itemID;
        Item rep = getRepresentativeItem(matId) != null ? getRepresentativeItem(matId).getItem() : null;
        if (rep != null && id == rep.itemID) return 9;

        switch (matId) {
            case WOOD:
                if (id == Item.stick.itemID) return 4;
                if (id == Block.wood.blockID) return 36;
                break;
            case STONE:
                if (id == Block.stone.blockID || id == Block.cobblestone.blockID) return 9;
                break;
            case IRON:
                if (id == Item.ironNugget.itemID) return 1;
                if (id == Block.blockIron.blockID) return 81;
                break;
            case COPPER:
                if (id == Item.copperNugget.itemID) return 1;
                if (id == Block.blockCopper.blockID) return 81;
                break;
            case SILVER:
                if (id == Item.silverNugget.itemID) return 1;
                if (id == Block.blockSilver.blockID) return 81;
                break;
            case GOLD:
                if (id == Item.goldNugget.itemID) return 1;
                if (id == Block.blockGold.blockID) return 81;
                break;
            case ANCIENT_METAL:
                if (id == Item.ancientMetalNugget.itemID) return 1;
                if (id == Block.blockAncientMetal.blockID) return 81;
                break;
            case MITHRIL:
                if (id == Item.mithrilNugget.itemID) return 1;
                if (id == Block.blockMithril.blockID) return 81;
                break;
            case ADAMANTIUM:
                if (id == Item.adamantiumNugget.itemID) return 1;
                if (id == Block.blockAdamantium.blockID) return 81;
                break;
            case NICKEL: {
                Item nug = reflectItemField("net.oilcake.mitelros.registry.item.Items", "nickelNugget");
                if (nug != null && id == nug.itemID) return 1;
                break;
            }
            case TUNGSTEN: {
                Item nug = reflectItemField("net.oilcake.mitelros.registry.item.Items", "tungstenNugget");
                if (nug != null && id == nug.itemID) return 1;
                break;
            }
            case URU: {
                Item nug = reflectItemField("net.oilcake.mitelros.registry.item.Items", "uruNugget");
                if (nug != null && id == nug.itemID) return 1;
                break;
            }
            case VIBRANIUM: {
                Item nug = reflectItemField("net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit", "VIBRANIUM_NUGGET");
                if (nug != null && id == nug.itemID) return 1;
                Item blk = reflectItemField("net.xiaoyu233.mitemod.miteite.block.MITEITEBlockRegistryInit", "blockVibranium");
                if (blk != null && id == blk.itemID) return 81;
                break;
            }
            case SACRED_ANCIENT_METAL: {
                if (id == Item.ingotAncientMetal.itemID || id == Item.ingotGold.itemID) return 4;
                break;
            }
            case FAKE_VIBRANIUM: {
                if (id == Item.ingotMithril.itemID || id == Block.obsidian.blockID) return 6;
                break;
            }
        }
        if (matId == TWILIGHT_KNIGHTMETAL) {
            int u = slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepairUnits(stack, slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_KNIGHTMETAL);
            if (u > 0) return u;
        }
        if (matId == TWILIGHT_IRONWOOD || matId == TWILIGHT_STEELEAF || matId == TWILIGHT_FIERY) {
            int ticId = matId == TWILIGHT_IRONWOOD ? slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_IRONWOOD
                    : (matId == TWILIGHT_STEELEAF ? slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_STEELEAF
                    : slimeknights.tconstruct.mite.lib.TinkerMaterials.TWILIGHT_FIERY);
            int u = slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepairUnits(stack, ticId);
            if (u > 0) return u;
        }
        if (CONARM_TO_TIC_DYNAMIC.containsKey(matId)) {
            return slimeknights.tconstruct.mite.lib.TinkerMaterials.getRepairUnits(stack, CONARM_TO_TIC_DYNAMIC.get(matId));
        }
        ArmoryMaterial m = BY_ID.get(matId);
        if (m != null) {
            Item nug = TinkerContent.ALLOY_NUGGETS.get(m.key);
            if (nug != null && id == nug.itemID) return 1;
            Block blk = TinkerContent.ALLOY_BLOCKS.get(m.key);
            if (blk != null && id == blk.blockID) return 81;
        }
        return 0;
    }
}
