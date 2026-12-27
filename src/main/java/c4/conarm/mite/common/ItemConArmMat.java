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
package c4.conarm.mite.common;

import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;

import java.lang.reflect.Method;
import java.util.List;

public class ItemConArmMat extends Item {
    public final String key;
    public final String cnName;
    public final String tooltip;
    public final boolean isBook;

    public ItemConArmMat(int id, String key, String texPath, String cnName, String tooltip, boolean isBook, int maxStack) {
        super(id, Material.leather, "conarm:" + texPath);
        this.key = key;
        this.cnName = cnName;
        this.tooltip = tooltip;
        this.isBook = isBook;
        this.setUnlocalizedName("conarm." + key);
        this.setTextureName("conarm:" + texPath);
        this.setMaxStackSize(maxStack);
        this.setCreativeTab(ConArmCreativeTab.tab());
        this.setCraftingDifficultyAsComponent(1.0f);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return this.cnName;
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        return this.cnName;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        if (this.isBook) {
            if (player != null && player.worldObj != null && player.worldObj.isRemote) {
                try {
                    Class<?> helper = Class.forName("c4.conarm.mite.client.gui.GuiArmoryBook");
                    Method open = helper.getMethod("openClientBook");
                    open.invoke(null);
                } catch (Throwable ignored) {}
            }
            return true;
        }
        return super.onItemRightClick(player, partialTick, ctrlDown);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extended, Slot slot) {
        if (this.tooltip != null && !this.tooltip.isEmpty()) {
            for (String line : this.tooltip.split("\\n")) {
                info.add(EnumChatFormatting.GRAY + line);
            }
        }
        if (this.isBook) {
            info.add(EnumChatFormatting.GOLD + "原作者: C4 (Copyright 2018-2019, GNU LGPL v3.0+)");
            info.add(EnumChatFormatting.AQUA + "右键翻阅完整材料属性、特性、强化与配饰图鉴");
        }
    }
}
