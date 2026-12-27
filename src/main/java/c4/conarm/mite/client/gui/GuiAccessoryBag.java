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
package c4.conarm.mite.client.gui;

import c4.conarm.mite.common.ContainerAccessoryBag;
import net.minecraft.GuiContainer;
import net.minecraft.ResourceLocation;
import net.minecraft.Slot;
import org.lwjgl.opengl.GL11;

public class GuiAccessoryBag extends GuiContainer {
    private static final ResourceLocation TEX_POTION_BELT = new ResourceLocation("conarm", "textures/gui/potionbelt.png");
    private final ContainerAccessoryBag bagContainer;

    public GuiAccessoryBag(ContainerAccessoryBag container) {
        super(container);
        this.bagContainer = container;
        this.xSize = 176;
        this.ySize = container.isPotionBelt ? 133 : 166;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;
        if (this.bagContainer.isPotionBelt) {
            this.mc.getTextureManager().bindTexture(TEX_POTION_BELT);
            this.drawTexturedModalRect(gx, gy, 0, 0, this.xSize, this.ySize);
        } else {
            GuiArmorWorktable.drawPanel(gx, gy, this.xSize, this.ySize, 0xFFC6C6C6, 0xFFFFFFFF, 0xFF555555);
            for (int i = 0; i < this.inventorySlots.inventorySlots.size(); i++) {
                Slot sl = (Slot) this.inventorySlots.inventorySlots.get(i);
                GuiArmorWorktable.drawSlotBox(gx + sl.xDisplayPosition - 1, gy + sl.yDisplayPosition - 1, 18, 18, 0xFF8B8B8B);
            }
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = this.bagContainer.isPotionBelt ? "旅行者酿造药水腰带" : "旅行者随身行囊 (27格)";
        this.fontRenderer.drawString(title, 8, 6, 0x404040);
        this.fontRenderer.drawString("背包", 8, this.bagContainer.isPotionBelt ? 39 : 73, 0x404040);
    }
}
