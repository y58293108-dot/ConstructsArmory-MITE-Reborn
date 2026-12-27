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

public class ModelBelt extends ModelBase {
    public final ModelRenderer anchor;
    public final ModelRenderer belt;
    public final ModelRenderer buckle;

    public ModelBelt() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.anchor = new ModelRenderer(this, 0, 0);
        this.belt = new ModelRenderer(this, 0, 0);
        this.belt.setRotationPoint(0.0f, 9.5f, 0.0f);
        this.belt.addBox(-4.5f, 0.0f, -2.5f, 9, 2, 5, 0.7f);

        this.buckle = new ModelRenderer(this, 0, 7);
        this.buckle.setRotationPoint(0.0f, 9.5f, 0.0f);
        this.buckle.addBox(-2.0f, -1.0f, -3.3f, 4, 4, 1, 0.4f);

        this.anchor.addChild(this.belt);
        this.anchor.addChild(this.buckle);
    }

    public void renderOnWaist(Entity entity, float scale) {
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
