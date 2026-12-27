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

import c4.conarm.mite.common.ItemTinkersArmor;
import c4.conarm.mite.lib.ArmorBuilder;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.InventoryPlayer;
import net.minecraft.ItemStack;
import net.minecraft.EnumParticle;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerConArmMixin extends EntityLivingBase implements c4.conarm.mite.common.IConArmPlayer {
    @Shadow public InventoryPlayer inventory;

    @Unique
    private NBTTagCompound conarm$persistTag = new NBTTagCompound();

    public EntityPlayerConArmMixin(World par1World) {
        super(par1World);
    }

    @Override
    public NBTTagCompound conarm$getPersistTag() {
        if (this.conarm$persistTag == null) {
            this.conarm$persistTag = new NBTTagCompound();
        }
        return this.conarm$persistTag;
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void conarm$readPersist(NBTTagCompound nbt, CallbackInfo ci) {
        if (nbt != null && nbt.hasKey("ConArmPersist")) {
            this.conarm$persistTag = (NBTTagCompound) nbt.getCompoundTag("ConArmPersist").copy();
        }
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void conarm$writePersist(NBTTagCompound nbt, CallbackInfo ci) {
        if (nbt != null && this.conarm$persistTag != null && !this.conarm$persistTag.hasNoTags()) {
            nbt.setCompoundTag("ConArmPersist", (NBTTagCompound) this.conarm$persistTag.copy());
        }
    }

    // 1. Soulbound (灵魂绑定) Death Preservation across MITE, MITE-ITE, and MITE-ITF-Reborn!
    @Inject(method = "onDeath", at = @At("HEAD"))
    private void conarm$captureSoulboundBeforeDrop(DamageSource src, CallbackInfo ci) {
        if (this.worldObj == null || this.worldObj.isRemote || this.inventory == null) return;
        if (this.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) return;

        NBTTagList savedArmors = new NBTTagList();
        for (int i = 0; i < this.inventory.armorInventory.length; i++) {
            ItemStack st = this.inventory.armorInventory[i];
            if (st != null && st.getItem() instanceof ItemTinkersArmor
                    && ArmorBuilder.getModifierLevel(st, "soulbound_armor") > 0) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setByte("ArmorSlot", (byte) i);
                st.writeToNBT(entry);
                savedArmors.appendTag(entry);
                this.inventory.armorInventory[i] = null; // Prevent dropAllItems() from dropping it!
            }
        }
        NBTTagList savedMain = new NBTTagList();
        for (int i = 0; i < this.inventory.mainInventory.length; i++) {
            ItemStack st = this.inventory.mainInventory[i];
            if (st != null && st.getItem() instanceof ItemTinkersArmor
                    && ArmorBuilder.getModifierLevel(st, "soulbound_armor") > 0) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setByte("InvSlot", (byte) i);
                st.writeToNBT(entry);
                savedMain.appendTag(entry);
                this.inventory.mainInventory[i] = null;
            }
        }
        if (savedArmors.tagCount() > 0) {
            this.conarm$getPersistTag().setTag("ConArmSoulboundArmor", savedArmors);
        }
        if (savedMain.tagCount() > 0) {
            this.conarm$getPersistTag().setTag("ConArmSoulboundMain", savedMain);
        }
    }

    @Inject(method = "clonePlayer", at = @At("RETURN"))
    private void conarm$restoreSoulboundOnRespawn(EntityPlayer oldPlayer, boolean conqueredEnd, CallbackInfo ci) {
        if (oldPlayer == null || this.inventory == null) return;
        NBTTagCompound oldData = (oldPlayer instanceof c4.conarm.mite.common.IConArmPlayer) ? ((c4.conarm.mite.common.IConArmPlayer) oldPlayer).conarm$getPersistTag() : new NBTTagCompound();
        if (oldData.getBoolean("conarm_given_book")) { this.conarm$getPersistTag().setBoolean("conarm_given_book", true); }
        if (oldData.hasKey("ConArmSoulboundArmor")) {
            NBTTagList list = oldData.getTagList("ConArmSoulboundArmor");
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
                int slot = entry.getByte("ArmorSlot") & 255;
                ItemStack st = ItemStack.loadItemStackFromNBT(entry);
                if (st != null && slot < this.inventory.armorInventory.length && this.inventory.armorInventory[slot] == null) {
                    this.inventory.armorInventory[slot] = st;
                } else if (st != null) {
                    this.inventory.addItemStackToInventoryOrDropIt(st);
                }
            }
            oldData.removeTag("ConArmSoulboundArmor");
        }
        if (oldData.hasKey("ConArmSoulboundMain")) {
            NBTTagList list = oldData.getTagList("ConArmSoulboundMain");
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
                int slot = entry.getByte("InvSlot") & 255;
                ItemStack st = ItemStack.loadItemStackFromNBT(entry);
                if (st != null && slot < this.inventory.mainInventory.length && this.inventory.mainInventory[slot] == null) {
                    this.inventory.mainInventory[slot] = st;
                } else if (st != null) {
                    this.inventory.addItemStackToInventoryOrDropIt(st);
                }
            }
            oldData.removeTag("ConArmSoulboundMain");
        }
    }

    // 2. Movement Speed Modifier (Speedy / Featherweight / Lightweight / Arcane Aegis)
    @Inject(method = "getAIMoveSpeed", at = @At("RETURN"), cancellable = true)
    private void conarm$applySpeedModifiers(CallbackInfoReturnable<Float> cir) {
        float mult = 1.0f;
        for (int i = 0; i < 4; i++) {
            ItemStack st = this.inventory.armorInventory[i];
            if (st != null && st.getItem() instanceof ItemTinkersArmor && !ArmorBuilder.isBroken(st)) {
                int sp = ArmorBuilder.getModifierLevel(st, "speedy_armor");
                if (sp > 0) mult += sp * 0.04f;
                if (ArmorBuilder.hasTrait(st, "featherweight")) mult += 0.04f;
                else if (ArmorBuilder.hasTrait(st, "lightweight")) mult += 0.025f;
                if (ArmorBuilder.hasTrait(st, "arcane_aegis")) mult += 0.025f;
            }
        }
        if (mult > 1.001f) {
            cir.setReturnValue(cir.getReturnValue() * Math.min(1.45f, mult));
        }
    }

    // 3. Mining Speed Modifier (Dexterous Gauntlet on Chestplate)
    @Inject(method = "getCurrentPlayerStrVsBlock", at = @At("RETURN"), cancellable = true)
    private void conarm$applyDexterousMiningSpeed(int x, int y, int z, boolean applyHeldItem, CallbackInfoReturnable<Float> cir) {
        ItemStack chest = this.inventory.armorInventory[2];
        if (chest != null && chest.getItem() instanceof ItemTinkersArmor && !ArmorBuilder.isBroken(chest)) {
            int dex = ArmorBuilder.getModifierLevel(chest, "dexterous_armor");
            if (dex > 0) {
                cir.setReturnValue(cir.getReturnValue() * (1.0f + 0.15f * dex));
            }
        }
    }

    // 4. Melee Attack Bonus (Powerful Gauntlet on Chestplate)
    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("TAIL"))
    private void conarm$applyPowerfulGauntletBonus(Entity target, CallbackInfo ci) {
        if (this.worldObj == null || this.worldObj.isRemote || !(target instanceof EntityLivingBase)) return;
        ItemStack chest = this.inventory.armorInventory[2];
        if (chest != null && chest.getItem() instanceof ItemTinkersArmor && !ArmorBuilder.isBroken(chest)) {
            int pow = ArmorBuilder.getModifierLevel(chest, "powerful_armor");
            if (pow > 0 && target.isEntityAlive()) {
                target.attackEntityFrom(new Damage(DamageSource.causePlayerDamage((EntityPlayer) (Object) this), 1.5f * pow));
            }
        }
    }

    // 5. Experience Bonus (Copper Ambitious +15%, Ancient Metal Ancient Wisdom +20%)
    @Unique
    private boolean conarm$applyingXpBonus = false;

    @ModifyVariable(method = "addExperience(IZZ)V", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private int conarm$boostExperienceGain(int amount) {
        if (amount <= 0 || this.conarm$applyingXpBonus || this.inventory == null) return amount;
        float bonus = 0.0f;
        for (int i = 0; i < 4; i++) {
            ItemStack st = this.inventory.armorInventory[i];
            if (st != null && st.getItem() instanceof ItemTinkersArmor && !ArmorBuilder.isBroken(st)) {
                if (ArmorBuilder.hasTrait(st, "ambitious")) bonus += 0.05f;
                if (ArmorBuilder.hasTrait(st, "ancient_wisdom")) bonus += 0.06f;
            }
        }
        if (bonus <= 0.0f) return amount;
        return Math.max(amount, Math.round(amount * (1.0f + Math.min(0.35f, bonus))));
    }
}
