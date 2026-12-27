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
package c4.conarm.mite.client.model;

import c4.conarm.mite.common.ItemTinkersArmor;
import c4.conarm.mite.lib.ArmorBuilder;
import c4.conarm.mite.lib.ArmorModifiers;
import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.EntityLivingBase;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.ModelBiped;
import net.minecraft.NBTTagCompound;
import net.minecraft.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public final class ConArmArmorRenderHelper {
    private static final Map<String, ResourceLocation> TEX_CACHE = new HashMap<>();
    private static final ResourceLocation TEX_GOGGLES = new ResourceLocation("conarm", "textures/models/accessories/travel_goggles.png");
    private static final ResourceLocation TEX_CLOAK = new ResourceLocation("conarm", "textures/models/accessories/travel_cloak.png");
    private static final ResourceLocation TEX_SACK = new ResourceLocation("conarm", "textures/models/accessories/travel_sack.png");
    private static final ResourceLocation TEX_BELT = new ResourceLocation("conarm", "textures/models/accessories/travel_belt.png");

    private static final ModelBiped POSE_BIPED = new ModelBiped(0.0f);
    private static final ModelConstructsArmor[] SLOT_MODELS = new ModelConstructsArmor[]{
            new ModelConstructsArmor(0),
            new ModelConstructsArmor(1),
            new ModelConstructsArmor(2),
            new ModelConstructsArmor(3)
    };
    private static final ModelGoggles MODEL_GOGGLES = new ModelGoggles();
    private static final ModelCloak MODEL_CLOAK = new ModelCloak();
    private static final ModelKnapsack MODEL_KNAPSACK = new ModelKnapsack();
    private static final ModelBelt MODEL_BELT = new ModelBelt();

    private ConArmArmorRenderHelper() {}

    private static ResourceLocation res(String path) {
        ResourceLocation rl = TEX_CACHE.get(path);
        if (rl == null) {
            rl = new ResourceLocation("conarm", path);
            TEX_CACHE.put(path, rl);
        }
        return rl;
    }

    public static boolean shouldSkipArmorRender(ItemStack stack, EntityLivingBase entity) {
        if (stack == null || !(stack.getItem() instanceof ItemTinkersArmor)) return false;
        if (ArmorBuilder.getModifierLevel(stack, "concealed_armor") > 0) return true;
        return entity != null && entity.isInvisible();
    }

    public static void renderEquippedConArmLayers(EntityLivingBase entity, ModelBiped baseBiped, float partialTicks) {
        if (entity == null || baseBiped == null || entity.isInvisible()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getTextureManager() == null) return;

        float limbSwing = entity.limbSwing - entity.limbSwingAmount * (1.0f - partialTicks);
        float limbAmt = entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks;
        if (entity.isChild()) limbSwing *= 3.0f;
        if (limbAmt > 1.0f) limbAmt = 1.0f;
        float yawOffset = entity.prevRenderYawOffset + (entity.renderYawOffset - entity.prevRenderYawOffset) * partialTicks;
        float headYaw = (entity.prevRotationYawHead + (entity.rotationYawHead - entity.prevRotationYawHead) * partialTicks) - yawOffset;
        float headPitch = entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks;
        float ageTicks = entity.ticksExisted + partialTicks;
        float scale = 0.0625f;

        // Pose our reference biped identically to RendererLivingEntity so every limb angle & sneak offset matches 100%!
        POSE_BIPED.onGround = baseBiped.onGround;
        POSE_BIPED.isRiding = baseBiped.isRiding;
        POSE_BIPED.isChild = baseBiped.isChild;
        POSE_BIPED.heldItemLeft = baseBiped.heldItemLeft;
        POSE_BIPED.heldItemRight = baseBiped.heldItemRight;
        POSE_BIPED.isSneak = entity.isSneaking();
        POSE_BIPED.aimedBow = baseBiped.aimedBow;
        POSE_BIPED.setLivingAnimations(entity, limbSwing, limbAmt, partialTicks);
        POSE_BIPED.setRotationAngles(limbSwing, limbAmt, ageTicks, headYaw, headPitch, scale, entity);

        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean wasAlpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_ALPHA_TEST);

        for (int armorType = 0; armorType < 4; armorType++) {
            ItemStack stack = entity.getCurrentItemOrArmor(4 - armorType);
            if (stack == null || !(stack.getItem() instanceof ItemTinkersArmor)) continue;
            if (shouldSkipArmorRender(stack, entity)) continue;

            ModelConstructsArmor model = SLOT_MODELS[armorType];
            model.syncFromBiped(POSE_BIPED, entity.isSneaking(), POSE_BIPED.isChild);

            ArmoryMaterial core = ArmoryMaterials.get(ArmorBuilder.getCoreMaterial(stack));
            ArmoryMaterial plate = ArmoryMaterials.get(ArmorBuilder.getPlateMaterial(stack));
            ArmoryMaterial trim = ArmoryMaterials.get(ArmorBuilder.getTrimMaterial(stack));
            boolean broken = ArmorBuilder.isBroken(stack);

            // Pass 1: Core (64x64)
            String coreTex = "textures/models/armor/" + (broken ? "broken_armor_core" : "armor_core") + core.texVariant + ".png";
            bindAndRenderTinted(mc, model, entity, scale, res(coreTex),
                    ("_cactus".equals(core.texVariant) || "_paper".equals(core.texVariant)) ? 0xFFFFFF : core.color);

            // Pass 2: Trim (64x64)
            String trimTex = "textures/models/armor/armor_trim" + trim.texVariant + ".png";
            bindAndRenderTinted(mc, model, entity, scale, res(trimTex),
                    ("_cactus".equals(trim.texVariant) || "_paper".equals(trim.texVariant)) ? 0xFFFFFF : trim.color);

            // Pass 3: Plates (64x64)
            String plateTex = "textures/models/armor/armor_plates" + plate.texVariant + ".png";
            bindAndRenderTinted(mc, model, entity, scale, res(plateTex),
                    ("_cactus".equals(plate.texVariant) || "_paper".equals(plate.texVariant)) ? 0xFFFFFF : plate.color);

            // Pass 4+: Active 64x64 3D Modifier Overlays
            NBTTagCompound d = ArmorBuilder.getData(stack);
            if (d != null && d.hasKey("Modifiers")) {
                NBTTagCompound mods = d.getCompoundTag("Modifiers");
                for (ArmorModifiers.ModifierDef def : ArmorModifiers.all()) {
                    if (def.hasModelOverlay && def.overlayKey != null && mods.getInteger(def.id) > 0) {
                        ResourceLocation modRl = res("textures/models/modifiers/" + def.overlayKey + ".png");
                        bindAndRenderTinted(mc, model, entity, scale, modRl, 0xFFFFFF);
                    }
                }

                // Pass 5: 3D Traveler's Accessories
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                if (armorType == 0 && (mods.getInteger("travel_goggles_armor") > 0
                        || mods.getInteger("night_vision_armor") > 0
                        || mods.getInteger("soul_sight_armor") > 0)) {
                    mc.getTextureManager().bindTexture(TEX_GOGGLES);
                    MODEL_GOGGLES.renderHeadAttached(POSE_BIPED.bipedHead, scale);
                }
                if (armorType == 1) {
                    if (mods.getInteger("travel_sack_armor") > 0) {
                        mc.getTextureManager().bindTexture(TEX_SACK);
                        MODEL_KNAPSACK.renderOnBody(entity, scale);
                    }
                    if (mods.getInteger("travel_sneak_armor") > 0 || mods.getInteger("travel_slowfall_armor") > 0) {
                        mc.getTextureManager().bindTexture(TEX_CLOAK);
                        MODEL_CLOAK.renderOnShoulders(entity, scale);
                    }
                }
                if (armorType == 2 && (mods.getInteger("travel_belt_armor") > 0 || mods.getInteger("potion_belt_armor") > 0)) {
                    mc.getTextureManager().bindTexture(TEX_BELT);
                    MODEL_BELT.renderOnWaist(entity, scale);
                }
            }
        }

        if (wasBlend) GL11.glEnable(GL11.GL_BLEND);
        else GL11.glDisable(GL11.GL_BLEND);
        if (!wasAlpha) GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private static void bindAndRenderTinted(Minecraft mc, ModelConstructsArmor model, EntityLivingBase entity,
                                            float scale, ResourceLocation tex, int rgb) {
        mc.getTextureManager().bindTexture(tex);
        float r = ((rgb >> 16) & 255) / 255.0f;
        float g = ((rgb >> 8) & 255) / 255.0f;
        float b = (rgb & 255) / 255.0f;
        GL11.glColor4f(r, g, b, 1.0f);
        model.renderSlot(entity, scale);
    }
}
