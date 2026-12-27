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
package c4.conarm.mite.lib;

public final class ArmoryMaterial {
    public final int id;
    public final String key;
    public final String cnName;
    public final String enName;
    public final int color;
    public final int specularColor;
    public final String texVariant;
    public final String castFluid;
    public final float coreDurability;
    public final float coreDefense;
    public final float plateModifier;
    public final float plateDurability;
    public final float plateToughness;
    public final float trimExtraDurability;
    public final String[] coreTraits;
    public final String[] otherTraits;
    public final String sourceMod;

    public ArmoryMaterial(
            int id, String key, String cnName, String enName, int color,
            String texVariant, String castFluid,
            float coreDurability, float coreDefense,
            float plateModifier, float plateDurability, float plateToughness,
            float trimExtraDurability,
            String[] coreTraits, String[] otherTraits, String sourceMod) {
        this.id = id;
        this.key = key;
        this.cnName = cnName;
        this.enName = enName;
        this.color = color;
        this.specularColor = computeSpecular(color, texVariant, castFluid);
        this.texVariant = texVariant == null ? "" : texVariant;
        this.castFluid = castFluid;
        this.coreDurability = coreDurability;
        this.coreDefense = coreDefense;
        this.plateModifier = plateModifier;
        this.plateDurability = plateDurability;
        this.plateToughness = plateToughness;
        this.trimExtraDurability = trimExtraDurability;
        this.coreTraits = coreTraits == null ? new String[0] : coreTraits;
        this.otherTraits = otherTraits == null ? new String[0] : otherTraits;
        this.sourceMod = sourceMod;
    }

    public boolean isCastableMetal() {
        return this.castFluid != null && !this.castFluid.isEmpty();
    }

    public boolean hasMetallicSheen() {
        return "_contrast".equals(this.texVariant) || this.isCastableMetal();
    }

    public String getLocalizedName(boolean chinese) {
        return chinese ? this.cnName : this.enName;
    }

    private static int computeSpecular(int baseRgb, String variant, String fluid) {
        if (!"_contrast".equals(variant) && (fluid == null || fluid.isEmpty())) {
            return baseRgb;
        }
        int r = (baseRgb >> 16) & 255;
        int g = (baseRgb >> 8) & 255;
        int b = baseRgb & 255;
        int hr = Math.min(255, r + (int) ((255 - r) * 0.68f));
        int hg = Math.min(255, g + (int) ((255 - g) * 0.68f));
        int hb = Math.min(255, b + (int) ((255 - b) * 0.68f));
        return (hr << 16) | (hg << 8) | hb;
    }
}
