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
import net.minecraft.ModelBiped;
import net.minecraft.ModelRenderer;
import org.lwjgl.opengl.GL11;

public class ModelConstructsArmor extends ModelBase {
    public final int armorType; // 0=HEAD, 1=CHEST, 2=LEGS, 3=FEET

    // Anchors synced directly to the wearer's posed ModelBiped parts!
    public final ModelRenderer headAnchor;
    public final ModelRenderer chestAnchor;
    public final ModelRenderer armLeftAnchor;
    public final ModelRenderer armRightAnchor;
    public final ModelRenderer pantsAnchor;
    public final ModelRenderer legLeftAnchor;
    public final ModelRenderer legRightAnchor;
    public final ModelRenderer bootLeftAnchor;
    public final ModelRenderer bootRightAnchor;

    public ModelConstructsArmor(int armorType) {
        this.armorType = armorType;
        this.textureWidth = 64;
        this.textureHeight = 64;
        float s = 0.6f;

        // 1. HEAD (slot == 0): helmet + visor face
        this.headAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer helmet = new ModelRenderer(this, 32, 48);
        helmet.setRotationPoint(0.0f, 0.0f, 0.0f);
        helmet.addBox(-4.0f, -8.0f, -4.0f, 8, 8, 8, s + 0.4f);
        this.headAnchor.addChild(helmet);

        ModelRenderer face = new ModelRenderer(this, 3, 10);
        face.setRotationPoint(0.0f, 0.0f, -1.5f);
        face.addBox(-4.0f, -8.0f, -2.5f, 8, 8, 5, s + 0.7f);
        this.headAnchor.addChild(face);

        // 2. CHEST (slot == 1): chestTop + chestFront/Back + chestBottom + Left/Right Pauldrons & Gauntlets
        this.chestAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer chestTop = new ModelRenderer(this, 0, 23);
        chestTop.setRotationPoint(0.0f, 0.0f, 0.0f);
        chestTop.addBox(-5.0f, 0.0f, -3.0f, 10, 6, 6, s + 0.1f);
        this.chestAnchor.addChild(chestTop);

        ModelRenderer chestBack = new ModelRenderer(this, 50, 13);
        chestBack.setRotationPoint(0.0f, 6.1f, 2.3f);
        chestBack.addBox(-3.0f, 0.0f, -0.5f, 6, 3, 1, s + 0.1f);
        chestTop.addChild(chestBack);

        ModelRenderer chestFront = new ModelRenderer(this, 50, 13);
        chestFront.setRotationPoint(0.0f, 6.1f, -2.3f);
        chestFront.addBox(-3.0f, 0.0f, -0.5f, 6, 3, 1, s + 0.1f);
        chestTop.addChild(chestFront);

        ModelRenderer chestBottom = new ModelRenderer(this, 0, 55);
        chestBottom.setRotationPoint(0.0f, 5.0f, 0.0f);
        chestBottom.addBox(-4.0f, 0.0f, -2.0f, 8, 5, 4, s + 0.1f);
        chestTop.addChild(chestBottom);

        this.armLeftAnchor = new ModelRenderer(this, 0, 0);
        this.armLeftAnchor.setRotationPoint(5.0f, 2.0f, 0.0f);
        ModelRenderer shoulderLeft = new ModelRenderer(this, 44, 28);
        shoulderLeft.setRotationPoint(0.0f, -2.0f, 0.0f);
        shoulderLeft.addBox(-1.0f, -2.0f, -2.5f, 5, 4, 5, s + 0.2f);
        setRot(shoulderLeft, 0.0f, 0.0f, -0.17453292f);
        this.armLeftAnchor.addChild(shoulderLeft);

        ModelRenderer shoulderLeftEx = new ModelRenderer(this, 52, 20);
        shoulderLeftEx.setRotationPoint(2.6f, -1.5f, 0.0f);
        shoulderLeftEx.addBox(-1.0f, 0.0f, -2.0f, 2, 4, 4, s + 0.2f);
        setRot(shoulderLeftEx, 0.0f, 0.0f, -0.08726646f);
        this.armLeftAnchor.addChild(shoulderLeftEx);

        ModelRenderer gauntletLeft = new ModelRenderer(this, 36, 0);
        gauntletLeft.setRotationPoint(0.0f, 7.5f, 0.0f);
        gauntletLeft.addBox(-1.0f, -2.0f, -2.5f, 4, 5, 5, s + 0.2f);
        this.armLeftAnchor.addChild(gauntletLeft);

        this.armRightAnchor = new ModelRenderer(this, 0, 0);
        this.armRightAnchor.setRotationPoint(-5.0f, 2.0f, 0.0f);
        ModelRenderer shoulderRight = new ModelRenderer(this, 44, 28);
        shoulderRight.mirror = true;
        shoulderRight.setRotationPoint(0.0f, -2.0f, 0.0f);
        shoulderRight.addBox(-4.0f, -2.0f, -2.5f, 5, 4, 5, s + 0.2f);
        setRot(shoulderRight, 0.0f, 0.0f, 0.17453292f);
        this.armRightAnchor.addChild(shoulderRight);

        ModelRenderer shoulderRightEx = new ModelRenderer(this, 52, 20);
        shoulderRightEx.mirror = true;
        shoulderRightEx.setRotationPoint(-2.6f, -1.5f, 0.0f);
        shoulderRightEx.addBox(-1.0f, 0.0f, -2.0f, 2, 4, 4, s + 0.2f);
        setRot(shoulderRightEx, 0.0f, 0.0f, 0.08726646f);
        this.armRightAnchor.addChild(shoulderRightEx);

        ModelRenderer gauntletRight = new ModelRenderer(this, 36, 0);
        gauntletRight.mirror = true;
        gauntletRight.setRotationPoint(0.0f, 7.5f, 0.0f);
        gauntletRight.addBox(-3.0f, -2.0f, -2.5f, 4, 5, 5, s + 0.2f);
        this.armRightAnchor.addChild(gauntletRight);

        // 3. LEGS (slot == 2): belt + 4 articulated tasset skirts + Left/Right Greaves
        this.pantsAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer belt = new ModelRenderer(this, 0, 0);
        belt.setRotationPoint(0.0f, 9.5f, 0.0f);
        belt.addBox(-4.5f, 0.0f, -2.5f, 9, 2, 5, s - 0.2f);
        this.pantsAnchor.addChild(belt);

        ModelRenderer skirtFront = new ModelRenderer(this, 54, 7);
        skirtFront.setRotationPoint(0.0f, 11.5f, -2.5f);
        skirtFront.addBox(-2.0f, 0.0f, -0.5f, 4, 5, 1, s);
        setRot(skirtFront, -0.08726646f, 0.0f, 0.0f);
        this.pantsAnchor.addChild(skirtFront);

        ModelRenderer skirtBack = new ModelRenderer(this, 54, 0);
        skirtBack.setRotationPoint(0.0f, 11.5f, 2.5f);
        skirtBack.addBox(-2.0f, 0.0f, -0.5f, 4, 6, 1, s);
        setRot(skirtBack, 0.08726646f, 0.0f, 0.0f);
        this.pantsAnchor.addChild(skirtBack);

        ModelRenderer skirtLeft = new ModelRenderer(this, 36, 10);
        skirtLeft.setRotationPoint(4.5f, 11.5f, 0.0f);
        skirtLeft.addBox(-1.5f, 0.0f, -2.5f, 2, 6, 5, s);
        setRot(skirtLeft, 0.0f, 0.0f, -0.20943952f);
        this.pantsAnchor.addChild(skirtLeft);

        ModelRenderer skirtRight = new ModelRenderer(this, 36, 10);
        skirtRight.mirror = true;
        skirtRight.setRotationPoint(-4.5f, 11.5f, 0.0f);
        skirtRight.addBox(-0.5f, 0.0f, -2.5f, 2, 6, 5, s);
        setRot(skirtRight, 0.0f, 0.0f, 0.20943952f);
        this.pantsAnchor.addChild(skirtRight);

        this.legLeftAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer legLeft = new ModelRenderer(this, 0, 40);
        legLeft.setRotationPoint(1.9f, 0.0f, 0.0f);
        legLeft.addBox(-2.0f, 0.0f, -2.0f, 4, 9, 4, s + 0.1f);
        this.legLeftAnchor.addChild(legLeft);

        this.legRightAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer legRight = new ModelRenderer(this, 0, 40);
        legRight.mirror = true;
        legRight.setRotationPoint(-1.9f, 0.0f, 0.0f);
        legRight.addBox(-2.0f, 0.0f, -2.0f, 4, 9, 4, s + 0.1f);
        this.legRightAnchor.addChild(legRight);

        // 4. FEET (slot == 3): Left/Right Boots + Armored Front Shin Plates
        this.bootLeftAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer bootLeft = new ModelRenderer(this, 16, 43);
        bootLeft.setRotationPoint(1.9f, 6.0f, 0.0f);
        bootLeft.addBox(-2.0f, 0.0f, -2.0f, 4, 6, 4, s + 0.4f);
        this.bootLeftAnchor.addChild(bootLeft);

        ModelRenderer bootPlateLeft = new ModelRenderer(this, 38, 21);
        bootPlateLeft.setRotationPoint(2.0f, 5.1f, -2.0f);
        bootPlateLeft.addBox(-2.5f, 0.0f, -1.0f, 5, 5, 2, s);
        this.bootLeftAnchor.addChild(bootPlateLeft);

        this.bootRightAnchor = new ModelRenderer(this, 0, 0);
        ModelRenderer bootRight = new ModelRenderer(this, 16, 43);
        bootRight.mirror = true;
        bootRight.setRotationPoint(-1.9f, 6.0f, 0.0f);
        bootRight.addBox(-2.0f, 0.0f, -2.0f, 4, 6, 4, s + 0.4f);
        this.bootRightAnchor.addChild(bootRight);

        ModelRenderer bootPlateRight = new ModelRenderer(this, 38, 21);
        bootPlateRight.mirror = true;
        bootPlateRight.setRotationPoint(-2.0f, 5.1f, -2.0f);
        bootPlateRight.addBox(-2.5f, 0.0f, -1.0f, 5, 5, 2, s);
        this.bootRightAnchor.addChild(bootPlateRight);
    }

    private static void setRot(ModelRenderer m, float rx, float ry, float rz) {
        m.rotateAngleX = rx;
        m.rotateAngleY = ry;
        m.rotateAngleZ = rz;
    }

    private static void copyFullPose(ModelRenderer src, ModelRenderer dst) {
        dst.rotationPointX = src.rotationPointX;
        dst.rotationPointY = src.rotationPointY;
        dst.rotationPointZ = src.rotationPointZ;
        dst.rotateAngleX = src.rotateAngleX;
        dst.rotateAngleY = src.rotateAngleY;
        dst.rotateAngleZ = src.rotateAngleZ;
    }

    /**
     * In C4's ModelConstructsArmor, leg/boot child boxes already carry the +/-1.9f X offset,
     * while the legAnchor pivot stays at X=0 and inherits Y/Z pivot (12.0f normal, 9.0f,Z=4.0f sneaking) + swing angles!
     */
    private static void copyLegPoseKeepZeroX(ModelRenderer srcLeg, ModelRenderer dstAnchor) {
        dstAnchor.rotationPointX = 0.0f;
        dstAnchor.rotationPointY = srcLeg.rotationPointY;
        dstAnchor.rotationPointZ = srcLeg.rotationPointZ;
        dstAnchor.rotateAngleX = srcLeg.rotateAngleX;
        dstAnchor.rotateAngleY = srcLeg.rotateAngleY;
        dstAnchor.rotateAngleZ = srcLeg.rotateAngleZ;
    }

    public void syncFromBiped(ModelBiped biped, boolean sneaking, boolean child) {
        this.isChild = child;
        copyFullPose(biped.bipedHead, this.headAnchor);
        copyFullPose(biped.bipedBody, this.chestAnchor);
        copyFullPose(biped.bipedLeftArm, this.armLeftAnchor);
        copyFullPose(biped.bipedRightArm, this.armRightAnchor);
        copyFullPose(biped.bipedBody, this.pantsAnchor);
        copyLegPoseKeepZeroX(biped.bipedLeftLeg, this.legLeftAnchor);
        copyLegPoseKeepZeroX(biped.bipedRightLeg, this.legRightAnchor);
        copyLegPoseKeepZeroX(biped.bipedLeftLeg, this.bootLeftAnchor);
        copyLegPoseKeepZeroX(biped.bipedRightLeg, this.bootRightAnchor);
    }

    public void renderSlot(Entity entity, float scale) {
        if (this.isChild) {
            GL11.glPushMatrix();
            if (this.armorType == 0) {
                GL11.glScalef(0.75f, 0.75f, 0.75f);
                GL11.glTranslatef(0.0f, 16.0f * scale, 0.0f);
                this.headAnchor.render(scale);
            } else {
                GL11.glScalef(0.5f, 0.5f, 0.5f);
                GL11.glTranslatef(0.0f, 24.0f * scale, 0.0f);
                renderAdultBoxes(scale);
            }
            GL11.glPopMatrix();
        } else {
            renderAdultBoxes(scale);
        }
    }

    private void renderAdultBoxes(float scale) {
        switch (this.armorType) {
            case 0:
                this.headAnchor.render(scale);
                break;
            case 1:
                this.chestAnchor.render(scale);
                this.armLeftAnchor.render(scale);
                this.armRightAnchor.render(scale);
                break;
            case 2:
                this.pantsAnchor.render(scale);
                this.legLeftAnchor.render(scale);
                this.legRightAnchor.render(scale);
                break;
            case 3:
                this.bootLeftAnchor.render(scale);
                this.bootRightAnchor.render(scale);
                break;
        }
    }
}
