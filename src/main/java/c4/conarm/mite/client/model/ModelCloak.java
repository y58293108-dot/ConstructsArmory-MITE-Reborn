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

import net.minecraft.Entity;
import net.minecraft.ModelBase;
import net.minecraft.ModelRenderer;
import org.lwjgl.opengl.GL11;

public class ModelCloak extends ModelBase {
    public final ModelRenderer anchor;
    public final ModelRenderer hood;
    public final ModelRenderer right;
    public final ModelRenderer left;

    public ModelCloak() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.anchor = new ModelRenderer(this, 0, 0);

        this.hood = new ModelRenderer(this, 0, 22);
        this.hood.setRotationPoint(0.0f, 0.0f, 0.0f);
        this.hood.addBox(-5.0f, -3.5f, -3.0f, 10, 5, 13, 0.45f);
        this.hood.rotateAngleX = 0.13962634f;

        this.right = new ModelRenderer(this, 0, 0);
        this.right.mirror = true;
        this.right.setRotationPoint(5.0f, 0.0f, 0.0f);
        this.right.addBox(-5.0f, -3.5f, -4.0f, 10, 12, 10, 0.45f);
        this.right.rotateAngleY = -0.13962634f;
        this.right.rotateAngleZ = -0.06981317f;

        this.left = new ModelRenderer(this, 0, 40);
        this.left.setRotationPoint(-5.0f, 0.0f, 0.0f);
        this.left.addBox(-5.0f, -3.5f, -4.0f, 10, 7, 10, 0.45f);
        this.left.rotateAngleY = 0.13962634f;
        this.left.rotateAngleZ = 0.06981317f;

        this.anchor.addChild(this.hood);
        this.anchor.addChild(this.right);
        this.anchor.addChild(this.left);
    }

    public void renderOnShoulders(Entity entity, float scale) {
        GL11.glPushMatrix();
        if (entity != null && entity.isSneaking()) {
            GL11.glTranslatef(0.0f, 0.2f, 0.0f);
            this.anchor.rotateAngleX = 0.5f;
        } else {
            this.anchor.rotateAngleX = 0.0f;
        }
        this.anchor.render(scale);
        GL11.glPopMatrix();
    }
}
