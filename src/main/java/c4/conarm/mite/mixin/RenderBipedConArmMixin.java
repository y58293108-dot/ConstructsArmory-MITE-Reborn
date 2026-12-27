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

import c4.conarm.mite.client.model.ConArmArmorRenderHelper;
import c4.conarm.mite.common.ItemTinkersArmor;
import net.minecraft.EntityLiving;
import net.minecraft.ItemStack;
import net.minecraft.ModelBiped;
import net.minecraft.RenderBiped;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderBiped.class)
public abstract class RenderBipedConArmMixin {
    @Shadow protected ModelBiped modelBipedMain;

    @Inject(method = "func_130006_a", at = @At("HEAD"), cancellable = true)
    private void conarm$skipVanillaMobPassForConArm(EntityLiving entity, int passSlot, float partialTicks,
                                                    CallbackInfoReturnable<Integer> cir) {
        if (entity == null) return;
        ItemStack stack = entity.func_130225_q(3 - passSlot);
        if (stack != null && stack.getItem() instanceof ItemTinkersArmor) {
            cir.setReturnValue(-1);
        }
    }

    @Inject(method = "func_130005_c", at = @At("RETURN"))
    private void conarm$renderMobConArmLayers(EntityLiving entity, float partialTicks, CallbackInfo ci) {
        ConArmArmorRenderHelper.renderEquippedConArmLayers(entity, this.modelBipedMain, partialTicks);
    }
}
