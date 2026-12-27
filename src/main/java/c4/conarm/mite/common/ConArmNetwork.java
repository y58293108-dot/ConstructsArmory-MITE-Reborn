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

import c4.conarm.mite.lib.ArmorBuilder;
import net.minecraft.ChatMessageComponent;
import net.minecraft.Container;
import net.minecraft.ContainerChest;
import net.minecraft.EnumChatFormatting;
import net.minecraft.InventoryBasic;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Packet250CustomPayload;
import net.minecraft.ServerPlayer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;

public final class ConArmNetwork {
    public static final String CHANNEL = "CONARM|Act";
    public static final byte ACT_RENAME = 1;
    public static final byte ACT_TOGGLE_GOGGLES_CLOAK = 2;
    public static final byte ACT_OPEN_KNAPSACK = 3;
    public static final byte ACT_OPEN_POTION_BELT = 4;
    public static final byte ACT_SWAP_HOTBAR_BELT = 5;

    private ConArmNetwork() {}

    public static Packet250CustomPayload makeSimplePacket(byte action) {
        return new Packet250CustomPayload(CHANNEL, new byte[]{action});
    }

    public static Packet250CustomPayload makeRenamePacket(String text) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(ACT_RENAME);
            dos.writeUTF(text == null ? "" : (text.length() > 36 ? text.substring(0, 36) : text));
            return new Packet250CustomPayload(CHANNEL, bos.toByteArray());
        } catch (Exception e) {
            return makeSimplePacket(ACT_RENAME);
        }
    }

    public static void handleServerAction(ServerPlayer player, byte[] data) {
        if (player == null || data == null || data.length == 0) return;
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
            byte act = dis.readByte();
            switch (act) {
                case ACT_RENAME: {
                    String name = dis.available() > 0 ? dis.readUTF() : "";
                    if (player.openContainer instanceof ContainerArmorWorktable) {
                        ((ContainerArmorWorktable) player.openContainer).setRenameText(name);
                    }
                    break;
                }
                case ACT_TOGGLE_GOGGLES_CLOAK: {
                    boolean anyFound = false;
                    boolean newState = true;
                    for (int i = 0; i < 4; i++) {
                        ItemStack st = player.inventory.armorInventory[i];
                        if (st != null && st.getItem() instanceof ItemTinkersArmor) {
                            if (ArmorBuilder.getModifierLevel(st, "night_vision_armor") > 0
                                    || ArmorBuilder.getModifierLevel(st, "soul_sight_armor") > 0
                                    || ArmorBuilder.getModifierLevel(st, "travel_sneak_armor") > 0
                                    || ArmorBuilder.getModifierLevel(st, "travel_slowfall_armor") > 0) {
                                NBTTagCompound d = ArmorBuilder.getData(st);
                                if (d != null) {
                                    boolean cur = !d.hasKey("ToggleActive") || d.getBoolean("ToggleActive");
                                    newState = !cur;
                                    d.setBoolean("ToggleActive", newState);
                                    anyFound = true;
                                }
                            }
                        }
                    }
                    if (anyFound) {
                        player.sendChatToPlayer(ChatMessageComponent.createFromText(
                                EnumChatFormatting.AQUA + "[匠魂护甲] 护目镜/披风主动技能: "
                                        + (newState ? (EnumChatFormatting.GREEN + "已开启") : (EnumChatFormatting.RED + "已关闭"))));
                    }
                    break;
                }
                case ACT_OPEN_KNAPSACK: {
                    ItemStack chest = player.inventory.armorInventory[2];
                    if (chest != null && chest.getItem() instanceof ItemTinkersArmor
                            && ArmorBuilder.getModifierLevel(chest, "travel_sack_armor") > 0) {
                        openBagGui(player, false);
                    }
                    break;
                }
                case ACT_OPEN_POTION_BELT: {
                    ItemStack legs = player.inventory.armorInventory[1];
                    if (legs != null && legs.getItem() instanceof ItemTinkersArmor
                            && ArmorBuilder.getModifierLevel(legs, "potion_belt_armor") > 0) {
                        openBagGui(player, true);
                    }
                    break;
                }
                case ACT_SWAP_HOTBAR_BELT: {
                    ItemStack legs = player.inventory.armorInventory[1];
                    if (legs != null && legs.getItem() instanceof ItemTinkersArmor
                            && ArmorBuilder.getModifierLevel(legs, "travel_belt_armor") > 0) {
                        swapHotbarWithBelt(player, legs);
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void openBagGui(ServerPlayer player, boolean potionBelt) {
        String marker = potionBelt ? "CONARM|PotionBelt" : "CONARM|Knapsack";
        InventoryBasic dummy = new InventoryBasic(marker, true, potionBelt ? 9 : 27);
        player.displayGUIChest((int) player.posX, (int) player.posY, (int) player.posZ, dummy);
        if (player.openContainer instanceof ContainerChest) {
            Container old = player.openContainer;
            old.removeCraftingFromCrafters(player);
            ContainerAccessoryBag bag = new ContainerAccessoryBag(player, potionBelt);
            bag.windowId = old.windowId;
            player.openContainer = bag;
            bag.addCraftingToCrafters(player);
        }
    }

    private static void swapHotbarWithBelt(ServerPlayer player, ItemStack legs) {
        NBTTagCompound d = ArmorBuilder.getData(legs);
        if (d == null) return;
        ItemStack[] stored = new ItemStack[9];
        if (d.hasKey("TravelBeltHotbar")) {
            NBTTagList list = d.getTagList("TravelBeltHotbar");
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound it = (NBTTagCompound) list.tagAt(i);
                int slot = it.getByte("Slot") & 255;
                if (slot < 9) stored[slot] = ItemStack.loadItemStackFromNBT(it);
            }
        }
        NBTTagList outList = new NBTTagList();
        for (int i = 0; i < 9; i++) {
            ItemStack cur = player.inventory.mainInventory[i];
            if (cur != null) {
                NBTTagCompound it = new NBTTagCompound();
                it.setByte("Slot", (byte) i);
                cur.writeToNBT(it);
                outList.appendTag(it);
            }
            player.inventory.mainInventory[i] = stored[i];
        }
        d.setTag("TravelBeltHotbar", outList);
        player.inventoryContainer.detectAndSendChanges();
        player.sendChatToPlayer(ChatMessageComponent.createFromText(
                EnumChatFormatting.GOLD + "[旅行者存储腰带] 已切换备用快捷栏！"));
    }
}
