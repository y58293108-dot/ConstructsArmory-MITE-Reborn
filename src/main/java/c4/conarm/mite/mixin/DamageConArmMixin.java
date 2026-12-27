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
import net.minecraft.ChatMessageComponent;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Damage.class)
public abstract class DamageConArmMixin {
    @Shadow private float amount;
    @Shadow private DamageSource source;

    @Inject(method = "applyTargetDefenseModifiers", at = @At("RETURN"), cancellable = true)
    private void conarm$applyToughnessAndArmorTraits(EntityLivingBase target, EntityDamageResult result,
                                                     CallbackInfoReturnable<Float> cir) {
        if (!(target instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) target;
        float totalToughness = 0.0f;
        boolean steadyKnockback = false;

        for (int i = 0; i < 4; i++) {
            ItemStack st = player.inventory.armorInventory[i];
            if (st != null && st.getItem() instanceof ItemTinkersArmor && !ArmorBuilder.isBroken(st)) {
                totalToughness += ArmorBuilder.getToughness(st);
                if (ArmorBuilder.hasTrait(st, "steady") || ArmorBuilder.hasTrait(st, "refractory")) {
                    steadyKnockback = true;
                }
                if (!player.worldObj.isRemote) {
                    ArmorTraits.onWearerDamaged(st, player, this.source, this.amount);
                    int xpGain = Math.max(1, Math.round(this.amount * 0.6f));
                    if (ArmorBuilder.addArmorXP(st, xpGain)) {
                        player.sendChatToPlayer(ChatMessageComponent.createFromText(
                                EnumChatFormatting.GOLD + "[匠魂护甲] 你的 " + st.getDisplayName()
                                        + EnumChatFormatting.AQUA + " 熟练度提升！获得 +1 强化槽位！"));
                    }
                }
            }
        }

        if (steadyKnockback) {
            player.motionX *= 0.35;
            player.motionZ *= 0.35;
        }

        // Toughness heavy-hit percentage mitigation (up to 38% reduction on post-armor penetrating hits)
        float postArmorDmg = cir.getReturnValue();
        if (totalToughness > 0.0f && postArmorDmg > 0.0f && (this.source == null || !this.source.isAbsolute())) {
            float toughReduction = Math.min(0.15f, totalToughness * 0.015f);
            // Adamant extra heavy-hit mitigation
            for (int i = 0; i < 4; i++) {
                ItemStack st = player.inventory.armorInventory[i];
                if (st != null && st.getItem() instanceof ItemTinkersArmor && !ArmorBuilder.isBroken(st)
                        && ArmorBuilder.hasTrait(st, "adamant") && this.amount >= 6.0f) {
                    toughReduction = Math.min(0.22f, toughReduction + 0.02f);
                }
            }
            cir.setReturnValue(Math.max(0.5f, postArmorDmg * (1.0f - toughReduction)));
        }
    }
}
