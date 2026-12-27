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

import net.minecraft.CreativeTabs;
import net.minecraft.Item;

public final class ConArmCreativeTab {
    private static CreativeTabs armoryTab;
    private static boolean initialized = false;

    private ConArmCreativeTab() {}

    public static synchronized CreativeTabs tab() {
        if (!initialized) {
            initialized = true;
            try {
                Class.forName("huix.glacier.api.extension.creativetab.GlacierCreativeTabs");
                armoryTab = GlacierImpl.create();
            } catch (Throwable ignored) {
                armoryTab = CreativeTabs.tabCombat;
            }
        }
        return armoryTab != null ? armoryTab : CreativeTabs.tabCombat;
    }

    private static final class GlacierImpl extends huix.glacier.api.extension.creativetab.GlacierCreativeTabs {
        private GlacierImpl() {
            super("conarm_armory");
        }

        static CreativeTabs create() {
            return new GlacierImpl();
        }

        @Override
        public String getTranslatedTabLabel() {
            return "匠魂护甲";
        }

        @Override
        public Item getTabIconItem() {
            return ConArmContent.chestplate != null ? ConArmContent.chestplate : Item.plateIron;
        }

        @Override
        public int getTabIconItemIndex() {
            return getTabIconItem().itemID;
        }
    }
}
