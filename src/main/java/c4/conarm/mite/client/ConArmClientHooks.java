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
package c4.conarm.mite.client;

import c4.conarm.mite.common.ConArmNetwork;
import c4.conarm.mite.common.ItemTinkersArmor;
import c4.conarm.mite.lib.ArmorBuilder;
import net.minecraft.EntityMob;
import net.minecraft.EntityPlayer;
import net.minecraft.GameSettings;
import net.minecraft.ItemStack;
import net.minecraft.KeyBinding;
import net.minecraft.Minecraft;
import net.minecraft.EnumParticle;
import net.minecraft.NBTTagCompound;
import org.lwjgl.input.Keyboard;

import java.util.Arrays;
import java.util.List;

public final class ConArmClientHooks {
    public static KeyBinding keyToggleGoggles;
    public static KeyBinding keyOpenKnapsack;
    public static KeyBinding keyOpenPotionBelt;
    public static KeyBinding keySwapBelt;
    public static KeyBinding keyZoom;

    private static boolean keysRegistered = false;
    private static boolean prevToggleDown = false;
    private static boolean prevKnapsackDown = false;
    private static boolean prevPotionDown = false;
    private static boolean prevSwapDown = false;

    private ConArmClientHooks() {}

    public static void ensureKeyBindingsRegistered(Minecraft mc) {
        if (keysRegistered || mc == null || mc.gameSettings == null) return;
        keysRegistered = true;
        keyToggleGoggles = new KeyBinding("匠魂护甲: 开关护目镜/披风", Keyboard.KEY_G);
        keyOpenKnapsack = new KeyBinding("匠魂护甲: 打开旅行者背包", Keyboard.KEY_B);
        keyOpenPotionBelt = new KeyBinding("匠魂护甲: 打开药水腰带", Keyboard.KEY_P);
        keySwapBelt = new KeyBinding("匠魂护甲: 切换旅行者快捷栏", Keyboard.KEY_Z);
        keyZoom = new KeyBinding("匠魂护甲: 远眺护目镜缩放", Keyboard.KEY_C);

        GameSettings gs = mc.gameSettings;
        KeyBinding[] old = gs.keyBindings;
        KeyBinding[] ext = Arrays.copyOf(old, old.length + 5);
        ext[old.length] = keyToggleGoggles;
        ext[old.length + 1] = keyOpenKnapsack;
        ext[old.length + 2] = keyOpenPotionBelt;
        ext[old.length + 3] = keySwapBelt;
        ext[old.length + 4] = keyZoom;
        gs.keyBindings = ext;
        KeyBinding.resetKeyBindingArrayAndHash();
    }

    public static void onClientTick(Minecraft mc) {
        if (mc == null) return;
        ensureKeyBindingsRegistered(mc);
        if (mc.thePlayer == null || mc.theWorld == null) return;

        // Soul Sight Goggles client-side hostile mob aura indicator
        ItemStack helm = mc.thePlayer.inventory.armorInventory[3];
        if (helm != null && helm.getItem() instanceof ItemTinkersArmor
                && ArmorBuilder.getModifierLevel(helm, "soul_sight_armor") > 0) {
            NBTTagCompound d = ArmorBuilder.getData(helm);
            boolean active = d == null || !d.hasKey("ToggleActive") || d.getBoolean("ToggleActive");
            if (active && mc.theWorld.getTotalWorldTime() % 6L == 0L) {
                List<?> mobs = mc.theWorld.getEntitiesWithinAABB(EntityMob.class, mc.thePlayer.boundingBox.expand(18.0, 10.0, 18.0));
                for (Object o : mobs) {
                    EntityMob mob = (EntityMob) o;
                    mc.theWorld.spawnParticle(EnumParticle.magicCrit,
                            mob.posX + (mc.theWorld.rand.nextDouble() - 0.5) * 0.6,
                            mob.posY + mob.height * 0.65,
                            mob.posZ + (mc.theWorld.rand.nextDouble() - 0.5) * 0.6,
                            0.0, 0.03, 0.0);
                }
            }
        }

        if (mc.currentScreen != null || mc.thePlayer.sendQueue == null) {
            prevToggleDown = false;
            prevKnapsackDown = false;
            prevPotionDown = false;
            prevSwapDown = false;
            return;
        }

        boolean gDown = Keyboard.isKeyDown(keyToggleGoggles.keyCode);
        if (gDown && !prevToggleDown) {
            mc.thePlayer.sendQueue.addToSendQueue(ConArmNetwork.makeSimplePacket(ConArmNetwork.ACT_TOGGLE_GOGGLES_CLOAK));
        }
        prevToggleDown = gDown;

        boolean bDown = Keyboard.isKeyDown(keyOpenKnapsack.keyCode);
        if (bDown && !prevKnapsackDown) {
            mc.thePlayer.sendQueue.addToSendQueue(ConArmNetwork.makeSimplePacket(ConArmNetwork.ACT_OPEN_KNAPSACK));
        }
        prevKnapsackDown = bDown;

        boolean pDown = Keyboard.isKeyDown(keyOpenPotionBelt.keyCode);
        if (pDown && !prevPotionDown) {
            mc.thePlayer.sendQueue.addToSendQueue(ConArmNetwork.makeSimplePacket(ConArmNetwork.ACT_OPEN_POTION_BELT));
        }
        prevPotionDown = pDown;

        boolean zDown = Keyboard.isKeyDown(keySwapBelt.keyCode);
        if (zDown && !prevSwapDown) {
            mc.thePlayer.sendQueue.addToSendQueue(ConArmNetwork.makeSimplePacket(ConArmNetwork.ACT_SWAP_HOTBAR_BELT));
        }
        prevSwapDown = zDown;
    }

    public static boolean isGogglesZoomActive(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.currentScreen != null || keyZoom == null) return false;
        if (!Keyboard.isKeyDown(keyZoom.keyCode)) return false;
        EntityPlayer p = mc.thePlayer;
        ItemStack helm = p.inventory.armorInventory[3];
        return helm != null && helm.getItem() instanceof ItemTinkersArmor
                && !ArmorBuilder.isBroken(helm)
                && ArmorBuilder.getModifierLevel(helm, "travel_goggles_armor") > 0;
    }
}
