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
import c4.conarm.mite.lib.ArmorTraits;
import net.minecraft.DamageSource;
import net.minecraft.Enchantment;
import net.minecraft.EntityLivingBase;
import net.minecraft.NBTBase;
import net.minecraft.NBTTagList;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan;
import net.minecraft.Item;
import net.minecraft.ItemDamageResult;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackConArmMixin {
    @Shadow public abstract Item getItem();
    @Shadow public abstract int getItemDamage();
    @Shadow public abstract ItemStack setItemDamage(int dmg);

    @Inject(method = "isHarmedByPepsin", at = @At("HEAD"), cancellable = true)
    private void conarm$slimePepsinImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor && ArmorTraits.isImmuneToAcidAndSlime(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isHarmedByAcid", at = @At("HEAD"), cancellable = true)
    private void conarm$acidImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor && ArmorTraits.isImmuneToAcidAndSlime(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isHarmedByFire", at = @At("HEAD"), cancellable = true)
    private void conarm$fireImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor && ArmorTraits.isImmuneToLava(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isHarmedByLava", at = @At("HEAD"), cancellable = true)
    private void conarm$lavaImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor && ArmorTraits.isImmuneToLava(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tryDamageItem(Lnet/minecraft/DamageSource;ILnet/minecraft/EntityLivingBase;)Lnet/minecraft/ItemDamageResult;", at = @At("HEAD"), cancellable = true)
    private void conarm$handleTinkersArmorDamageSource(DamageSource src, int amount, EntityLivingBase owner,
                                                       CallbackInfoReturnable<ItemDamageResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (!(self.getItem() instanceof ItemTinkersArmor)) return;
        if (src != null && (src.isPepsinDamage() || src.isAcidDamage()) && ArmorTraits.isImmuneToAcidAndSlime(self)) {
            cir.setReturnValue(null);
            return;
        }
        int reduced = ArmorTraits.modifyDurabilityDamage(self, owner, amount);
        if (reduced <= 0) {
            cir.setReturnValue(null);
            return;
        }
        World w = owner != null ? owner.worldObj : null;
        cir.setReturnValue(applyNonDestroyingConArmDamage(self, w, reduced));
    }

    @Inject(method = "tryDamageItem(Lnet/minecraft/World;IZ)Lnet/minecraft/ItemDamageResult;", at = @At("HEAD"), cancellable = true)
    private void conarm$handleTinkersArmorWorldDamage(World world, int amount, boolean preventDestruction,
                                                      CallbackInfoReturnable<ItemDamageResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (!(self.getItem() instanceof ItemTinkersArmor)) return;
        int reduced = ArmorTraits.modifyDurabilityDamage(self, null, amount);
        if (reduced <= 0) {
            cir.setReturnValue(null);
            return;
        }
        cir.setReturnValue(applyNonDestroyingConArmDamage(self, world, reduced));
    }

    private static ItemDamageResult applyNonDestroyingConArmDamage(ItemStack stack, World world, int dmgToAdd) {
        if (ArmorBuilder.isBroken(stack) || dmgToAdd <= 0) return null;
        int max = ArmorBuilder.getMaxDurability(stack);
        int cur = stack.getItemDamage();
        int next = cur + dmgToAdd;
        ItemDamageResult res = new ItemDamageResult().setItemLostDurability();
        if (next >= max) {
            stack.setItemDamage(max);
            ArmorBuilder.setBroken(stack, true);
        } else {
            stack.setItemDamage(next);
        }
        return res;
    }

    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void conarm$neverEnchantable(CallbackInfoReturnable<Boolean> cir) {
        if (this.getItem() instanceof ItemTinkersArmor) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addEnchantment", at = @At("HEAD"), cancellable = true)
    private void conarm$neverAddVanillaEnchantment(Enchantment ench, int level, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(self);
            ci.cancel();
        }
    }

    @Inject(method = "isItemEnchanted", at = @At("HEAD"), cancellable = true)
    private void conarm$neverReportVanillaEnchanted(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(self);
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getEnchantmentTagList", at = @At("HEAD"), cancellable = true)
    private void conarm$neverExposeVanillaEnchantTagList(CallbackInfoReturnable<NBTTagList> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkersArmor) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(self);
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "setTagInfo", at = @At("HEAD"), cancellable = true)
    private void conarm$blockEnchTagWrite(String key, NBTBase value, CallbackInfo ci) {
        if (("ench".equals(key) || "StoredEnchantments".equals(key)) && this.getItem() instanceof ItemTinkersArmor) {
            ci.cancel();
        }
    }
}
