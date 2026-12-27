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

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Material;
import net.minecraft.World;

import java.util.Random;

public class BlockSoftObsidian extends Block {
    private final Icon[] stageIcons = new Icon[4];

    public BlockSoftObsidian(int id) {
        super(id, Material.obsidian, new BlockConstants());
        this.setUnlocalizedName("conarm.soft_obsidian");
        this.setTextureName("conarm:soft_obsidian_0");
        this.setHardness(1.5f);
        this.setResistance(10.0f);
        this.setTickRandomly(true);
    }

    @Override
    public boolean isValidMetadata(int meta) {
        return meta >= 0 && meta <= 3;
    }

    @Override
    public String getMetadataNotes() {
        return "0..3=crack stages";
    }

    @Override
    public void registerIcons(IconRegister reg) {
        for (int i = 0; i < 4; i++) {
            this.stageIcons[i] = reg.registerIcon("conarm:soft_obsidian_" + i);
        }
        this.blockIcon = this.stageIcons[0];
    }

    @Override
    public Icon getIcon(int side, int meta) {
        return this.stageIcons[Math.max(0, Math.min(3, meta))];
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random rand) {
        int meta = world.getBlockMetadata(x, y, z);
        if (meta < 3) {
            world.setBlockMetadataWithNotify(x, y, z, meta + 1, 2);
            world.scheduleBlockUpdate(x, y, z, this.blockID, 30 + rand.nextInt(25));
        } else {
            world.setBlock(x, y, z, Block.lavaStill.blockID, 0, 3);
        }
        return true;
    }

    @Override
    public int dropBlockAsEntityItem(net.minecraft.BlockBreakInfo info) {
        return 0;
    }
}
