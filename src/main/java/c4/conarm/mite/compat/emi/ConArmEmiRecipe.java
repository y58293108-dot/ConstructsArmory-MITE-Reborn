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
package c4.conarm.mite.compat.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;

import java.util.List;

public final class ConArmEmiRecipe extends BasicEmiRecipe {
    private final List<Text> notes;

    public ConArmEmiRecipe(EmiRecipeCategory category, String path,
                           List<EmiIngredient> inputs, List<EmiIngredient> catalysts,
                           List<EmiStack> outputs, List<Text> notes) {
        super(category, new ResourceLocation("conarm", path), 152,
                8 + 20 * Math.max(1, (inputs.size() + catalysts.size() + 3) / 4) + 10 * notes.size());
        this.inputs.addAll(inputs);
        this.catalysts.addAll(catalysts);
        this.outputs.addAll(outputs);
        this.notes = notes;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int idx = 0;
        for (EmiIngredient in : this.inputs) {
            widgets.addSlot(in, 4 + (idx % 4) * 19, 3 + (idx / 4) * 20);
            idx++;
        }
        for (EmiIngredient cat : this.catalysts) {
            widgets.addSlot(cat, 4 + (idx % 4) * 19, 3 + (idx / 4) * 20)
                    .catalyst(true)
                    .appendTooltip(Text.literal("所需设施 / 铸模"));
            idx++;
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 86, 4);
        for (int i = 0; i < this.outputs.size(); i++) {
            widgets.addSlot(this.outputs.get(i), 118, 3 + i * 20).recipeContext(this);
        }
        int ny = 6 + 20 * Math.max(1, (idx + 3) / 4);
        for (Text note : this.notes) {
            widgets.addText(note, 4, ny, 0x404040, false);
            ny += 10;
        }
    }
}
