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

import c4.conarm.mite.common.ConArmNetwork;
import c4.conarm.mite.common.ContainerArmorWorktable;
import c4.conarm.mite.common.ItemTinkersArmor;
import c4.conarm.mite.lib.ArmorBuilder;
import c4.conarm.mite.lib.ArmorTraits;
import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.GuiButton;
import net.minecraft.GuiContainer;
import net.minecraft.GuiInventory;
import net.minecraft.GuiTextField;
import net.minecraft.ItemStack;
import net.minecraft.EnumParticle;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class GuiArmorWorktable extends GuiContainer {
    private final ContainerArmorWorktable workContainer;
    private GuiTextField renameBox;

    public GuiArmorWorktable(ContainerArmorWorktable container) {
        super(container);
        this.workContainer = container;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;
        this.renameBox = new GuiTextField(this.fontRenderer, gx + 76, gy + 6, 68, 12);
        this.renameBox.setMaxStringLength(32);
        this.renameBox.setTextColor(0xFFFFFF);
        this.renameBox.setText(this.workContainer.tile.armorRename == null ? "" : this.workContainer.tile.armorRename);
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(1, gx + 147, gy + 4, 24, 14, "手册"));
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void actionPerformed(GuiButton btn) {
        if (btn.id == 1) {
            this.mc.displayGuiScreen(new GuiArmoryBook(this));
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        super.mouseClicked(mx, my, button);
        if (this.renameBox != null) {
            this.renameBox.mouseClicked(mx, my, button);
        }
    }

    @Override
    protected void keyTyped(char ch, int key) {
        if (this.renameBox != null && this.renameBox.textboxKeyTyped(ch, key)) {
            String txt = this.renameBox.getText();
            this.workContainer.setRenameText(txt);
            if (this.mc.thePlayer != null && this.mc.thePlayer.sendQueue != null) {
                this.mc.thePlayer.sendQueue.addToSendQueue(ConArmNetwork.makeRenamePacket(txt));
            }
            return;
        }
        super.keyTyped(ch, key);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;

        // Clean Tinkers' Slate-Wood Workshop Panel + Side 3D Armor Preview & Stat Panel
        drawPanel(gx, gy, this.xSize, this.ySize, 0xFFC6C6C6, 0xFFFFFFFF, 0xFF555555);
        // Left 3D Player Armor Preview Wing
        int px = gx - 68;
        if (px >= 2) {
            drawPanel(px, gy, 66, 98, 0xFF2B2E36, 0xFF505666, 0xFF15171C);
            drawRect(px + 5, gy + 16, px + 61, gy + 92, 0xFF14161A);
            this.fontRenderer.drawString("3D 预览", px + 14, gy + 5, 0xFFE6C875);
            if (this.mc.thePlayer != null) {
                // Temporarily preview crafted/modified armor on the player's 3D render!
                ItemStack preview = this.workContainer.outputInv.getStackInSlot(0);
                if (preview == null) preview = this.workContainer.tile.getStackInSlot(0);
                int previewSlot = -1;
                ItemStack savedWorn = null;
                if (preview != null && preview.getItem() instanceof ItemTinkersArmor) {
                    previewSlot = 3 - ((ItemTinkersArmor) preview.getItem()).armorType;
                    savedWorn = this.mc.thePlayer.inventory.armorInventory[previewSlot];
                    this.mc.thePlayer.inventory.armorInventory[previewSlot] = preview;
                }
                try {
                    GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    GuiInventory.func_110423_a(px + 33, gy + 86, 30, (px + 33) - mouseX, (gy + 36) - mouseY, this.mc.thePlayer);
                } finally {
                    if (previewSlot >= 0) {
                        this.mc.thePlayer.inventory.armorInventory[previewSlot] = savedWorn;
                    }
                }
            }
        }

        // Right Real-time Armor Stats & Traits Wing
        int rx = gx + this.xSize + 2;
        if (rx + 108 <= this.width) {
            drawPanel(rx, gy, 108, this.ySize, 0xFF23252C, 0xFF4A5060, 0xFF121318);
            drawStatsSidebar(rx + 5, gy + 6);
        }

        // Draw every Container slot frame cleanly
        for (int i = 0; i < this.inventorySlots.inventorySlots.size(); i++) {
            Slot sl = (Slot) this.inventorySlots.inventorySlots.get(i);
            int sx = gx + sl.xDisplayPosition - 1;
            int sy = gy + sl.yDisplayPosition - 1;
            if (i == 3 && !this.workContainer.tile.isForge) {
                // Dimmed 3rd modifier slot indicator on basic Armor Station
                drawSlotBox(sx, sy, 18, 18, 0xFF9E9E9E);
            } else if (i == 4) {
                // Large gold-framed output slot
                drawPanel(sx - 3, sy - 3, 24, 24, 0xFFD9C07A, 0xFFF7E6A8, 0xFF7D672D);
                drawSlotBox(sx, sy, 18, 18, 0xFF8B8B8B);
            } else {
                drawSlotBox(sx, sy, 18, 18, 0xFF8B8B8B);
            }
        }

        // Crafting arrow (76, 37) -> (98, 49)
        drawRect(gx + 75, gy + 41, gx + 94, gy + 45, 0xFF6E6E6E);
        drawRect(gx + 90, gy + 38, gx + 96, gy + 48, 0xFF6E6E6E);
        if (this.workContainer.outputInv.getStackInSlot(0) != null) {
            drawRect(gx + 75, gy + 41, gx + 94, gy + 45, 0xFF43A047);
            drawRect(gx + 90, gy + 38, gx + 96, gy + 48, 0xFF43A047);
        }

        if (this.renameBox != null) {
            this.renameBox.drawTextBox();
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = this.workContainer.tile.isForge ? "盔甲装配台" : "盔甲组装台";
        this.fontRenderer.drawString(title, 8, 6, 0x373737);
        this.fontRenderer.drawString("背包", 8, 73, 0x404040);

        // Slot hint labels when empty
        if (this.workContainer.tile.getStackInSlot(0) == null) {
            this.fontRenderer.drawString("基", 32, 39, 0xB8B8B8);
        }
        if (this.workContainer.tile.getStackInSlot(1) == null) {
            this.fontRenderer.drawString("板", 56, 21, 0xB8B8B8);
        }
        if (this.workContainer.tile.getStackInSlot(2) == null) {
            this.fontRenderer.drawString("夹", 56, 57, 0xB8B8B8);
        }
        if (this.workContainer.tile.isForge && this.workContainer.tile.getStackInSlot(3) == null) {
            this.fontRenderer.drawString("强", 12, 39, 0xB8B8B8);
        }
    }

    private void drawStatsSidebar(int x, int y) {
        ItemStack target = this.workContainer.outputInv.getStackInSlot(0);
        if (target == null) target = this.workContainer.tile.getStackInSlot(0);

        if (target != null && target.getItem() instanceof ItemTinkersArmor) {
            NBTTagCompound d = ArmorBuilder.getData(target);
            if (d != null) {
                ArmoryMaterial core = ArmoryMaterials.get(d.getInteger("CoreMat"));
                this.fontRenderer.drawStringWithShadow("§6" + core.cnName + "匠魂" + ItemTinkersArmor.SLOT_CN_NAMES[((ItemTinkersArmor) target.getItem()).armorType], x, y, 0xFFFFFF);
                y += 12;
                int maxD = ArmorBuilder.getMaxDurability(target);
                int curD = ArmorBuilder.isBroken(target) ? 0 : Math.max(0, maxD - target.getItemDamage());
                this.fontRenderer.drawString("耐久: §a" + curD + "§7/" + maxD, x, y, 0xDDDDDD);
                y += 10;
                this.fontRenderer.drawString(String.format("MITE保护: §9+%.2f", ArmorBuilder.getBaseMiteProtection(target)), x, y, 0xDDDDDD);
                y += 10;
                this.fontRenderer.drawString(String.format("韧性: §b+%.1f", ArmorBuilder.getToughness(target)), x, y, 0xDDDDDD);
                y += 10;
                this.fontRenderer.drawString("强化槽: §e" + d.getInteger("FreeModifiers") + "§7/" + d.getInteger("TotalModifiers"), x, y, 0xDDDDDD);
                y += 12;
                List<String> traits = ArmorBuilder.getTraits(target);
                for (int i = 0; i < Math.min(5, traits.size()); i++) {
                    ArmorTraits.TraitInfo ti = ArmorTraits.get(traits.get(i));
                    if (ti != null) {
                        this.fontRenderer.drawStringWithShadow("◆ " + ti.cnName, x, y, ti.color);
                        y += 10;
                    }
                }
                return;
            }
        }

        this.fontRenderer.drawStringWithShadow(this.workContainer.tile.isForge ? "§6盔甲装配台指南" : "§6盔甲组装台指南", x, y, 0xFFFFFF);
        y += 13;
        this.fontRenderer.drawSplitString("1. 组装: 放入[基底]+[护甲板]+[夹板]合成匠魂护甲。", x, y, 98, 0xCCCCCC);
        y += 30;
        this.fontRenderer.drawSplitString("2. 维修/换件: 放入护甲+基底主材维修，或放入新护甲板换件。", x, y, 98, 0xCCCCCC);
        y += 38;
        if (this.workContainer.tile.isForge) {
            this.fontRenderer.drawSplitString("3. 强化/配饰: 放入护甲+强化材料或旅行者配饰升级！", x, y, 98, 0x88EE99);
        } else {
            this.fontRenderer.drawSplitString("3. 升级为[盔甲装配台]可解锁28种强化与旅行者配饰。", x, y, 98, 0xFFCC66);
        }
    }

    public static void drawPanel(int x, int y, int w, int h, int bg, int lightBorder, int darkBorder) {
        drawRect(x, y, x + w, y + h, bg);
        drawRect(x, y, x + w - 1, y + 2, lightBorder);
        drawRect(x, y, x + 2, y + h - 1, lightBorder);
        drawRect(x + 1, y + h - 2, x + w, y + h, darkBorder);
        drawRect(x + w - 2, y + 1, x + w, y + h, darkBorder);
    }

    public static void drawSlotBox(int x, int y, int w, int h, int fill) {
        drawRect(x, y, x + w, y + h, 0xFF373737);
        drawRect(x + 1, y + 1, x + w, y + h, 0xFFFFFFFF);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }
}
