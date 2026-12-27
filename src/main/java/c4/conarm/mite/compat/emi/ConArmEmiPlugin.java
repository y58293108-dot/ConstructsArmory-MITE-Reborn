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
package c4.conarm.mite.compat.emi;

import c4.conarm.mite.common.ConArmContent;
import c4.conarm.mite.common.ItemArmorMold;
import c4.conarm.mite.common.ItemArmorPart;
import c4.conarm.mite.common.ItemTinkersArmor;
import c4.conarm.mite.lib.ArmorBuilder;
import c4.conarm.mite.lib.ArmorModifiers;
import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import slimeknights.tconstruct.mite.lib.CastTierSystem;
import shims.java.net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ConArmEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        if (ConArmContent.armorStation == null || ConArmContent.armorForge == null) return;
        slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner.ensureScanned();
        for (slimeknights.tconstruct.mite.lib.TinkerMaterial tm : slimeknights.tconstruct.mite.lib.TinkerMaterials.all()) {
            if ("dynamic".equals(tm.sourceMod)) {
                ArmoryMaterials.registerDynamicFromTConstruct(tm);
            }
        }


        EmiStack stationStack = EmiStack.of(ConArmContent.armorStation);
        EmiStack forgeStack = EmiStack.of(ConArmContent.armorForge);
        EmiStack sampleHelm = EmiStack.of(ArmorBuilder.buildArmor(ConArmContent.helmet, 0,
                ArmoryMaterials.MANYULLYN, ArmoryMaterials.COBALT, ArmoryMaterials.GOLD));

        EmiRecipeCategory catAssembly = new EmiRecipeCategory(new ResourceLocation("conarm", "armor_assembly"), stationStack) {
            @Override
            public Text getName() {
                return Text.literal("匠魂护甲组装与部件");
            }
        };
        EmiRecipeCategory catModifiers = new EmiRecipeCategory(new ResourceLocation("conarm", "armor_modifiers"), forgeStack) {
            @Override
            public Text getName() {
                return Text.literal("匠魂护甲强化与配饰");
            }
        };
        EmiRecipeCategory catCasting = new EmiRecipeCategory(new ResourceLocation("conarm", "armor_casting"), sampleHelm) {
            @Override
            public Text getName() {
                return Text.literal("护甲铸模与金属浇铸");
            }
        };

        registry.addCategory(catAssembly);
        registry.addWorkstation(catAssembly, stationStack);
        registry.addWorkstation(catAssembly, forgeStack);

        registry.addCategory(catModifiers);
        registry.addWorkstation(catModifiers, forgeStack);

        registry.addCategory(catCasting);
        if (slimeknights.tconstruct.mite.common.TinkerContent.castingTable != null) {
            registry.addWorkstation(catCasting, EmiStack.of(slimeknights.tconstruct.mite.common.TinkerContent.castingTable));
        }
        if (slimeknights.tconstruct.mite.common.TinkerContent.smelteryDrain != null) {
            registry.addWorkstation(catCasting, EmiStack.of(slimeknights.tconstruct.mite.common.TinkerContent.smelteryDrain));
        }
        if (slimeknights.tconstruct.mite.common.TinkerContent.searedFaucet != null) {
            registry.addWorkstation(catCasting, EmiStack.of(slimeknights.tconstruct.mite.common.TinkerContent.searedFaucet));
        }

        // 1. Register 3-part Armor Assembly recipes across representative materials
        ItemArmorPart[] cores = new ItemArmorPart[]{
                ConArmContent.helmetCore, ConArmContent.chestCore, ConArmContent.leggingsCore, ConArmContent.bootsCore
        };
        for (int slot = 0; slot < 4; slot++) {
            ItemTinkersArmor armor = ConArmContent.getArmorBySlot(slot);
            for (ArmoryMaterial mat : ArmoryMaterials.all()) {
                if (!ArmoryMaterials.isAvailable(mat.id)) continue;
                ItemStack out = ArmorBuilder.buildArmor(armor, slot, mat.id, mat.id, mat.id);
                registry.addRecipe(new ConArmEmiRecipe(
                        catAssembly,
                        "assemble_" + slot + "_" + mat.key,
                        Arrays.asList(
                                EmiStack.of(new ItemStack(cores[slot], 1, mat.id)),
                                EmiStack.of(new ItemStack(ConArmContent.armorPlate, 1, mat.id)),
                                EmiStack.of(new ItemStack(ConArmContent.armorTrim, 1, mat.id))
                        ),
                        Collections.singletonList(stationStack),
                        Collections.singletonList(EmiStack.of(out)),
                        Arrays.asList(
                                Text.literal("支持任意3种不同材质自由混搭组装"),
                                Text.literal("耐久归零损坏不消失，用基底主材维修")
                        )
                ));
            }
        }

        // 2. Register Non-Metal Part Building & Smeltery Casting recipes
        for (String pk : ConArmContent.PART_KEYS) {
            ItemArmorPart part = ConArmContent.getPartByKey(pk);
            ItemArmorMold pat = ConArmContent.PATTERNS.get(pk);
            ItemArmorMold cast = ConArmContent.METAL_CASTS.get(pk);
            ItemArmorMold clay = ConArmContent.CLAY_CASTS.get(pk);
            if (part == null || pat == null || cast == null || clay == null) continue;

            // MITE 196 6-Tier Permanent Armor Cast creation recipes (Lv.2 .. Lv.7)
            for (int tier : CastTierSystem.ALL_METAL_CAST_TIERS) {
                String repFluid = CastTierSystem.getRepresentativeCastFluidForTier(tier);
                ItemStack tieredArmorCast = CastTierSystem.createTieredCast(cast, 0, tier);
                registry.addRecipe(new ConArmEmiRecipe(
                        catCasting,
                        "make_tier" + tier + "_cast_" + pk,
                        Arrays.<EmiIngredient>asList(
                                EmiStack.of(new ItemStack(part, 1, ArmoryMaterials.FLINT)),
                                new slimeknights.tconstruct.mite.compat.emi.TinkerMoltenStack(repFluid, 288)),
                        Collections.emptyList(),
                        Collections.singletonList(EmiStack.of(tieredArmorCast)),
                        Arrays.asList(
                                Text.literal("制模: 【" + cast.cnShapeName + CastTierSystem.getTierShortName(tier) + "铸模 Lv." + tier + "】"),
                                Text.literal("可浇筑 ≤ Lv." + tier + " 同级及低阶护甲件 (部件台配2锭也可直接升阶)")
                        )
                ));
            }
            registry.addRecipe(new ConArmEmiRecipe(
                    catCasting,
                    "make_clay_cast_" + pk,
                    Arrays.<EmiIngredient>asList(
                            EmiStack.of(new ItemStack(part, 1, ArmoryMaterials.FLINT)),
                            new slimeknights.tconstruct.mite.compat.emi.TinkerMoltenStack("clay", 144)),
                    Collections.emptyList(),
                    Collections.singletonList(EmiStack.of(new ItemStack(clay, 1))),
                    Collections.singletonList(Text.literal("燧燧燧燧燧石/木护甲部件置入浇铸台 + 144mB粘土液 → 一次性粘土铸模"))
            ));

            for (ArmoryMaterial mat : ArmoryMaterials.all()) {
                if (!ArmoryMaterials.isAvailable(mat.id)) continue;
                ItemStack rep = ArmoryMaterials.getRepresentativeItem(mat.id);
                if (mat.isCastableMetal()) {
                    int reqTier = CastTierSystem.getRequiredTierForFluid(mat.castFluid);
                    ItemStack reqCast = CastTierSystem.createTieredCast(cast, 0, reqTier);
                    List<EmiIngredient> ins = Collections.<EmiIngredient>singletonList(
                            new slimeknights.tconstruct.mite.compat.emi.TinkerMoltenStack(mat.castFluid, part.getMoltenMbCost()));
                    registry.addRecipe(new ConArmEmiRecipe(
                            catCasting,
                            "cast_part_" + pk + "_" + mat.key,
                            ins,
                            Collections.singletonList(EmiStack.of(reqCast)),
                            Collections.singletonList(EmiStack.of(new ItemStack(part, 1, mat.id))),
                            Arrays.asList(
                                    Text.literal("冶炼炉浇铸: " + mat.cnName + "液 " + part.getMoltenMbCost() + " mB (" + part.ingotCost + "锭)"),
                                    Text.literal("需 ≥ Lv." + reqTier + " 【" + CastTierSystem.getTierShortName(reqTier) + "级】或更高品质护甲铸模直接浇筑")
                            )
                    ));
                } else if (rep != null) {
                    registry.addRecipe(new ConArmEmiRecipe(
                            catAssembly,
                            "partbuild_" + pk + "_" + mat.key,
                            Collections.singletonList(EmiStack.of(new ItemStack(rep.getItem(), part.ingotCost, rep.getItemSubtype()))),
                            Collections.singletonList(EmiStack.of(new ItemStack(pat, 1))),
                            Collections.singletonList(EmiStack.of(new ItemStack(part, 1, mat.id))),
                            Collections.singletonList(Text.literal("在匠魂部件加工台或盔甲组装台制作（不消耗模板）"))
                    ));
                }
            }
        }

        // 3. Register All 28 Modifiers & Traveler's Accessories into EMI!
        registerModifierEmiCatalog(registry, catModifiers, forgeStack);
    }

    private static void registerModifierEmiCatalog(EmiRegistry reg, EmiRecipeCategory cat, EmiStack forge) {
        addModEntry(reg, cat, forge, "diamond_armor", 0, Arrays.asList(new ItemStack(Item.diamond)));
        addModEntry(reg, cat, forge, "emerald_armor", 0, Arrays.asList(new ItemStack(Item.emerald)));
        addModEntry(reg, cat, forge, "reinforced_armor", 1, Arrays.asList(new ItemStack(Block.obsidian), new ItemStack(Item.ingotGold)));
        addModEntry(reg, cat, forge, "resistant_armor", 1, Arrays.asList(new ItemStack(ConArmContent.resistMat)));
        addModEntry(reg, cat, forge, "fire_resistant_armor", 1, Arrays.asList(new ItemStack(ConArmContent.resistMatFire)));
        addModEntry(reg, cat, forge, "blast_resistant_armor", 1, Arrays.asList(new ItemStack(ConArmContent.resistMatBlast)));
        addModEntry(reg, cat, forge, "projectile_resistant_armor", 1, Arrays.asList(new ItemStack(ConArmContent.resistMatProj)));
        addModEntry(reg, cat, forge, "polished_armor", 1, Arrays.asList(new ItemStack(ConArmContent.polishingKit, 1, ArmoryMaterials.STEEL), new ItemStack(Block.sand)));
        addModEntry(reg, cat, forge, "mending_armor", 1, Arrays.asList(new ItemStack(Block.cobblestoneMossy)));
        addModEntry(reg, cat, forge, "soulbound_armor", 1, Arrays.asList(new ItemStack(Item.netherStar)));
        addModEntry(reg, cat, forge, "concealed_armor", 1, Arrays.asList(new ItemStack(ConArmContent.invisibleInk)));
        addModEntry(reg, cat, forge, "amphibious_armor", 0, Arrays.asList(new ItemStack(Block.glass), new ItemStack(Block.waterlily)));
        addModEntry(reg, cat, forge, "glowing_armor", 3, Arrays.asList(new ItemStack(Item.glowstone), new ItemStack(Item.eyeOfEnder)));
        addModEntry(reg, cat, forge, "frostwalker_armor", 3, Arrays.asList(new ItemStack(ConArmContent.frostySoles)));
        addModEntry(reg, cat, forge, "high_stride_armor", 3, Arrays.asList(new ItemStack(Block.pistonBase)));
        addModEntry(reg, cat, forge, "speedy_armor", 2, Arrays.asList(new ItemStack(Block.blockRedstone)));
        addModEntry(reg, cat, forge, "powerful_armor", 1, Arrays.asList(new ItemStack(ConArmContent.gauntletAttack)));
        addModEntry(reg, cat, forge, "dexterous_armor", 1, Arrays.asList(new ItemStack(ConArmContent.gauntletSpeed)));
        addModEntry(reg, cat, forge, "telekinetic_armor", 1, Arrays.asList(new ItemStack(ConArmContent.gauntletReach)));
        addModEntry(reg, cat, forge, "parasitic_armor", 1, Arrays.asList(new ItemStack(Item.bone), new ItemStack(Item.ghastTear)));
        addModEntry(reg, cat, forge, "shulkerweight_armor", 3, Arrays.asList(new ItemStack(Item.enderPearl), new ItemStack(Item.feather)));
        addModEntry(reg, cat, forge, "sticky_armor", 1, Arrays.asList(new ItemStack(Block.web)));
        addModEntry(reg, cat, forge, "extratrait_armor", 1, Arrays.asList(new ItemStack(Item.appleGold), new ItemStack(ConArmContent.chestCore, 1, ArmoryMaterials.NICKEL)));
        addModEntry(reg, cat, forge, "travel_goggles_armor", 0, Arrays.asList(new ItemStack(ConArmContent.travelGoggles)));
        addModEntry(reg, cat, forge, "night_vision_armor", 0, Arrays.asList(new ItemStack(ConArmContent.travelNight)));
        addModEntry(reg, cat, forge, "soul_sight_armor", 0, Arrays.asList(new ItemStack(ConArmContent.travelSoul)));
        addModEntry(reg, cat, forge, "travel_sack_armor", 1, Arrays.asList(new ItemStack(ConArmContent.travelSack)));
        addModEntry(reg, cat, forge, "travel_sneak_armor", 1, Arrays.asList(new ItemStack(ConArmContent.travelSneak)));
        addModEntry(reg, cat, forge, "travel_slowfall_armor", 1, Arrays.asList(new ItemStack(ConArmContent.travelSlowfall)));
        addModEntry(reg, cat, forge, "travel_belt_armor", 2, Arrays.asList(new ItemStack(ConArmContent.travelBelt)));
        addModEntry(reg, cat, forge, "potion_belt_armor", 2, Arrays.asList(new ItemStack(ConArmContent.travelPotion)));
    }

    private static void addModEntry(EmiRegistry reg, EmiRecipeCategory cat, EmiStack forge,
                                    String modId, int demoSlot, List<ItemStack> reagents) {
        ArmorModifiers.ModifierDef def = ArmorModifiers.get(modId);
        if (def == null) return;
        ItemTinkersArmor armorItem = ConArmContent.getArmorBySlot(demoSlot);
        ItemStack baseArmor = ArmorBuilder.buildArmor(armorItem, demoSlot, ArmoryMaterials.IRON, ArmoryMaterials.IRON, ArmoryMaterials.IRON);
        ItemStack[] modIn = new ItemStack[3];
        for (int i = 0; i < Math.min(3, reagents.size()); i++) modIn[i] = reagents.get(i).copy();
        ItemStack outArmor = ArmorModifiers.tryApplyModifier(baseArmor, modIn, new int[3]);
        if (outArmor == null) outArmor = baseArmor;

        List<EmiIngredient> emiIn = new ArrayList<>();
        emiIn.add(EmiStack.of(baseArmor));
        for (ItemStack r : reagents) emiIn.add(EmiStack.of(r));

        reg.addRecipe(new ConArmEmiRecipe(
                cat,
                "mod_" + modId,
                emiIn,
                Collections.singletonList(forge),
                Collections.singletonList(EmiStack.of(outArmor)),
                Arrays.asList(
                        Text.literal(def.cnName + " (上限 Lv." + def.maxLevel + ")"),
                        Text.literal(def.cnDesc)
                )
        ));
    }
}
