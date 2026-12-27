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

import c4.conarm.mite.common.ItemTinkersArmor;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.NBTTagString;
import slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan;
import slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ArmorBuilder {
    public static final String TAG_CONARM = "ConArmData";
    // Exact MITE 196 ItemArmor slot durability units: 2 * {5, 8, 7, 4} = {10, 16, 14, 8}
    public static final int[] DURABILITY_MULTIPLIERS = new int[]{10, 16, 14, 8};
    // Exact MITE 196 ItemArmor slot protection fractions: {5/24, 8/24 (= 1/3 ≈ 0.3333), 7/24, 4/24}
    public static final float[] DEFENSE_MULTIPLIERS = new float[]{
            5.0f / 24.0f, 8.0f / 24.0f, 7.0f / 24.0f, 4.0f / 24.0f
    };
    public static final float[] PROTECTION_CAPS = new float[]{0.12f, 0.32f, 0.24f, 0.12f};
    public static final float CONARM_TO_MITE_PROTECTION = 1.0f;
    public static final int DEFAULT_MODIFIERS = 3;

    private ArmorBuilder() {}

    public static ItemStack buildArmor(Item armorItem, int armorType, int coreMatId, int plateMatId, int trimMatId) {
        if (armorItem == null || coreMatId == ArmoryMaterials.STONE || plateMatId == ArmoryMaterials.STONE || trimMatId == ArmoryMaterials.STONE) return null;
        ItemStack stack = new ItemStack(armorItem, 1, 0);
        NBTTagCompound root = new NBTTagCompound();
        NBTTagCompound data = new NBTTagCompound();
        data.setInteger("CoreMat", coreMatId);
        data.setInteger("PlateMat", plateMatId);
        data.setInteger("TrimMat", trimMatId);
        data.setInteger("PolishedMat", -1);
        data.setInteger("EmbossMat", -1);
        data.setBoolean("Broken", false);
        data.setInteger("ArmorLevel", 0);
        data.setInteger("ArmorXP", 0);
        data.setInteger("UsedModifiers", 0);
        data.setCompoundTag("Modifiers", new NBTTagCompound());
        data.setCompoundTag("ModProgress", new NBTTagCompound());
        root.setCompoundTag(TAG_CONARM, data);
        stack.setTagCompound(root);
        recalculateStats(stack, armorType);
        return stack;
    }

    private static final ThreadLocal<Boolean> RECALC_ARMOR_GUARD = new ThreadLocal<>();

    public static NBTTagCompound getData(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return null;
        if (!stack.getTagCompound().hasKey(TAG_CONARM)) return null;
        NBTTagCompound d = stack.getTagCompound().getCompoundTag(TAG_CONARM);
        int epoch = TwilightHardcoreLinkage.getCurrentStatEpoch();
        if (d.getInteger("StatEpoch") != epoch && !Boolean.TRUE.equals(RECALC_ARMOR_GUARD.get())
                && stack.getItem() instanceof ItemTinkersArmor) {
            RECALC_ARMOR_GUARD.set(Boolean.TRUE);
            try {
                recalculateStats(stack, ((ItemTinkersArmor) stack.getItem()).armorType);
            } finally {
                RECALC_ARMOR_GUARD.remove();
            }
        }
        return d;
    }

    public static NBTTagCompound getOrCreateData(ItemStack stack, int armorType) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        if (!stack.getTagCompound().hasKey(TAG_CONARM)) {
            ItemStack fresh = buildArmor(stack.getItem(), armorType, ArmoryMaterials.IRON, ArmoryMaterials.IRON, ArmoryMaterials.IRON);
            stack.getTagCompound().setCompoundTag(TAG_CONARM, fresh.getTagCompound().getCompoundTag(TAG_CONARM));
        }
        return stack.getTagCompound().getCompoundTag(TAG_CONARM);
    }

    public static void recalculateStats(ItemStack stack, int armorType) {
        TinkerEnchantmentBan.stripVanillaEnchantTags(stack);
        NBTTagCompound data = getOrCreateData(stack, armorType);
        int coreId = data.getInteger("CoreMat");
        int plateId = data.getInteger("PlateMat");
        int trimId = data.getInteger("TrimMat");
        int polishedId = data.hasKey("PolishedMat") ? data.getInteger("PolishedMat") : -1;
        int embossId = data.hasKey("EmbossMat") ? data.getInteger("EmbossMat") : -1;

        ArmoryMaterial core = ArmoryMaterials.get(coreId);
        ArmoryMaterial plate = ArmoryMaterials.get(plateId);
        ArmoryMaterial trim = ArmoryMaterials.get(trimId);

        int clampedSlot = Math.max(0, Math.min(3, armorType));
        int slotMult = DURABILITY_MULTIPLIERS[clampedSlot];

        // Multi-part durability: ((core 75% + trim 7%) * plateModifier + plate 18%) * slotMult
        // Pure single-material armor -> exact MITE 196 durability (e.g. Copper Chest 64, Iron 128, Mithril 1024, Adamantium 4096)!
        float baseUnits = (core.coreDurability + trim.trimExtraDurability) * plate.plateModifier + plate.plateDurability;
        int durability = Math.max(12, Math.round(baseUnits * slotMult));

        // Multi-part MITE 196 full-set matProt (75% Core + 18% Plate + 7% Trim; pure material = 100% exact matProt!)
        float effectiveMatProt = core.coreDefense * 0.75f + plate.coreDefense * 0.18f + trim.coreDefense * 0.07f;
        float toughness = plate.plateToughness;

        // Collect unique traits from Core + Plates + Trim + Emboss
        Set<String> traitSet = new LinkedHashSet<>();
        for (String t : core.coreTraits) traitSet.add(t);
        for (String t : plate.otherTraits) traitSet.add(t);
        for (String t : trim.otherTraits) traitSet.add(t);
        if (embossId >= 0) {
            ArmoryMaterial emb = ArmoryMaterials.get(embossId);
            for (String t : emb.coreTraits) traitSet.add(t);
            for (String t : emb.otherTraits) traitSet.add(t);
        }

        if (traitSet.contains("cheapskate")) {
            durability = Math.max(10, Math.round(durability * 0.80f));
        }
        if (traitSet.contains("skeletal")) {
            toughness += 0.3f;
        }
        if (traitSet.contains("refractory")) {
            toughness += 0.5f;
        }

        int totalModSlots = DEFAULT_MODIFIERS + data.getInteger("ArmorLevel");
        if (coreId == ArmoryMaterials.PAPER) totalModSlots += 2;
        if (plateId == ArmoryMaterials.PAPER) totalModSlots += 1;
        if (trimId == ArmoryMaterials.PAPER) totalModSlots += 1;
        if (coreId == ArmoryMaterials.ANCIENT_METAL) totalModSlots += 1;
        if (coreId == ArmoryMaterials.URU) totalModSlots += 1;
        if (coreId == ArmoryMaterials.VIBRANIUM) totalModSlots += 1;
        if (traitSet.contains("astral_conduit_armor")) totalModSlots += 2;
        if (traitSet.contains("singularity_aegis_armor")) totalModSlots += 1;

        if (polishedId >= 0) {
            ArmoryMaterial pol = ArmoryMaterials.get(polishedId);
            if (pol.plateToughness > toughness) {
                toughness = pol.plateToughness;
            } else {
                toughness += 0.25f;
            }
        }

        // Apply Tinkers' Armor Forge Modifier bonuses on authentic MITE 196 scale
        NBTTagCompound mods = data.getCompoundTag("Modifiers");
        if (mods.getInteger("emerald_armor") > 0) {
            durability = Math.round(durability * 1.5f);
            toughness += 0.4f;
        }
        if (mods.getInteger("diamond_armor") > 0) {
            durability += 200;
            effectiveMatProt += 0.5f;
            toughness += 0.5f;
        }
        int resLvl = mods.getInteger("resistant_armor");
        if (resLvl > 0) {
            effectiveMatProt += resLvl * 0.25f; // Max Lv.4 = +1.0 MITE tier (+0.33 on Chestplate)
            toughness += resLvl * 0.15f;
        }

        // Exact MITE 196 slot protection: matProt * (slotComponents / 24.0f) — ZERO toughness inflation!
        float pieceMiteProtection = effectiveMatProt * DEFENSE_MULTIPLIERS[clampedSlot];
        float pieceConArmDefense = pieceMiteProtection * (20.0f / TwilightHardcoreLinkage.getMaxEndgameProtection());

        int usedMods = data.getInteger("UsedModifiers");
        int freeMods = Math.max(0, totalModSlots - usedMods);

        data.setInteger("MaxDurability", Math.max(10, durability));
        data.setFloat("SetMiteTier", effectiveMatProt);
        data.setFloat("ConArmDefense", pieceConArmDefense);
        data.setFloat("MiteProtection", pieceMiteProtection);
        data.setFloat("Toughness", toughness);
        data.setInteger("FreeModifiers", freeMods);
        data.setInteger("TotalModifiers", totalModSlots);
        data.setInteger("StatEpoch", TwilightHardcoreLinkage.getCurrentStatEpoch());

        NBTTagList traitsNbt = new NBTTagList();
        for (String tr : traitSet) {
            traitsNbt.appendTag(new NBTTagString(tr, tr));
        }
        data.setTag("Traits", traitsNbt);

        if (stack.getItemDamage() >= data.getInteger("MaxDurability")) {
            stack.setItemDamage(data.getInteger("MaxDurability"));
            data.setBoolean("Broken", true);
        }
    }

    public static int getMaxDurability(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        return d != null && d.getInteger("MaxDurability") > 0 ? d.getInteger("MaxDurability") : 128;
    }

    public static boolean isBroken(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        if (d == null) return false;
        return d.getBoolean("Broken") || stack.getItemDamage() >= getMaxDurability(stack);
    }

    public static void setBroken(ItemStack stack, boolean broken) {
        NBTTagCompound d = getData(stack);
        if (d != null) {
            d.setBoolean("Broken", broken);
        }
    }

    public static float getToughness(ItemStack stack) {
        if (isBroken(stack)) return 0.0f;
        NBTTagCompound d = getData(stack);
        return d != null ? d.getFloat("Toughness") : 0.0f;
    }

    public static float getConArmDefense(ItemStack stack) {
        if (isBroken(stack)) return 0.0f;
        NBTTagCompound d = getData(stack);
        return d != null ? d.getFloat("ConArmDefense") : 0.0f;
    }

    public static float getBaseMiteProtection(ItemStack stack) {
        if (isBroken(stack)) return 0.0f;
        NBTTagCompound d = getData(stack);
        return d != null ? d.getFloat("MiteProtection") : 0.0f;
    }

    public static float getEquivalentMiteTier(ItemStack stack, int armorType) {
        if (isBroken(stack)) return 0.0f;
        NBTTagCompound d = getData(stack);
        if (d != null && d.hasKey("SetMiteTier")) return d.getFloat("SetMiteTier");
        float frac = DEFENSE_MULTIPLIERS[Math.max(0, Math.min(3, armorType))];
        return frac > 0.0f ? (getBaseMiteProtection(stack) / frac) : 0.0f;
    }

    public static int getCoreMaterial(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        return d != null ? d.getInteger("CoreMat") : ArmoryMaterials.IRON;
    }

    public static int getPlateMaterial(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        return d != null ? d.getInteger("PlateMat") : ArmoryMaterials.IRON;
    }

    public static int getTrimMaterial(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        return d != null ? d.getInteger("TrimMat") : ArmoryMaterials.IRON;
    }

    public static List<String> getTraits(ItemStack stack) {
        List<String> list = new ArrayList<>();
        NBTTagCompound d = getData(stack);
        if (d == null || !d.hasKey("Traits")) return list;
        NBTTagList tl = d.getTagList("Traits");
        for (int i = 0; i < tl.tagCount(); i++) {
            if (tl.tagAt(i) instanceof NBTTagString) {
                list.add(((NBTTagString) tl.tagAt(i)).data);
            }
        }
        return list;
    }

    public static boolean hasTrait(ItemStack stack, String traitId) {
        return getTraits(stack).contains(traitId);
    }

    public static int getModifierLevel(ItemStack stack, String modId) {
        NBTTagCompound d = getData(stack);
        if (d == null || !d.hasKey("Modifiers")) return 0;
        return d.getCompoundTag("Modifiers").getInteger(modId);
    }

    public static int getXpRequiredForNextLevel(int currentLevel) {
        int req = 80;
        for (int i = 0; i < currentLevel; i++) {
            req = Math.round(req * 1.75f);
        }
        return req;
    }

    public static boolean addArmorXP(ItemStack stack, int xpGain) {
        if (stack == null || !(stack.getItem() instanceof ItemTinkersArmor) || isBroken(stack) || xpGain <= 0) {
            return false;
        }
        ItemTinkersArmor armor = (ItemTinkersArmor) stack.getItem();
        NBTTagCompound d = getOrCreateData(stack, armor.armorType);
        int lvl = d.getInteger("ArmorLevel");
        if (lvl >= 6) return false;
        int xp = d.getInteger("ArmorXP") + xpGain;
        int req = getXpRequiredForNextLevel(lvl);
        if (xp >= req) {
            d.setInteger("ArmorLevel", lvl + 1);
            d.setInteger("ArmorXP", xp - req);
            recalculateStats(stack, armor.armorType);
            return true;
        } else {
            d.setInteger("ArmorXP", xp);
            return false;
        }
    }

    public static int repairArmor(ItemStack stack, int repairUnits) {
        if (stack == null || !(stack.getItem() instanceof ItemTinkersArmor) || repairUnits <= 0) return 0;
        int dmg = stack.getItemDamage();
        if (dmg <= 0 && !isBroken(stack)) return 0;
        int max = getMaxDurability(stack);
        float mult = hasTrait(stack, "cheap") || hasTrait(stack, "cheapskate") ? 1.25f : 1.0f;
        int heal = Math.max(1, Math.round((max * repairUnits / 27.0f) * mult));
        int newDmg = Math.max(0, dmg - heal);
        stack.setItemDamage(newDmg);
        if (newDmg < max) {
            setBroken(stack, false);
        }
        return dmg - newDmg;
    }
}
