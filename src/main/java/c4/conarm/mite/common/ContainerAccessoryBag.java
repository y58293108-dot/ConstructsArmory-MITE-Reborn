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
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.InventoryBasic;
import net.minecraft.Item;
import net.minecraft.ItemPotion;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Slot;

public class ContainerAccessoryBag extends Container {
    public final boolean isPotionBelt; // false = 27-slot Knapsack (Chestplate), true = 7-slot Potion Belt (Leggings)
    public final IInventory bagInv;
    private final EntityPlayer owner;

    public ContainerAccessoryBag(EntityPlayer player, boolean isPotionBelt) {
        super(player);
        this.owner = player;
        this.isPotionBelt = isPotionBelt;
        int size = isPotionBelt ? 7 : 27;
        this.bagInv = new InventoryBasic(isPotionBelt ? "CONARM|PotionBelt" : "CONARM|Knapsack", true, size) {
            @Override
            public void onInventoryChanged() {
                super.onInventoryChanged();
                saveToEquippedArmor();
            }
        };

        loadFromEquippedArmor();

        if (isPotionBelt) {
            // 7 potion slots matching assets/conarm/textures/gui/potionbelt.png (centered row at x=26 + i*18, y=20)
            for (int i = 0; i < 7; i++) {
                this.addSlotToContainer(new Slot(this.bagInv, i, 26 + i * 18, 20) {
                    @Override
                    public boolean isItemValid(ItemStack st) {
                        return st != null && (st.getItem() instanceof ItemPotion || st.itemID == Item.glassBottle.itemID);
                    }

                    @Override
                    public int getSlotStackLimit() {
                        return 16;
                    }
                });
            }
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    this.addSlotToContainer(new Slot(player.inventory, c + r * 9 + 9, 8 + c * 18, 51 + r * 18));
                }
            }
            for (int c = 0; c < 9; c++) {
                this.addSlotToContainer(new Slot(player.inventory, c, 8 + c * 18, 109));
            }
        } else {
            // 27-slot Traveler's Knapsack (3x9 chest layout)
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    this.addSlotToContainer(new Slot(this.bagInv, c + r * 9, 8 + c * 18, 18 + r * 18) {
                        @Override
                        public boolean isItemValid(ItemStack st) {
                            return st != null && !(st.getItem() instanceof ItemTinkersArmor);
                        }
                    });
                }
            }
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    this.addSlotToContainer(new Slot(player.inventory, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
                }
            }
            for (int c = 0; c < 9; c++) {
                this.addSlotToContainer(new Slot(player.inventory, c, 8 + c * 18, 142));
            }
        }
    }

    private ItemStack getTargetArmor() {
        // 1.6.4 armorInventory: 2 = Chestplate, 1 = Leggings
        int idx = this.isPotionBelt ? 1 : 2;
        ItemStack st = this.owner.inventory.armorInventory[idx];
        if (st == null || !(st.getItem() instanceof ItemTinkersArmor)) return null;
        String reqMod = this.isPotionBelt ? "potion_belt_armor" : "travel_sack_armor";
        return ArmorBuilder.getModifierLevel(st, reqMod) > 0 ? st : null;
    }

    public void loadFromEquippedArmor() {
        ItemStack armor = getTargetArmor();
        if (armor == null) return;
        NBTTagCompound d = ArmorBuilder.getData(armor);
        if (d == null) return;
        String tagKey = this.isPotionBelt ? "PotionBeltItems" : "KnapsackItems";
        if (!d.hasKey(tagKey)) return;
        NBTTagList list = d.getTagList(tagKey);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound it = (NBTTagCompound) list.tagAt(i);
            int slot = it.getByte("Slot") & 255;
            if (slot < this.bagInv.getSizeInventory()) {
                this.bagInv.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(it));
            }
        }
    }

    public void saveToEquippedArmor() {
        if (this.owner == null || this.owner.worldObj == null || this.owner.worldObj.isRemote) return;
        ItemStack armor = getTargetArmor();
        if (armor == null) return;
        NBTTagCompound d = ArmorBuilder.getData(armor);
        if (d == null) return;
        String tagKey = this.isPotionBelt ? "PotionBeltItems" : "KnapsackItems";
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.bagInv.getSizeInventory(); i++) {
            ItemStack st = this.bagInv.getStackInSlot(i);
            if (st != null) {
                NBTTagCompound it = new NBTTagCompound();
                it.setByte("Slot", (byte) i);
                st.writeToNBT(it);
                list.appendTag(it);
            }
        }
        d.setTag(tagKey, list);
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        saveToEquippedArmor();
        super.onContainerClosed(player);
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return getTargetArmor() != null;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        int bagSize = this.bagInv.getSizeInventory();
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack st = slot.getStack();
        ItemStack orig = st.copy();
        if (index < bagSize) {
            if (!this.mergeItemStack(st, bagSize, bagSize + 36, true)) return null;
        } else {
            if (!this.mergeItemStack(st, 0, bagSize, false)) return null;
        }
        if (st.stackSize <= 0) slot.putStack(null);
        else slot.onSlotChanged();
        saveToEquippedArmor();
        return orig;
    }
}
