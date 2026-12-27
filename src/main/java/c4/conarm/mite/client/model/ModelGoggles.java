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

import net.minecraft.ModelBase;
import net.minecraft.ModelRenderer;

public class ModelGoggles extends ModelBase {
    public final ModelRenderer goggles;

    public ModelGoggles() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.goggles = new ModelRenderer(this, 0, 0);
        this.goggles.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.goggles.addBox(-5.0f, -5.5f, -5.4f, 10, 4, 10, 0.7f);
    }

    public void renderHeadAttached(ModelRenderer bipedHead, float scale) {
        this.goggles.rotateAngleX = bipedHead.rotateAngleX;
        this.goggles.rotateAngleY = bipedHead.rotateAngleY;
        this.goggles.rotateAngleZ = bipedHead.rotateAngleZ;
        this.goggles.render(scale);
    }
}
