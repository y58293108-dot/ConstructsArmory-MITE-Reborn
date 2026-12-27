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
import c4.conarm.mite.lib.ArmorModifiers;
import c4.conarm.mite.lib.ArmoryMaterials;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.InventoryCraftResult;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import java.util.ArrayList;
import java.util.List;

public class ContainerArmorWorktable extends Container {
    public final TileArmorWorktable tile;
    public final IInventory outputInv = new InventoryCraftResult();
    private boolean updating = false;

    // Populated by evaluateCraft() so onPickupFromSlot consumes the exact amounts
    private int[] pendingConsume = new int[4];
    private final List<ItemStack> pendingRefunds = new ArrayList<>();

    public ContainerArmorWorktable(EntityPlayer player, TileArmorWorktable tile) {
        super(player);
        this.tile = tile;

        // 4 Input slots on left side of Armor Station / Armor Forge GUI:
        // Slot 0: Core Part OR Existing TinkersArmor OR Armor Pattern/Stencil (x=28, y=35)
        // Slot 1: Armor Plates OR Repair/Part Material OR Modifier Input 1 (x=50, y=19)
        // Slot 2: Armor Trim OR Repair/Part Material 2 OR Modifier Input 2 (x=50, y=51)
        // Slot 3: Modifier Input 3 (enabled in Armor Forge; x=28, y=58 -> placed cleanly at x=12, y=35)
        this.addSlotToContainer(new WorkSlot(tile, 0, 28, 35));
        this.addSlotToContainer(new WorkSlot(tile, 1, 52, 17));
        this.addSlotToContainer(new WorkSlot(tile, 2, 52, 53));
        this.addSlotToContainer(new WorkSlot(tile, 3, 8, 35));

        // Slot 4: Computed Output Slot (x=106, y=35)
        this.addSlotToContainer(new OutputSlot(this.outputInv, 0, 106, 35));

        // Player Inventory (slots 5..31) & Hotbar (slots 32..40)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 142));
        }

        evaluateCraft();
    }

    private class WorkSlot extends Slot {
        WorkSlot(IInventory inv, int idx, int x, int y) {
            super(inv, idx, x, y);
        }

        @Override
        public void onSlotChanged() {
            super.onSlotChanged();
            if (!updating) evaluateCraft();
        }
    }

    private class OutputSlot extends Slot {
        OutputSlot(IInventory inv, int idx, int x, int y) {
            super(inv, idx, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }

        @Override
        public void onPickupFromSlot(EntityPlayer p, ItemStack taken) {
            super.onPickupFromSlot(p, taken);
            updating = true;
            try {
                List<ItemStack> refundsToGive = new ArrayList<>();
                for (ItemStack r : pendingRefunds) {
                    if (r != null && r.stackSize > 0) refundsToGive.add(r.copy());
                }
                pendingRefunds.clear();
                for (int i = 0; i < 4; i++) {
                    if (pendingConsume[i] > 0) {
                        tile.decrStackSize(i, pendingConsume[i]);
                    }
                }
                for (ItemStack r : refundsToGive) {
                    dispenseWorktableRefund(p, r);
                }
                tile.onInventoryChanged();
            } finally {
                updating = false;
            }
            evaluateCraft();
        }
    }

    public void setRenameText(String text) {
        this.tile.armorRename = text == null ? "" : text.trim();
        evaluateCraft();
    }

    private void dispenseWorktableRefund(EntityPlayer p, ItemStack refund) {
        if (refund == null || refund.stackSize <= 0) return;
        ItemStack rem = refund.copy();
        int[] trySlots = new int[]{2, 1};
        for (int s : trySlots) {
            ItemStack cur = this.tile.getStackInSlot(s);
            if (cur != null && cur.itemID == rem.itemID && cur.getItemSubtype() == rem.getItemSubtype()
                    && ItemStack.areItemStackTagsEqual(cur, rem)) {
                int max = cur.getMaxStackSize();
                int canAdd = Math.min(rem.stackSize, Math.max(0, max - cur.stackSize));
                if (canAdd > 0) {
                    cur.stackSize += canAdd;
                    rem.stackSize -= canAdd;
                    if (rem.stackSize <= 0) return;
                }
            }
        }
        for (int s : trySlots) {
            if (this.tile.getStackInSlot(s) == null) {
                this.tile.setInventorySlotContents(s, rem.copy());
                return;
            }
        }
        if (p != null) {
            if (!p.inventory.addItemStackToInventory(rem) && p.worldObj != null && !p.worldObj.isRemote && rem.stackSize > 0) {
                p.dropPlayerItem(rem);
            }
        }
    }

    public void evaluateCraft() {
        this.pendingConsume = new int[4];
        this.pendingRefunds.clear();
        ItemStack s0 = this.tile.getStackInSlot(0);
        ItemStack s1 = this.tile.getStackInSlot(1);
        ItemStack s2 = this.tile.getStackInSlot(2);
        ItemStack s3 = this.tile.getStackInSlot(3);
        ItemStack result = null;

        // Mode A: 3-Part Armor Assembly (Core in s0, ArmorPlate in s1, ArmorTrim in s2, s3 empty)
        if (s0 != null && s0.getItem() instanceof ItemArmorPart && ((ItemArmorPart) s0.getItem()).isCorePart()
                && s1 != null && s1.getItem() == ConArmContent.armorPlate
                && s2 != null && s2.getItem() == ConArmContent.armorTrim
                && s3 == null) {
            int armorType = ((ItemArmorPart) s0.getItem()).coreArmorType;
            ItemTinkersArmor target = ConArmContent.getArmorBySlot(armorType);
            result = ArmorBuilder.buildArmor(target, armorType, s0.getItemSubtype(), s1.getItemSubtype(), s2.getItemSubtype());
            applyOptionalRename(result);
            this.pendingConsume[0] = 1;
            this.pendingConsume[1] = 1;
            this.pendingConsume[2] = 1;
        }
        // Mode B: Non-Metal Part Building right inside Armor Station / Forge (Armor Pattern in s0 + Non-metal material in s1/s2)
        else if (s0 != null && s0.getItem() instanceof ItemArmorMold
                && ((ItemArmorMold) s0.getItem()).moldKind == ItemArmorMold.KIND_PATTERN && s3 == null) {
            ItemArmorMold pat = (ItemArmorMold) s0.getItem();
            int totalNeededHalf = pat.ingotCost * 2;
            int[] m1 = s1 != null ? ArmoryMaterials.matchNonMetalPartInput(s1) : null;
            int[] m2 = s2 != null ? ArmoryMaterials.matchNonMetalPartInput(s2) : null;
            boolean validInputs = (m1 != null || m2 != null)
                    && (s1 == null || m1 != null)
                    && (s2 == null || m2 != null)
                    && (m1 == null || m2 == null || m1[0] == m2[0]);
            ItemArmorPart partItem = ConArmContent.getPartByKey(pat.shapeKey);
            if (validInputs && partItem != null) {
                int matId = m1 != null ? m1[0] : m2[0];
                int avail1 = m1 != null ? s1.stackSize * m1[1] : 0;
                int avail2 = m2 != null ? s2.stackSize * m2[1] : 0;
                if (ArmoryMaterials.isAvailable(matId) && avail1 + avail2 >= totalNeededHalf) {
                    boolean secondFirst = (m1 != null && m2 != null && m2[1] < m1[1]) || (m1 == null);
                    int remNeed = totalNeededHalf;
                    int consumedUnits = 0;
                    ItemStack refundSample = null;
                    int c1 = 0, c2 = 0;
                    if (secondFirst) {
                        if (s2 != null && m2 != null && remNeed > 0) {
                            c2 = Math.min(s2.stackSize, (remNeed + m2[1] - 1) / m2[1]);
                            remNeed -= c2 * m2[1];
                            consumedUnits += c2 * m2[1];
                            refundSample = s2;
                        }
                        if (s1 != null && m1 != null && remNeed > 0) {
                            c1 = Math.min(s1.stackSize, (remNeed + m1[1] - 1) / m1[1]);
                            remNeed -= c1 * m1[1];
                            consumedUnits += c1 * m1[1];
                            refundSample = s1;
                        }
                    } else {
                        if (s1 != null && m1 != null && remNeed > 0) {
                            c1 = Math.min(s1.stackSize, (remNeed + m1[1] - 1) / m1[1]);
                            remNeed -= c1 * m1[1];
                            consumedUnits += c1 * m1[1];
                            refundSample = s1;
                        }
                        if (s2 != null && m2 != null && remNeed > 0) {
                            c2 = Math.min(s2.stackSize, (remNeed + m2[1] - 1) / m2[1]);
                            remNeed -= c2 * m2[1];
                            consumedUnits += c2 * m2[1];
                            refundSample = s2;
                        }
                    }
                    if (remNeed <= 0) {
                        result = new ItemStack(partItem, 1, matId);
                        this.pendingConsume[0] = 0; // Stencil is reusable!
                        this.pendingConsume[1] = c1;
                        this.pendingConsume[2] = c2;
                        int excess = consumedUnits - totalNeededHalf;
                        if (excess > 0) {
                            this.pendingRefunds.addAll(ArmoryMaterials.createPartBuilderRefunds(matId, excess, refundSample));
                        }
                    }
                }
            }
        }
        // Mode C: Existing TinkersArmor in s0 -> Repair, Part Swap, Rename, OR Modifier/Accessory (Armor Forge)
        else if (s0 != null && s0.getItem() instanceof ItemTinkersArmor) {
            ItemTinkersArmor armor = (ItemTinkersArmor) s0.getItem();
            int coreMat = ArmorBuilder.getCoreMaterial(s0);

            // C1: Part Swapping (Armor in s0 + new ArmorPlate or ArmorTrim in s1, s2/s3 empty; armor must not be broken)
            if (!ArmorBuilder.isBroken(s0) && s1 != null && s2 == null && s3 == null
                    && (s1.getItem() == ConArmContent.armorPlate || s1.getItem() == ConArmContent.armorTrim)) {
                ItemStack copy = s0.copy();
                NBTTagCompound d = ArmorBuilder.getOrCreateData(copy, armor.armorType);
                int newMat = s1.getItemSubtype();
                boolean changed = false;
                if (s1.getItem() == ConArmContent.armorPlate && d.getInteger("PlateMat") != newMat) {
                    d.setInteger("PlateMat", newMat);
                    changed = true;
                } else if (s1.getItem() == ConArmContent.armorTrim && d.getInteger("TrimMat") != newMat) {
                    d.setInteger("TrimMat", newMat);
                    changed = true;
                }
                if (changed) {
                    ArmorBuilder.recalculateStats(copy, armor.armorType);
                    if (d.getInteger("FreeModifiers") >= 0) {
                        applyOptionalRename(copy);
                        result = copy;
                        this.pendingConsume[0] = 1;
                        this.pendingConsume[1] = 1;
                    }
                }
            }

            // C2: Repairing with Core material in s1/s2 (works on both Armor Station & Armor Forge!)
            if (result == null && (s0.getItemDamage() > 0 || ArmorBuilder.isBroken(s0)) && s3 == null) {
                int u1 = ArmoryMaterials.getRepairUnits(s1, coreMat);
                int u2 = ArmoryMaterials.getRepairUnits(s2, coreMat);
                if ((s1 == null || u1 > 0) && (s2 == null || u2 > 0) && (u1 > 0 || u2 > 0)) {
                    ItemStack copy = s0.copy();
                    int c1 = 0, c2 = 0;
                    if (u1 > 0 && s1 != null) {
                        while (c1 < s1.stackSize && (copy.getItemDamage() > 0 || ArmorBuilder.isBroken(copy))) {
                            c1++;
                            ArmorBuilder.repairArmor(copy, u1);
                        }
                    }
                    if (u2 > 0 && s2 != null) {
                        while (c2 < s2.stackSize && (copy.getItemDamage() > 0 || ArmorBuilder.isBroken(copy))) {
                            c2++;
                            ArmorBuilder.repairArmor(copy, u2);
                        }
                    }
                    if (c1 > 0 || c2 > 0) {
                        applyOptionalRename(copy);
                        result = copy;
                        this.pendingConsume[0] = 1;
                        this.pendingConsume[1] = c1;
                        this.pendingConsume[2] = c2;
                    }
                }
            }

            // C3: Modifiers & Accessories (Armor Forge unlocks all 28 modifiers; Armor Station allows Polishing & Rename)
            if (result == null && (this.tile.isForge || isPolishingInputs(s1, s2, s3))) {
                ItemStack[] modIn = new ItemStack[]{s1, s2, s3};
                int[] modCons = new int[3];
                ItemStack modded = ArmorModifiers.tryApplyModifier(s0, modIn, modCons);
                if (modded != null) {
                    applyOptionalRename(modded);
                    result = modded;
                    this.pendingConsume[0] = 1;
                    this.pendingConsume[1] = modCons[0];
                    this.pendingConsume[2] = modCons[1];
                    this.pendingConsume[3] = modCons[2];
                }
            }

            // C4: Pure Rename when no modifier items are placed
            if (result == null && s1 == null && s2 == null && s3 == null
                    && this.tile.armorRename != null && !this.tile.armorRename.isEmpty()) {
                ItemStack copy = s0.copy();
                applyOptionalRename(copy);
                result = copy;
                this.pendingConsume[0] = 1;
            }
        }

        this.outputInv.setInventorySlotContents(0, result);
        this.detectAndSendChanges();
    }

    private boolean isPolishingInputs(ItemStack s1, ItemStack s2, ItemStack s3) {
        if (s3 != null || s1 == null || s2 == null) return false;
        return (s1.getItem() == ConArmContent.polishingKit && s2.itemID == net.minecraft.Block.sand.blockID)
                || (s2.getItem() == ConArmContent.polishingKit && s1.itemID == net.minecraft.Block.sand.blockID);
    }

    private void applyOptionalRename(ItemStack stack) {
        if (stack != null && this.tile.armorRename != null && !this.tile.armorRename.isEmpty()) {
            stack.setItemName(this.tile.armorRename);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.tile.isUseableByPlayer(player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack orig = stack.copy();

        if (index == 4) {
            if (!this.mergeItemStack(stack, 5, 41, true)) return null;
            slot.onSlotChange(stack, orig);
        } else if (index < 4) {
            if (!this.mergeItemStack(stack, 5, 41, false)) return null;
        } else {
            if (stack.getItem() instanceof ItemTinkersArmor
                    || (stack.getItem() instanceof ItemArmorPart && ((ItemArmorPart) stack.getItem()).isCorePart())
                    || (stack.getItem() instanceof ItemArmorMold && ((ItemArmorMold) stack.getItem()).moldKind == ItemArmorMold.KIND_PATTERN)) {
                if (!this.mergeItemStack(stack, 0, 1, false)) return null;
            } else if (!this.mergeItemStack(stack, 1, this.tile.isForge ? 4 : 3, false)) {
                return null;
            }
        }

        if (stack.stackSize <= 0) slot.putStack(null);
        else slot.onSlotChanged();

        if (stack.stackSize == orig.stackSize) return null;
        slot.onPickupFromSlot(player, stack);
        return orig;
    }
}
