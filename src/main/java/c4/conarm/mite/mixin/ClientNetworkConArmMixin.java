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

import c4.conarm.mite.client.gui.GuiAccessoryBag;
import c4.conarm.mite.client.gui.GuiArmorWorktable;
import c4.conarm.mite.common.ContainerAccessoryBag;
import c4.conarm.mite.common.ContainerArmorWorktable;
import c4.conarm.mite.common.TileArmorWorktable;
import net.minecraft.GuiChest;
import net.minecraft.Minecraft;
import net.minecraft.NetClientHandler;
import net.minecraft.Packet100OpenWindow;
import net.minecraft.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetClientHandler.class)
public abstract class ClientNetworkConArmMixin {
    @Shadow private Minecraft mc;

    @Inject(method = "handleOpenWindow", at = @At("RETURN"))
    private void conarm$openCustomGui(Packet100OpenWindow pkt, CallbackInfo ci) {
        if (pkt == null || pkt.inventoryType != 0 || pkt.windowTitle == null || this.mc == null || this.mc.thePlayer == null) {
            return;
        }
        if (!(this.mc.currentScreen instanceof GuiChest)) return;
        String t = pkt.windowTitle;

        if (t.startsWith("CONARM|Station@") || t.startsWith("CONARM|Forge@")) {
            boolean isForge = t.startsWith("CONARM|Forge@");
            TileArmorWorktable tile = null;
            try {
                String coords = t.substring(t.indexOf('@') + 1);
                String[] parts = coords.split(",");
                int x = Integer.parseInt(parts[0]);
                int y = Integer.parseInt(parts[1]);
                int z = Integer.parseInt(parts[2]);
                if (this.mc.theWorld != null) {
                    TileEntity te = this.mc.theWorld.getBlockTileEntity(x, y, z);
                    if (te instanceof TileArmorWorktable) {
                        tile = (TileArmorWorktable) te;
                    }
                }
            } catch (Throwable ignored) {}
            if (tile == null) {
                tile = new TileArmorWorktable(isForge);
            }
            tile.isForge = isForge;
            ContainerArmorWorktable c = new ContainerArmorWorktable(this.mc.thePlayer, tile);
            c.windowId = pkt.windowId;
            this.mc.thePlayer.openContainer = c;
            this.mc.displayGuiScreen(new GuiArmorWorktable(c));
        } else if ("CONARM|Knapsack".equals(t) || "CONARM|PotionBelt".equals(t)) {
            boolean potionBelt = "CONARM|PotionBelt".equals(t);
            ContainerAccessoryBag c = new ContainerAccessoryBag(this.mc.thePlayer, potionBelt);
            c.windowId = pkt.windowId;
            this.mc.thePlayer.openContainer = c;
            this.mc.displayGuiScreen(new GuiAccessoryBag(c));
        }
    }
}
