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
import net.minecraft.FontRenderer;
import net.minecraft.Icon;
import net.minecraft.ItemStack;
import net.minecraft.RenderItem;
import net.minecraft.TextureManager;
import net.minecraft.TextureMap;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public abstract class RenderItemConArmMixin {
    @Shadow public boolean renderWithColor;
    @Shadow public abstract void renderIcon(int x, int y, Icon icon, int width, int height);

    @Inject(method = "renderItemIntoGUI", at = @At("HEAD"), cancellable = true)
    private void conarm$renderMultiLayerTinkerItem(FontRenderer font, TextureManager texMgr, ItemStack stack, int x, int y, CallbackInfo ci) {
        if (stack == null || !(stack.getItem() instanceof IMultiLayerTinkerItem)) return;
        IMultiLayerTinkerItem multi = (IMultiLayerTinkerItem) stack.getItem();
        int layers = multi.getLayerCount(stack);
        if (layers <= 0) return;

        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean wasAlpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.05f);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        texMgr.bindTexture(TextureMap.locationItemsTexture);

        for (int i = 0; i < layers; i++) {
            Icon ic = multi.getLayerIcon(stack, i);
            if (ic == null) continue;
            int rgb = multi.getLayerColor(stack, i);
            if (this.renderWithColor) {
                GL11.glColor4f(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f, 1.0f);
            }
            this.renderIcon(x, y, ic, 16, 16);

            Icon spec = multi.getSpecularIcon(stack, i);
            if (spec != null) {
                int srgb = multi.getSpecularColor(stack, i);
                if (this.renderWithColor) {
                    GL11.glColor4f(((srgb >> 16) & 255) / 255.0f, ((srgb >> 8) & 255) / 255.0f, (srgb & 255) / 255.0f, 1.0f);
                }
                this.renderIcon(x, y, spec, 16, 16);
            }
        }

        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1f);
        if (!wasAlpha) GL11.glDisable(GL11.GL_ALPHA_TEST);
        if (!wasBlend) GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_CULL_FACE);
        ci.cancel();
    }
}
