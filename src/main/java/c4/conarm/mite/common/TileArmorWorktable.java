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

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.TileEntity;

public class TileArmorWorktable extends TileEntity implements IInventory {
    // 6 persisted slots: 0=Core/Armor, 1=Plate/Mod1, 2=Trim/Mod2, 3=Mod3, 4..5=spare; output computed dynamically
    private final ItemStack[] stacks = new ItemStack[9];
    public boolean isForge;
    private String customName = "";
    public String armorRename = "";

    public TileArmorWorktable() {
        this(false);
    }

    public TileArmorWorktable(boolean isForge) {
        this.isForge = isForge;
    }

    @Override
    public int getSizeInventory() {
        return this.stacks.length;
    }

    @Override
    public ItemStack getStackInSlot(int idx) {
        return idx >= 0 && idx < this.stacks.length ? this.stacks[idx] : null;
    }

    @Override
    public ItemStack decrStackSize(int idx, int count) {
        if (idx < 0 || idx >= this.stacks.length || this.stacks[idx] == null) return null;
        if (this.stacks[idx].stackSize <= count) {
            ItemStack out = this.stacks[idx];
            this.stacks[idx] = null;
            this.onInventoryChanged();
            return out;
        }
        ItemStack split = this.stacks[idx].splitStack(count);
        if (this.stacks[idx].stackSize <= 0) this.stacks[idx] = null;
        this.onInventoryChanged();
        return split;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int idx) {
        if (idx < 0 || idx >= this.stacks.length || this.stacks[idx] == null) return null;
        ItemStack out = this.stacks[idx];
        this.stacks[idx] = null;
        return out;
    }

    @Override
    public void setInventorySlotContents(int idx, ItemStack stack) {
        if (idx < 0 || idx >= this.stacks.length) return;
        this.stacks[idx] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        this.onInventoryChanged();
    }

    @Override
    public String getUnlocalizedInvName() {
        return this.customName != null && !this.customName.isEmpty()
                ? this.customName
                : (this.isForge ? "CONARM|Forge" : "CONARM|Station");
    }

    public void setWindowMarker(String marker) {
        this.customName = marker;
        this.setCustomInvName(marker);
    }


    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (this.worldObj == null || this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) != this) {
            return false;
        }
        return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
    }

    @Override
    public void openChest() {}

    @Override
    public void closeChest() {}

    @Override
    public boolean isItemValidForSlot(int idx, ItemStack stack) {
        return true;
    }

    @Override
    public void destroyInventory() {
        for (int i = 0; i < this.stacks.length; i++) {
            this.stacks[i] = null;
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.isForge = tag.getBoolean("IsForge");
        this.armorRename = tag.getString("ArmorRename");
        NBTTagList list = tag.getTagList("Items");
        for (int i = 0; i < this.stacks.length; i++) this.stacks[i] = null;
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound it = (NBTTagCompound) list.tagAt(i);
            int slot = it.getByte("Slot") & 255;
            if (slot < this.stacks.length) {
                this.stacks[slot] = ItemStack.loadItemStackFromNBT(it);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("IsForge", this.isForge);
        tag.setString("ArmorRename", this.armorRename == null ? "" : this.armorRename);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.stacks.length; i++) {
            if (this.stacks[i] != null) {
                NBTTagCompound it = new NBTTagCompound();
                it.setByte("Slot", (byte) i);
                this.stacks[i].writeToNBT(it);
                list.appendTag(it);
            }
        }
        tag.setTag("Items", list);
    }
}
