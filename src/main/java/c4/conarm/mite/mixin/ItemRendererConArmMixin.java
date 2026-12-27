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
package c4.conarm.mite.mixin;

import c4.conarm.mite.common.IMultiLayerTinkerItem;
import net.minecraft.EntityLivingBase;
import net.minecraft.Icon;
import net.minecraft.ItemRenderer;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.Tessellator;
import net.minecraft.TextureMap;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererConArmMixin {
    @Shadow private Minecraft mc;

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void conarm$renderHeldMultiLayer3D(EntityLivingBase entity, ItemStack stack, int pass, CallbackInfo ci) {
        if (stack == null || !(stack.getItem() instanceof IMultiLayerTinkerItem)) return;
        if (pass > 0) {
            ci.cancel();
            return;
        }
        IMultiLayerTinkerItem multi = (IMultiLayerTinkerItem) stack.getItem();
        int layers = multi.getLayerCount(stack);
        if (layers <= 0 || this.mc == null || this.mc.getTextureManager() == null) return;

        GL11.glPushMatrix();
        this.mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
        Tessellator tess = Tessellator.instance;
        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);

        GL11.glEnable(32826);
        GL11.glTranslatef(0.0f, -0.3f, 0.0f);
        GL11.glScalef(1.5f, 1.5f, 1.5f);
        GL11.glRotatef(50.0f, 0.0f, 1.0f, 0.0f);
        GL11.glRotatef(335.0f, 0.0f, 0.0f, 1.0f);
        GL11.glTranslatef(-0.9375f, -0.0625f, 0.0f);

        for (int i = 0; i < layers; i++) {
            Icon ic = multi.getLayerIcon(stack, i);
            if (ic == null) continue;
            int rgb = multi.getLayerColor(stack, i);
            GL11.glColor4f(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f, 1.0f);
            ItemRenderer.renderItemIn2D(tess, ic.getMaxU(), ic.getMinV(), ic.getMinU(), ic.getMaxV(),
                    ic.getIconWidth(), ic.getIconHeight(), 0.0625f);

            Icon spec = multi.getSpecularIcon(stack, i);
            if (spec != null) {
                int srgb = multi.getSpecularColor(stack, i);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
                GL11.glColor4f(((srgb >> 16) & 255) / 255.0f, ((srgb >> 8) & 255) / 255.0f, (srgb & 255) / 255.0f, 1.0f);
                ItemRenderer.renderItemIn2D(tess, spec.getMaxU(), spec.getMinV(), spec.getMinU(), spec.getMaxV(),
                        spec.getIconWidth(), spec.getIconHeight(), 0.0628f);
                if (!wasBlend) GL11.glDisable(GL11.GL_BLEND);
            }
        }

        if (wasBlend) GL11.glEnable(GL11.GL_BLEND);
        else GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
        ci.cancel();
    }
}
