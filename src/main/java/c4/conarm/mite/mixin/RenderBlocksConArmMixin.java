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

import c4.conarm.mite.common.BlockArmorWorktable;
import net.minecraft.Block;
import net.minecraft.RenderBlocks;
import net.minecraft.Tessellator;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBlocks.class)
public abstract class RenderBlocksConArmMixin {
    @Inject(method = "renderBlockByRenderType", at = @At("HEAD"), cancellable = true)
    private void conarm$renderWorldArmorTable(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!(block instanceof BlockArmorWorktable)) return;
        RenderBlocks rb = (RenderBlocks) (Object) this;
        rb.setRenderBounds(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
        rb.renderStandardBlock(block, x, y, z);
        rb.setRenderBounds(0.0, 0.0, 0.0, 0.25, 0.75, 0.25);
        rb.renderStandardBlock(block, x, y, z);
        rb.setRenderBounds(0.75, 0.0, 0.0, 1.0, 0.75, 0.25);
        rb.renderStandardBlock(block, x, y, z);
        rb.setRenderBounds(0.0, 0.0, 0.75, 0.25, 0.75, 1.0);
        rb.renderStandardBlock(block, x, y, z);
        rb.setRenderBounds(0.75, 0.0, 0.75, 1.0, 0.75, 1.0);
        rb.renderStandardBlock(block, x, y, z);
        rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        cir.setReturnValue(Boolean.TRUE);
    }

    @Inject(method = "renderBlockAsItem", at = @At("HEAD"), cancellable = true)
    private void conarm$renderItemArmorTable(Block block, int meta, float brightness, CallbackInfo ci) {
        if (!(block instanceof BlockArmorWorktable)) return;
        RenderBlocks rb = (RenderBlocks) (Object) this;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5f, -0.5f, -0.5f);
        drawItemBox(rb, block, meta, 0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
        drawItemBox(rb, block, meta, 0.0, 0.0, 0.0, 0.25, 0.75, 0.25);
        drawItemBox(rb, block, meta, 0.75, 0.0, 0.0, 1.0, 0.75, 0.25);
        drawItemBox(rb, block, meta, 0.0, 0.0, 0.75, 0.25, 0.75, 1.0);
        drawItemBox(rb, block, meta, 0.75, 0.0, 0.75, 1.0, 0.75, 1.0);
        GL11.glPopMatrix();
        rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        ci.cancel();
    }

    private static void drawItemBox(RenderBlocks rb, Block b, int meta,
                                    double x0, double y0, double z0, double x1, double y1, double z1) {
        rb.setRenderBounds(x0, y0, z0, x1, y1, z1);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads(); t.setNormal(0.0f, -1.0f, 0.0f); rb.renderFaceYNeg(b, 0.0, 0.0, 0.0, b.getIcon(0, meta)); t.draw();
        t.startDrawingQuads(); t.setNormal(0.0f, 1.0f, 0.0f);  rb.renderFaceYPos(b, 0.0, 0.0, 0.0, b.getIcon(1, meta)); t.draw();
        t.startDrawingQuads(); t.setNormal(0.0f, 0.0f, -1.0f); rb.renderFaceZNeg(b, 0.0, 0.0, 0.0, b.getIcon(2, meta)); t.draw();
        t.startDrawingQuads(); t.setNormal(0.0f, 0.0f, 1.0f);  rb.renderFaceZPos(b, 0.0, 0.0, 0.0, b.getIcon(3, meta)); t.draw();
        t.startDrawingQuads(); t.setNormal(-1.0f, 0.0f, 0.0f); rb.renderFaceXNeg(b, 0.0, 0.0, 0.0, b.getIcon(4, meta)); t.draw();
        t.startDrawingQuads(); t.setNormal(1.0f, 0.0f, 0.0f);  rb.renderFaceXPos(b, 0.0, 0.0, 0.0, b.getIcon(5, meta)); t.draw();
    }
}
