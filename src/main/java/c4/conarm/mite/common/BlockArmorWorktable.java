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

import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.Container;
import net.minecraft.ContainerChest;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.ServerPlayer;
import net.minecraft.TileEntity;
import net.minecraft.World;

public class BlockArmorWorktable extends BlockContainer {
    public final boolean isForge;
    private Icon iconTop;
    private Icon iconSide;
    private Icon iconBottom;

    public BlockArmorWorktable(int id, boolean isForge) {
        super(id, isForge ? Material.iron : Material.wood, new BlockConstants().setNeverHidesAdjacentFaces());
        this.isForge = isForge;
        String key = isForge ? "armorforge" : "armorstation";
        this.setUnlocalizedName("conarm." + key);
        this.setTextureName("conarm:" + key + "_top");
        this.setHardness(isForge ? 3.5f : 2.0f);
        this.setResistance(isForge ? 12.0f : 5.0f);
        this.setCreativeTab(ConArmCreativeTab.tab());
    }

    @Override
    public boolean isValidMetadata(int meta) {
        return meta == 0;
    }

    @Override
    public String getMetadataNotes() {
        return "0=default";
    }

    @Override
    public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) {
        return false;
    }

    @Override
    public void registerIcons(IconRegister reg) {
        String prefix = this.isForge ? "conarm:armorforge_" : "conarm:armorstation_";
        this.iconTop = reg.registerIcon(prefix + "top");
        this.iconSide = reg.registerIcon(prefix + "side");
        this.iconBottom = reg.registerIcon(prefix + "bottom");
        this.blockIcon = this.iconSide;
    }

    @Override
    public Icon getIcon(int side, int meta) {
        if (side == 1) return this.iconTop;
        if (side == 0) return this.iconBottom;
        return this.iconSide;
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileArmorWorktable(this.isForge);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float dx, float dy, float dz) {
        if (world.isRemote) return true;
        TileEntity te = world.getBlockTileEntity(x, y, z);
        if (!(te instanceof TileArmorWorktable)) return false;
        TileArmorWorktable tile = (TileArmorWorktable) te;
        tile.isForge = this.isForge;
        String marker = (this.isForge ? "CONARM|Forge@" : "CONARM|Station@") + x + "," + y + "," + z;
        tile.setWindowMarker(marker);
        player.displayGUIChest(x, y, z, tile);
        if (player instanceof ServerPlayer && player.openContainer instanceof ContainerChest) {
            ServerPlayer sp = (ServerPlayer) player;
            Container old = player.openContainer;
            old.removeCraftingFromCrafters(sp);
            ContainerArmorWorktable custom = new ContainerArmorWorktable(player, tile);
            custom.windowId = old.windowId;
            player.openContainer = custom;
            custom.addCraftingToCrafters(sp);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int meta) {
        if (!world.isRemote) {
            TileEntity te = world.getBlockTileEntity(x, y, z);
            if (te instanceof TileArmorWorktable) {
                TileArmorWorktable tile = (TileArmorWorktable) te;
                for (int i = 0; i < tile.getSizeInventory(); i++) {
                    ItemStack st = tile.getStackInSlot(i);
                    if (st != null) {
                        EntityItem ei = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, st.copy());
                        ei.delayBeforeCanPickup = 10;
                        world.spawnEntityInWorld(ei);
                    }
                }
                tile.destroyInventory();
            }
        }
        super.breakBlock(world, x, y, z, blockId, meta);
    }
}
