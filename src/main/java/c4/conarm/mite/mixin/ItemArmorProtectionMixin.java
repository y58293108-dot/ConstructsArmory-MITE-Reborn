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
import net.minecraft.EntityLivingBase;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemArmor.class)
public abstract class ItemArmorProtectionMixin {
    /**
     * Adjusts total armor protection delta for equipped ItemTinkersArmor pieces so:
     * 1. Vanilla/ITE/ITF non-ConArm armors keep their 100% untouched protection math.
     * 2. Broken ConArm armors give 0 protection (instead of vanilla iron base).
     * 3. Active ConArm armors replace the placeholder iron base with their exact 3-part
     *    Core+Plate+Trim+Toughness+Polishing+Trait+Modifier protection while preserving
     *    any ITE Forging Table enhancement or Enchantment bonus on top!
     */
    @Inject(method = "getTotalArmorProtection", at = @At("RETURN"), cancellable = true)
    private static void conarm$adjustTotalProtection(ItemStack[] armors, DamageSource source,
                                                     boolean includeEnchantments, EntityLivingBase subject,
                                                     CallbackInfoReturnable<Float> cir) {
        if (armors == null) return;
        if (source != null && (source.isUnblockable() || source.bypassesMundaneArmor())) return;

        float delta = 0.0f;
        boolean anyConArm = false;
        for (ItemStack st : armors) {
            if (st == null || !(st.getItem() instanceof ItemTinkersArmor)) continue;
            slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan.stripVanillaEnchantTags(st);
            anyConArm = true;
            ItemTinkersArmor ta = (ItemTinkersArmor) st.getItem();
            float vanillaPlaceholder = ta.getProtectionAfterDamageFactor(st, subject);
            if (ArmorBuilder.isBroken(st)) {
                delta -= vanillaPlaceholder;
            } else {
                float exactConArm = ArmorBuilder.getBaseMiteProtection(st)
                        + ArmorTraits.getBonusMiteProtection(st, source, subject);
                delta += (exactConArm - vanillaPlaceholder);
            }
        }
        if (anyConArm && Math.abs(delta) > 1.0e-4f) {
            cir.setReturnValue(Math.max(0.0f, cir.getReturnValue() + delta));
        }
    }
}
