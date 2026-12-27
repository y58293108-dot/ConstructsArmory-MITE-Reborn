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

import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.ItemStack;
import java.util.List;
import slimeknights.tconstruct.mite.api.TinkerAddonApi;
import slimeknights.tconstruct.mite.lib.CastTierSystem;

public final class TConstruct2Bridge implements TinkerAddonApi.ISmelteryCastHandler, TinkerAddonApi.IPartBuilderHandler {
    private static boolean registered = false;

    public static void registerWithTConstruct2() {
        TinkerAddonApi.registerDynamicMaterialListener(mat -> c4.conarm.mite.lib.ArmoryMaterials.registerDynamicFromTConstruct(mat));
        for (slimeknights.tconstruct.mite.lib.TinkerMaterial tm : slimeknights.tconstruct.mite.lib.TinkerMaterials.all()) {
            if ("dynamic".equals(tm.sourceMod)) {
                c4.conarm.mite.lib.ArmoryMaterials.registerDynamicFromTConstruct(tm);
            }
        }
        if (registered) return;
        registered = true;
        TConstruct2Bridge bridge = new TConstruct2Bridge();
        TinkerAddonApi.registerSmelteryHandler(bridge);
        TinkerAddonApi.registerPartBuilderHandler(bridge);
        for (ItemArmorMold pat : ConArmContent.PATTERN_LIST) {
            TinkerAddonApi.registerStencilOutput(pat);
        }
    }

    @Override
    public TinkerAddonApi.CastResult tryTableCast(String fluid, int availableMb, ItemStack tableMold) {
        if (fluid == null || tableMold == null) return null;

        // 1. Pouring ANY Tier-T Metal (288 mB, or 144 mB Alubrass) onto an existing ConArm Armor Part -> Tier-T Permanent Armor Cast!
        int forgedTier = CastTierSystem.getForgedCastTierFromFluid(fluid);
        int makeCost = CastTierSystem.getMakeCastFluidCostMb(fluid);
        if (forgedTier >= CastTierSystem.TIER_COPPER_GOLD && availableMb >= makeCost && tableMold.getItem() instanceof ItemArmorPart) {
            ItemArmorPart part = (ItemArmorPart) tableMold.getItem();
            ItemArmorMold metalCast = ConArmContent.METAL_CASTS.get(part.partKey);
            if (metalCast != null) {
                ItemStack tieredCast = CastTierSystem.createTieredCast(metalCast, 0, forgedTier);
                return new TinkerAddonApi.CastResult(fluid, makeCost, tieredCast, true, 40);
            }
        }

        // 2. Pouring Molten Clay (288 mB) onto an existing ConArm Armor Part -> Single-Use Clay Cast [Lv.2]!
        if ("clay".equals(fluid) && availableMb >= 288 && tableMold.getItem() instanceof ItemArmorPart) {
            ItemArmorPart part = (ItemArmorPart) tableMold.getItem();
            ItemArmorMold clayCast = ConArmContent.CLAY_CASTS.get(part.partKey);
            if (clayCast != null) {
                return new TinkerAddonApi.CastResult(fluid, 288, new ItemStack(clayCast, 1, 0), false, 30);
            }
        }

        // 3. Pouring Castable Metal into ConArm Clay Cast (Lv.2) or Tiered Permanent Metal Cast (Lv.2..Lv.7):
        //    Enforces MITE 196 Rule: castTier >= requiredMaterialTier!
        if (tableMold.getItem() instanceof ItemArmorMold) {
            ItemArmorMold mold = (ItemArmorMold) tableMold.getItem();
            if (mold.moldKind == ItemArmorMold.KIND_CLAY_CAST || mold.moldKind == ItemArmorMold.KIND_METAL_CAST) {
                boolean isClay = (mold.moldKind == ItemArmorMold.KIND_CLAY_CAST);
                int effTier = isClay ? CastTierSystem.TIER_COPPER_GOLD : CastTierSystem.getCastTier(tableMold);
                if (!CastTierSystem.canCastFluidWithTier(effTier, fluid, false)) {
                    return null;
                }
                ItemArmorPart part = ConArmContent.PARTS_BY_KEY.get(mold.shapeKey);
                ArmoryMaterial mat = ArmoryMaterials.byFluid(fluid);
                if (part != null && mat != null) {
                    int reqMb = part.getMoltenMbCost();
                    if (availableMb >= reqMb) {
                        return new TinkerAddonApi.CastResult(fluid, reqMb, new ItemStack(part, 1, mat.id), isClay, 40);
                    }
                }
            }
        }
        return null;
    }

    @Override
    public TinkerAddonApi.MeltResult tryMelt(ItemStack stack) {
        if (stack != null && stack.getItem() instanceof ItemArmorPart) {
            ItemArmorPart part = (ItemArmorPart) stack.getItem();
            ArmoryMaterial mat = ArmoryMaterials.get(stack.getItemSubtype());
            if (mat != null && mat.isCastableMetal()) {
                return new TinkerAddonApi.MeltResult(mat.castFluid, part.getMoltenMbCost());
            }
        }
        return null;
    }

    @Override
    public ItemStack tryBuildPart(ItemStack patternStack, ItemStack mat1, ItemStack mat2, int[] consumeOut) {
        return tryBuildPartWithRefunds(patternStack, mat1, mat2, consumeOut, null);
    }

    @Override
    public ItemStack tryBuildPartWithRefunds(ItemStack patternStack, ItemStack mat1, ItemStack mat2, int[] consumeOut, List<ItemStack> refundOut) {
        if (patternStack == null || !(patternStack.getItem() instanceof ItemArmorMold)) return null;
        ItemArmorMold mold = (ItemArmorMold) patternStack.getItem();

        ItemStack mStack = mat1 != null ? mat1 : mat2;
        int slotUsed = mat1 != null ? 1 : 2;
        if (mStack == null) return null;

        if (mold.moldKind == ItemArmorMold.KIND_PATTERN || mold.moldKind == ItemArmorMold.KIND_METAL_CAST) {
            int targetTier = CastTierSystem.getUpgradeTierFromIngotStack(mStack);
            int curTier = (mold.moldKind == ItemArmorMold.KIND_METAL_CAST) ? CastTierSystem.getCastTier(patternStack) : 0;
            ItemArmorMold metalCast = ConArmContent.METAL_CASTS.get(mold.shapeKey);
            if (metalCast != null && targetTier >= CastTierSystem.TIER_COPPER_GOLD && targetTier > curTier && mStack.stackSize >= 2) {
                consumeOut[0] = 1;
                consumeOut[slotUsed] = 2;
                return CastTierSystem.createTieredCast(metalCast, 0, targetTier);
            }
        }

        if (mold.moldKind != ItemArmorMold.KIND_PATTERN) return null;
        ItemArmorPart part = ConArmContent.PARTS_BY_KEY.get(mold.shapeKey);
        if (part == null) return null;

        int[] match1 = mat1 != null ? ArmoryMaterials.matchNonMetalPartInput(mat1) : null;
        int[] match2 = mat2 != null ? ArmoryMaterials.matchNonMetalPartInput(mat2) : null;
        if (match1 == null && match2 == null) return null;
        if (mat1 != null && match1 == null) return null;
        if (mat2 != null && match2 == null) return null;
        if (match1 != null && match2 != null && match1[0] != match2[0]) return null;

        int matId = match1 != null ? match1[0] : match2[0];
        if (!ArmoryMaterials.isAvailable(matId)) return null;
        ArmoryMaterial mat = ArmoryMaterials.get(matId);
        if (mat.isCastableMetal()) return null;

        int needHalfUnits = part.getHalfIngotCost();
        int avail1 = match1 != null ? mat1.stackSize * match1[1] : 0;
        int avail2 = match2 != null ? mat2.stackSize * match2[1] : 0;
        if (avail1 + avail2 < needHalfUnits) return null;

        boolean secondFirst = (match1 != null && match2 != null && match2[1] < match1[1]) || (match1 == null);
        int firstSlot = secondFirst ? 2 : 1;
        int secondSlot = secondFirst ? 1 : 2;
        ItemStack firstStack = secondFirst ? mat2 : mat1;
        ItemStack secondStack = secondFirst ? mat1 : mat2;
        int firstUnit = secondFirst ? (match2 != null ? match2[1] : 0) : (match1 != null ? match1[1] : 0);
        int secondUnit = secondFirst ? (match1 != null ? match1[1] : 0) : (match2 != null ? match2[1] : 0);

        int remNeed = needHalfUnits;
        int consumedUnits = 0;
        ItemStack refundSample = null;
        if (firstStack != null && firstUnit > 0 && remNeed > 0) {
            int take = Math.min(firstStack.stackSize, (remNeed + firstUnit - 1) / firstUnit);
            consumeOut[firstSlot] = take;
            int u = take * firstUnit;
            remNeed -= u;
            consumedUnits += u;
            refundSample = firstStack;
        }
        if (secondStack != null && secondUnit > 0 && remNeed > 0) {
            int take = Math.min(secondStack.stackSize, (remNeed + secondUnit - 1) / secondUnit);
            consumeOut[secondSlot] = take;
            int u = take * secondUnit;
            remNeed -= u;
            consumedUnits += u;
            refundSample = secondStack;
        }
        if (remNeed > 0) {
            consumeOut[1] = 0;
            consumeOut[2] = 0;
            return null;
        }
        consumeOut[0] = 0;
        int excess = consumedUnits - needHalfUnits;
        if (excess > 0 && refundOut != null) {
            refundOut.addAll(ArmoryMaterials.createPartBuilderRefunds(matId, excess, refundSample));
        }
        return new ItemStack(part, 1, matId);
    }
}
