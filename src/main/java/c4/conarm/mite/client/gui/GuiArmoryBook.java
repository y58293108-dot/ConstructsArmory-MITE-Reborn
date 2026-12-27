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

import c4.conarm.mite.lib.ArmorModifiers;
import c4.conarm.mite.lib.ArmorTraits;
import c4.conarm.mite.lib.ArmoryMaterial;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.GuiButton;
import net.minecraft.GuiScreen;

import java.util.ArrayList;
import java.util.List;

public class GuiArmoryBook extends GuiScreen {
    private final GuiScreen parent;
    private int tab = 0; // 0=指南与锻造, 1=全材质图鉴(TiC/MITE/ITE/ITF), 2=28种强化与配饰, 3=C4版权与LGPL许可
    private int page = 0;
    private final List<ArmoryMaterial> activeMaterials = new ArrayList<>();
    private final List<ArmorModifiers.ModifierDef> allModifiers = ArmorModifiers.all();

    public GuiArmoryBook(GuiScreen parent) {
        this.parent = parent;
        for (ArmoryMaterial m : ArmoryMaterials.all()) {
            if (ArmoryMaterials.isAvailable(m.id)) {
                this.activeMaterials.add(m);
            }
        }
    }

    public static void openClientBook() {
        net.minecraft.Minecraft mc = net.minecraft.Minecraft.getMinecraft();
        if (mc != null) {
            mc.displayGuiScreen(new GuiArmoryBook(mc.currentScreen));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        int bx = (this.width - 276) / 2;
        int by = (this.height - 186) / 2;
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(10, bx + 4, by - 18, 62, 16, "总览指南"));
        this.buttonList.add(new GuiButton(11, bx + 68, by - 18, 68, 16, "全材质图鉴"));
        this.buttonList.add(new GuiButton(12, bx + 138, by - 18, 68, 16, "强化与配饰"));
        this.buttonList.add(new GuiButton(13, bx + 208, by - 18, 64, 16, "版权/LGPL"));

        this.buttonList.add(new GuiButton(20, bx + 10, by + 162, 46, 16, "< 上页"));
        this.buttonList.add(new GuiButton(21, bx + 220, by + 162, 46, 16, "下页 >"));
        this.buttonList.add(new GuiButton(99, bx + 115, by + 162, 46, 16, "返回"));
    }

    private int getMaxPage() {
        if (this.tab == 0) return 1;
        if (this.tab == 1) return Math.max(0, (this.activeMaterials.size() - 1) / 2);
        if (this.tab == 2) return Math.max(0, (this.allModifiers.size() - 1) / 4);
        return 0;
    }

    @Override
    protected void actionPerformed(GuiButton btn) {
        if (btn.id >= 10 && btn.id <= 13) {
            this.tab = btn.id - 10;
            this.page = 0;
        } else if (btn.id == 20 && this.page > 0) {
            this.page--;
        } else if (btn.id == 21 && this.page < getMaxPage()) {
            this.page++;
        } else if (btn.id == 99) {
            this.mc.displayGuiScreen(this.parent);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int bw = 276;
        int bh = 186;
        int bx = (this.width - bw) / 2;
        int by = (this.height - bh) / 2;

        // Warm dual-page parchment book styling
        drawRect(bx - 3, by - 3, bx + bw + 3, by + bh + 3, 0xFF4A321F);
        drawRect(bx, by, bx + bw, by + bh, 0xFFF4E7CE);
        drawRect(bx + bw / 2 - 1, by + 4, bx + bw / 2 + 1, by + bh - 26, 0xFFCDB894);

        int lx = bx + 10;
        int rx = bx + bw / 2 + 8;
        int ty = by + 10;

        if (this.tab == 0) {
            drawOverviewPages(lx, rx, ty);
        } else if (this.tab == 1) {
            drawMaterialPages(lx, rx, ty);
        } else if (this.tab == 2) {
            drawModifierPages(lx, rx, ty);
        } else {
            drawCopyrightPages(lx, rx, ty);
        }

        String pgStr = (this.page + 1) + " / " + (getMaxPage() + 1);
        this.fontRenderer.drawString(pgStr, bx + bw / 2 - this.fontRenderer.getStringWidth(pgStr) / 2, by + 148, 0x6E5338);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawOverviewPages(int lx, int rx, int y) {
        if (this.page == 0) {
            this.fontRenderer.drawString("§l盔甲锻造手册 — Construct's Armory", lx, y, 0x3E2613);
            this.fontRenderer.drawSplitString(
                    "欢迎使用匠魂护甲 (by C4)！每件匠魂护甲由三大部件构成：\n\n"
                    + "• 基底 (Core 4~6锭)：决定基础防御力、耐久与维修材料。\n"
                    + "• 护甲板 (Plate 3锭)：决定耐久倍率与【护甲韧性】。\n"
                    + "• 夹板 (Trim 1锭)：提供额外耐久并附加第三材质特性。",
                    lx, y + 14, 120, 0x3A2A1A);

            this.fontRenderer.drawString("§l加工、浇铸与损坏不碎", rx, y, 0x3E2613);
            this.fontRenderer.drawSplitString(
                    "• 非金属部件：用[护甲模板]+木/石/骨/仙人掌/狼皮/寒冰在部件加工台或盔甲组装台制作。\n"
                    + "• 金属部件：将任意护甲部件放上匠魂[浇铸台]，浇288mB金液制成永久金属铸模（或浇粘土液制一次性铸模），即可浇铸所有金属部件！\n"
                    + "• 永不爆碎：耐久归零进入[已损坏]状态，放入组装台用基底材料即可修复如初！",
                    rx, y + 14, 120, 0x3A2A1A);
        } else {
            this.fontRenderer.drawString("§l抛光升级、成长与快捷键", lx, y, 0x3E2613);
            this.fontRenderer.drawSplitString(
                    "• 抛光升级：用[抛光工具]+[沙子]在组装/装配台打磨护甲，可将韧性直接提升至高阶材质水准且不占强化槽！\n"
                    + "• 特性刻印：金苹果+任意基底，不占槽永久附加该材质特性。\n"
                    + "• 严禁原版附魔：所有附魔台/铁砧附魔书均禁用！承受伤害升级可获+1强化槽改装！",
                    lx, y + 14, 120, 0x3A2A1A);

            this.fontRenderer.drawString("§l旅行者配饰默认按键", rx, y, 0x3E2613);
            this.fontRenderer.drawSplitString(
                    "• [G 键]：开关夜视/灵魂窥视护目镜与隐身/缓落披风\n"
                    + "• [B 键]：随时打开胸甲27格旅行者背包\n"
                    + "• [P 键]：随时打开护腿7格酿造药水腰带\n"
                    + "• [Z 键]：一键切换护腿存储腰带第二套快捷栏\n"
                    + "• [按住 C 键]：远眺护目镜光学望远缩放\n(均可在游戏按键设置中自定义)",
                    rx, y + 14, 120, 0x3A2A1A);
        }
    }

    private void drawMaterialPages(int lx, int rx, int y) {
        int idxLeft = this.page * 2;
        int idxRight = idxLeft + 1;
        if (idxLeft < this.activeMaterials.size()) {
            drawSingleMaterialCard(this.activeMaterials.get(idxLeft), lx, y);
        }
        if (idxRight < this.activeMaterials.size()) {
            drawSingleMaterialCard(this.activeMaterials.get(idxRight), rx, y);
        }
    }

    private void drawSingleMaterialCard(ArmoryMaterial m, int x, int y) {
        drawRect(x, y, x + 118, y + 14, 0xFF3A2A1D);
        this.fontRenderer.drawStringWithShadow(m.cnName + " (" + m.enName + ")", x + 4, y + 3, m.color);
        y += 18;
        this.fontRenderer.drawString("工艺: " + (m.isCastableMetal() ? "冶炼炉浇铸 (" + m.castFluid + ")" : "部件加工台/组装台"), x, y, 0x5C3D24);
        y += 11;
        this.fontRenderer.drawString(String.format("【基底】MITE等级 %.1f级 (胸甲%.2f)", m.coreDefense, m.coreDefense / 3.0f), x, y, 0x2B4C7E);
        y += 10;
        this.fontRenderer.drawString(String.format("【甲板】x%.2f | 耐久%+.1f | 韧性+%.1f", m.plateModifier, m.plateDurability, m.plateToughness), x, y, 0x245C36);
        y += 10;
        this.fontRenderer.drawString(String.format("【夹板】附加耐久 +%.1f", m.trimExtraDurability), x, y, 0x6E4715);
        y += 13;

        List<String> shown = new ArrayList<>();
        for (String tr : m.coreTraits) {
            shown.add(tr);
            ArmorTraits.TraitInfo ti = ArmorTraits.get(tr);
            if (ti != null) {
                this.fontRenderer.drawString("◆ 基底特性: " + ti.cnName, x, y, 0x7D2918);
                y += 10;
                this.fontRenderer.drawSplitString(ti.cnDesc, x + 4, y, 114, 0x3A2A1A);
                y += 22;
            }
        }
        for (String tr : m.otherTraits) {
            if (shown.contains(tr)) continue;
            ArmorTraits.TraitInfo ti = ArmorTraits.get(tr);
            if (ti != null) {
                this.fontRenderer.drawString("◇ 板/夹特性: " + ti.cnName, x, y, 0x5C3A18);
                y += 10;
                this.fontRenderer.drawSplitString(ti.cnDesc, x + 4, y, 114, 0x3A2A1A);
                y += 20;
            }
        }
    }

    private void drawModifierPages(int lx, int rx, int y) {
        int base = this.page * 4;
        for (int i = 0; i < 4; i++) {
            int idx = base + i;
            if (idx >= this.allModifiers.size()) break;
            ArmorModifiers.ModifierDef md = this.allModifiers.get(idx);
            int cx = (i < 2) ? lx : rx;
            int cy = y + (i % 2) * 68;
            drawRect(cx, cy, cx + 118, cy + 12, 0xFF3A2A1D);
            this.fontRenderer.drawStringWithShadow((md.isAccessory ? "[配饰] " : "[强化] ") + md.cnName, cx + 3, cy + 2, md.color);
            this.fontRenderer.drawString("最高等级: Lv." + md.maxLevel + " | 部位: " + slotMaskText(md.slotMask), cx, cy + 15, 0x5C3D24);
            this.fontRenderer.drawSplitString(md.cnDesc, cx, cy + 26, 118, 0x2F2216);
        }
    }

    private static String slotMaskText(int mask) {
        if (mask == 15) return "全套通用";
        if (mask == 1) return "头盔";
        if (mask == 2) return "胸甲";
        if (mask == 4) return "护腿";
        if (mask == 8) return "靴子";
        return "指定部位";
    }

    private void drawCopyrightPages(int lx, int rx, int y) {
        this.fontRenderer.drawString("§l版权归属声明 (Copyright)", lx, y, 0x3E2613);
        this.fontRenderer.drawSplitString(
                "1. Construct's Armory (匠魂护甲):\n"
                + "   Copyright (C) 2018-2019 C4.\n"
                + "   保留原作者 C4 全部著作权归属与致谢。\n\n"
                + "2. Tinkers' Construct & Mantle 体系:\n"
                + "   Copyright (c) SlimeKnights (mDiyo, fuj1n, ProgWML6, Sunstrike, Pillbox, boni), MIT License.\n\n"
                + "3. MITE FML 3.4 移植及 ITE / ITF 黄昏重生适配 (2026).",
                lx, y + 14, 120, 0x2F2216);

        this.fontRenderer.drawString("§lGNU LGPL v3.0+ 开源许可", rx, y, 0x3E2613);
        this.fontRenderer.drawSplitString(
                "本模组遵循 GNU 宽通用公共许可证第 3 版 (GNU LGPL v3.0) 或更高版本自由分发与修改：\n\n"
                + "• 完整许可证副本位于 JAR 包内 licenses/LICENSE、GPL.LESSER 与 GPL。\n"
                + "• 对应开源仓库: github.com/y58293108-dot/ConstructsArmory-MITE-Reborn\n"
                + "• 软件按“原样 (AS IS)”提供，不含任何担保。\n"
                + "详情参见 https://www.gnu.org/licenses/",
                rx, y + 14, 120, 0x2F2216);
    }
}
