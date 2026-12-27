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
package c4.conarm.mite;

import c4.conarm.mite.common.ConArmContent;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public final class ConstructsArmoryMite implements ModInitializer {
    @Override
    public void onInitialize() {
        System.out.println("[ConArm-MITE] Uses Construct's Armory library — Copyright (C) 2018-2019 C4. "
                + "Protected under GNU LGPL v3.0-or-later (complete Corresponding Source & relinking scripts provided).");
        ModResourceManager.addResourcePackDomain("conarm");
        MITEEvents.MITE_EVENT_BUS.register(new ConArmContent());
        System.out.println("[Construct's Armory MITE] Loaded conarm 1.2.5.10 FML 3.4 port (Copyright 2018-2019 C4, LGPL-3.0-or-later) with TiC-MITE, MITE-ITE & MITE-ITF-Reborn integration.");
    }
}
