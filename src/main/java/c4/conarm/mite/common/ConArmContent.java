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

import com.google.common.eventbus.Subscribe;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.ServerPlayer;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.LanguageResourceReloadEvent;
import net.xiaoyu233.fml.reload.event.PlayerLoggedInEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import net.xiaoyu233.fml.reload.event.TileEntityRegisterEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;
import slimeknights.tconstruct.mite.common.TinkerContent;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ConArmContent {
    public static final String MOD_ID = "conarm";
    public static final String[] PART_KEYS = new String[]{
            "helmet_core", "chest_core", "leggings_core", "boots_core",
            "armor_plate", "armor_trim", "polishing_kit"
    };
    public static final String[] PART_CN_NAMES = new String[]{
            "头盔基底", "胸甲基底", "护腿基底", "靴子基底",
            "护甲板", "护甲夹板", "抛光工具"
    };
    public static final String[] PART_EN_NAMES = new String[]{
            "Helmet Core", "Chestplate Core", "Leggings Core", "Boots Core",
            "Armor Plate", "Armor Trim", "Polishing Kit"
    };
    public static final int[] PART_INGOT_COSTS = new int[]{4, 6, 5, 4, 3, 1, 2};

    // Blocks
    public static BlockArmorWorktable armorStation;
    public static BlockArmorWorktable armorForge;
    public static BlockSoftObsidian softObsidian;

    // 4 Modular Armors
    public static ItemTinkersArmor helmet;
    public static ItemTinkersArmor chestplate;
    public static ItemTinkersArmor leggings;
    public static ItemTinkersArmor boots;

    // 7 Armor Parts & Polishing Kit
    public static ItemArmorPart helmetCore;
    public static ItemArmorPart chestCore;
    public static ItemArmorPart leggingsCore;
    public static ItemArmorPart bootsCore;
    public static ItemArmorPart armorPlate;
    public static ItemArmorPart armorTrim;
    public static ItemArmorPart polishingKit;
    public static final Map<String, ItemArmorPart> PARTS_BY_KEY = new LinkedHashMap<>();

    // 7 Patterns (Stencils), 7 Clay Casts, 7 Permanent Metal Casts
    public static final Map<String, ItemArmorMold> PATTERNS = new LinkedHashMap<>();
    public static final Map<String, ItemArmorMold> CLAY_CASTS = new LinkedHashMap<>();
    public static final Map<String, ItemArmorMold> METAL_CASTS = new LinkedHashMap<>();
    public static final List<ItemArmorMold> PATTERN_LIST = new ArrayList<>();

    // Book & Modifier / Traveler's Accessory Items
    public static ItemConArmMat armoryBook;
    public static ItemConArmMat resistMat;
    public static ItemConArmMat resistMatFire;
    public static ItemConArmMat resistMatBlast;
    public static ItemConArmMat resistMatProj;
    public static ItemConArmMat gauntletBase;
    public static ItemConArmMat gauntletAttack;
    public static ItemConArmMat gauntletSpeed;
    public static ItemConArmMat gauntletReach;
    public static ItemConArmMat invisibleInk;
    public static ItemConArmMat frostySoles;
    public static ItemConArmMat travelBeltBase;
    public static ItemConArmMat travelBelt;
    public static ItemConArmMat travelPotion;
    public static ItemConArmMat travelSack;
    public static ItemConArmMat travelGogglesBase;
    public static ItemConArmMat travelGoggles;
    public static ItemConArmMat travelNight;
    public static ItemConArmMat travelSoul;
    public static ItemConArmMat travelCloak;
    public static ItemConArmMat travelSneak;
    public static ItemConArmMat travelSlowfall;

    public static ItemTinkersArmor getArmorBySlot(int armorType) {
        switch (armorType) {
            case 0: return helmet;
            case 1: return chestplate;
            case 2: return leggings;
            default: return boots;
        }
    }

    public static ItemArmorPart getPartByKey(String key) {
        return PARTS_BY_KEY.get(key);
    }

    public static synchronized void ensureBlocksInitialized() {
        if (armorStation != null) return;
        armorStation = new BlockArmorWorktable(IdUtil.getNextBlockID(), false);
        armorForge = new BlockArmorWorktable(IdUtil.getNextBlockID(), true);
        softObsidian = new BlockSoftObsidian(IdUtil.getNextBlockID());
    }

    private static void regItemBlock(ItemRegistryEvent event, Block block) {
        event.registerItemBlock(MOD_ID, block);
        Item ib = Item.itemsList[block.blockID];
        if (ib != null) {
            ib.setCraftingDifficultyAsComponent(1.0f);
        }
    }

    @Subscribe
    public void onTileRegistry(TileEntityRegisterEvent event) {
        event.register(TileArmorWorktable.class, "conarm:armor_worktable");
    }

    @Subscribe
    public void onItemRegistry(ItemRegistryEvent event) {
        // Register all 3 blocks ONLY via 2-arg registerItemBlock(MOD_ID, block) so WriteLockField blockNamespace
        // is locked once cleanly and custom block textures (conarm:armorstation_*, conarm:soft_obsidian_0) stay intact!
        ensureBlocksInitialized();
        regItemBlock(event, armorStation);
        regItemBlock(event, armorForge);
        regItemBlock(event, softObsidian);

        // 4 Modular Armors
        helmet = (ItemTinkersArmor) event.register(MOD_ID, "conarm:helmet/core", "conarm.helmet", new ItemTinkersArmor(IdUtil.getNextItemID(), 0));
        chestplate = (ItemTinkersArmor) event.register(MOD_ID, "conarm:chestplate/core", "conarm.chestplate", new ItemTinkersArmor(IdUtil.getNextItemID(), 1));
        leggings = (ItemTinkersArmor) event.register(MOD_ID, "conarm:leggings/core", "conarm.leggings", new ItemTinkersArmor(IdUtil.getNextItemID(), 2));
        boots = (ItemTinkersArmor) event.register(MOD_ID, "conarm:boots/core", "conarm.boots", new ItemTinkersArmor(IdUtil.getNextItemID(), 3));

        // 7 Parts
        PARTS_BY_KEY.clear();
        helmetCore = regPart(event, "helmet_core", "头盔基底", "Helmet Core", 4, 0, 0);
        chestCore = regPart(event, "chest_core", "胸甲基底", "Chestplate Core", 6, 0, 1);
        leggingsCore = regPart(event, "leggings_core", "护腿基底", "Leggings Core", 5, 0, 2);
        bootsCore = regPart(event, "boots_core", "靴子基底", "Boots Core", 4, 0, 3);
        armorPlate = regPart(event, "armor_plate", "护甲板", "Armor Plate", 3, 1, -1);
        armorTrim = regPart(event, "armor_trim", "护甲夹板", "Armor Trim", 1, 2, -1);
        polishingKit = regPart(event, "polishing_kit", "抛光工具", "Polishing Kit", 2, 3, -1);

        // Stencils, Clay Casts, Permanent Metal Casts
        PATTERNS.clear();
        CLAY_CASTS.clear();
        METAL_CASTS.clear();
        PATTERN_LIST.clear();
        for (int i = 0; i < PART_KEYS.length; i++) {
            String k = PART_KEYS[i];
            String cn = PART_CN_NAMES[i];
            int cost = PART_INGOT_COSTS[i];
            ItemArmorMold pat = (ItemArmorMold) event.register(MOD_ID, "conarm:patterns/" + k, "conarm." + k + "_pattern",
                    new ItemArmorMold(IdUtil.getNextItemID(), ItemArmorMold.KIND_PATTERN, k, cn, cost));
            ItemArmorMold clay = (ItemArmorMold) event.register(MOD_ID, "conarm:clay_casts/" + k, "conarm." + k + "_clay_cast",
                    new ItemArmorMold(IdUtil.getNextItemID(), ItemArmorMold.KIND_CLAY_CAST, k, cn, cost));
            ItemArmorMold cast = (ItemArmorMold) event.register(MOD_ID, "conarm:casts/" + k, "conarm." + k + "_cast",
                    new ItemArmorMold(IdUtil.getNextItemID(), ItemArmorMold.KIND_METAL_CAST, k, cn, cost));
            PATTERNS.put(k, pat);
            CLAY_CASTS.put(k, clay);
            METAL_CASTS.put(k, cast);
            PATTERN_LIST.add(pat);
        }

        // Manual Book & All Modifier / Accessory Items
        armoryBook = regMat(event, "book", "book", "盔甲锻造手册", "每个护甲工匠的必备指南\nby C4", true, 1);
        resistMat = regMat(event, "resist_mat", "modifiers/resist_mat", "防护强化大板", "在盔甲装配台赋予【保护强化】", false, 16);
        resistMatFire = regMat(event, "resist_mat_fire", "modifiers/resist_mat_fire", "防火强化大板", "在盔甲装配台赋予【火焰保护】", false, 16);
        resistMatBlast = regMat(event, "resist_mat_blast", "modifiers/resist_mat_blast", "防爆强化大板", "在盔甲装配台赋予【爆炸保护】", false, 16);
        resistMatProj = regMat(event, "resist_mat_proj", "modifiers/resist_mat_proj", "防射强化大板", "在盔甲装配台赋予【弹射物保护】", false, 16);
        gauntletBase = regMat(event, "gauntlet_mat", "modifiers/gauntlet_mat", "基础护手", "用于合成为力量、轻巧或灵性护手", false, 16);
        gauntletAttack = regMat(event, "gauntlet_mat_attack", "modifiers/gauntlet_mat_attack", "力量护手", "胸甲强化：提高近战攻击伤害", false, 16);
        gauntletSpeed = regMat(event, "gauntlet_mat_speed", "modifiers/gauntlet_mat_speed", "轻巧护手", "胸甲强化：提升挖掘与挥击速度", false, 16);
        gauntletReach = regMat(event, "gauntlet_mat_reach", "modifiers/gauntlet_mat_reach", "灵性护手", "胸甲强化：提升战利品吸附与交互半径", false, 16);
        invisibleInk = regMat(event, "invisible_ink", "modifiers/invisible_ink", "隐形墨水", "隐藏3D护甲渲染模型（不消耗强化槽）", false, 16);
        frostySoles = regMat(event, "frosty_soles", "modifiers/frosty_soles", "冰霜鞋底", "靴子强化：水面结冰，岩浆凝结为不稳定黑曜石", false, 16);

        travelBeltBase = regMat(event, "travel_belt_base", "accessories/travel_belt", "旅行者腰带（基础）", "用于制作存储腰带或酿造药水腰带", false, 1);
        travelBelt = regMat(event, "travel_belt", "accessories/travel_belt", "旅行者腰带（存储）", "护腿配饰：按 Z 键一键切换第二套9格快捷栏", false, 1);
        travelPotion = regMat(event, "travel_potion", "accessories/travel_belt", "旅行者腰带（酿造）", "护腿配饰：按 P 键打开7格随身药水腰带", false, 1);
        travelSack = regMat(event, "travel_sack", "accessories/travel_sack", "旅行者背包", "胸甲配饰：按 B 键打开27格随身行囊", false, 1);
        travelGogglesBase = regMat(event, "travel_goggles_base", "accessories/travel_goggles", "旅行者护目镜（基础）", "用于制作远眺、夜视或灵魂窥视护目镜", false, 1);
        travelGoggles = regMat(event, "travel_goggles", "accessories/travel_goggles", "旅行者护目镜（远眺）", "头盔配饰：按住 C 键启用光学望远缩放", false, 1);
        travelNight = regMat(event, "travel_night", "accessories/travel_goggles", "旅行者护目镜（夜视）", "头盔配饰：按 G 键开关夜视仪", false, 1);
        travelSoul = regMat(event, "travel_soul", "accessories/travel_goggles", "旅行者护目镜（灵魂窥视）", "头盔配饰：按 G 键感应周围敌对生物灵魂轨迹", false, 1);
        travelCloak = regMat(event, "travel_cloak", "accessories/travel_cloak", "旅行者披风（基础）", "用于制作隐身披风或缓落披风", false, 1);
        travelSneak = regMat(event, "travel_sneak", "accessories/travel_cloak", "旅行者披风（隐身）", "胸甲配饰：潜行且开启(G键)时隐身", false, 1);
        travelSlowfall = regMat(event, "travel_slowfall", "accessories/travel_cloak", "旅行者披风（缓落）", "胸甲配饰：空中缓慢滑翔降落并免疫摔落伤害", false, 1);

        // Register all 7 armor stencils, Part Builder recipes & Smeltery casting handlers with TConstruct 2!
        TConstruct2Bridge.registerWithTConstruct2();
    }

    private static ItemArmorPart regPart(ItemRegistryEvent ev, String key, String cn, String en, int cost, int role, int coreSlot) {
        ItemArmorPart p = new ItemArmorPart(IdUtil.getNextItemID(), key, cn, en, cost, role, coreSlot);
        ev.register(MOD_ID, "conarm:parts/" + key, "conarm." + key, p);
        PARTS_BY_KEY.put(key, p);
        return p;
    }

    private static ItemConArmMat regMat(ItemRegistryEvent ev, String key, String tex, String cn, String tip, boolean book, int stack) {
        ItemConArmMat it = new ItemConArmMat(IdUtil.getNextItemID(), key, tex, cn, tip, book, stack);
        ev.register(MOD_ID, "conarm:" + tex, "conarm." + key, it);
        return it;
    }

    @Subscribe
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onLanguageReload(LanguageResourceReloadEvent event) {
        String raw = event.getLanguageKey();
        String lang = (raw == null || raw.toLowerCase().contains("zh")) ? "zh_CN" : "en_US";
        String path = "/assets/conarm/lang/" + lang + ".lang";
        try (InputStream is = ConArmContent.class.getResourceAsStream(path)) {
            if (is == null) return;
            Map map = event.getTranslation();
            Map stMap = resolveStringTranslateMap();
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq > 0) {
                    String k = line.substring(0, eq).trim();
                    String v = line.substring(eq + 1).replace("\\n", "\n");
                    map.put(k, v);
                    if (stMap != null) stMap.put(k, v);
                }
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings("rawtypes")
    private static Map resolveStringTranslateMap() {
        try {
            net.minecraft.StringTranslate inst = null;
            for (java.lang.reflect.Field f : net.minecraft.StringTranslate.class.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == net.minecraft.StringTranslate.class) {
                    f.setAccessible(true);
                    inst = (net.minecraft.StringTranslate) f.get(null);
                    break;
                }
            }
            if (inst != null) {
                for (java.lang.reflect.Field f : net.minecraft.StringTranslate.class.getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        return (Map) f.get(inst);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    @Subscribe
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null || armoryBook == null) return;
        if (((Object) player) instanceof IConArmPlayer) {
            net.minecraft.NBTTagCompound tag = ((IConArmPlayer) (Object) player).conarm$getPersistTag();
            if (!tag.getBoolean("conarm_given_book")) {
                tag.setBoolean("conarm_given_book", true);
                player.inventory.addItemStackToInventoryOrDropIt(new ItemStack(armoryBook, 1));
            }
        }
    }

    private static void ensureIngredientDifficulty(Object... inputs) {
        if (inputs == null) return;
        for (Object o : inputs) {
            Item it = null;
            ItemStack st = null;
            if (o instanceof Item) {
                it = (Item) o;
                st = new ItemStack(it, 1, 0);
            } else if (o instanceof Block) {
                it = Item.itemsList[((Block) o).blockID];
                if (it != null) st = new ItemStack(it, 1, 0);
            } else if (o instanceof ItemStack) {
                st = (ItemStack) o;
                it = st.getItem();
            }
            if (it != null && st != null && st.getCraftingDifficultyAsComponent() < 0.0f
                    && it.getLowestCraftingDifficultyToProduce() == Float.MAX_VALUE) {
                it.setCraftingDifficultyAsComponent(25.0f);
            }
        }
    }

    private static void addShaped(RecipeRegistryEvent event, ItemStack out, boolean includeDiff, Object... inputs) {
        ensureIngredientDifficulty(inputs);
        event.registerShapedRecipe(out, includeDiff, inputs);
    }

    private static void addShapeless(RecipeRegistryEvent event, ItemStack out, boolean includeDiff, Object... inputs) {
        ensureIngredientDifficulty(inputs);
        event.registerShapelessRecipe(out, includeDiff, inputs);
    }

    @Subscribe
    public void onRecipeRegistry(RecipeRegistryEvent event) {
        // RecipeRegistryEvent runs AFTER ItemRegistryEvent completes for all mods, so TinkerContent items & ItemBlocks are guaranteed ready!
        Item ticBlankPattern = TinkerContent.blankPattern;
        Block ticSearedBricks = TinkerContent.searedBricksBlock;

        // 1. Armory Book: Book + TConstruct 2 Blank Pattern + Leather (or Book + Leather + Stick)
        if (ticBlankPattern != null) {
            addShapeless(event, new ItemStack(armoryBook, 1), true, Item.book, ticBlankPattern, Item.leather);
        }
        addShapeless(event, new ItemStack(armoryBook, 1), true, Item.book, Item.leather, Item.stick);

        // 2. Armor Patterns (Stencils): carvable directly in TConstruct 2 Stencil Table, OR Blank Pattern + Leather -> Helmet Core Pattern + cycling!
        ItemArmorMold firstPat = PATTERN_LIST.get(0);
        if (ticBlankPattern != null) {
            addShapeless(event, new ItemStack(firstPat, 1), true, ticBlankPattern, Item.leather);
        }
        addShaped(event, new ItemStack(firstPat, 1), true, "PS", "SP", 'P', Block.planks, 'S', Item.stick);
        for (int i = 0; i < PATTERN_LIST.size(); i++) {
            ItemArmorMold cur = PATTERN_LIST.get(i);
            ItemArmorMold next = PATTERN_LIST.get((i + 1) % PATTERN_LIST.size());
            addShapeless(event, new ItemStack(next, 1), false, cur);
        }

        // 3. Armor Station (盔甲组装台)
        if (ticBlankPattern != null) {
            addShaped(event, new ItemStack(armorStation, 1), true,
                    " P ", "PWP", " P ", 'P', ticBlankPattern, 'W', Block.planks);
        }
        addShaped(event, new ItemStack(armorStation, 1), true,
                " L ", "PWP", " P ", 'L', Item.leather, 'P', firstPat, 'W', Block.planks);

        // 4. Armor Forge (盔甲装配台): craftable with TConstruct 2 Seared Bricks + Vanilla MITE or TiC2/Custom Alloy Blocks!
        Block topBrick = ticSearedBricks != null ? ticSearedBricks : Block.stoneBrick;
        Block[] forgeBlocks = new Block[]{
                Block.blockIron, Block.blockCopper, Block.blockSilver, Block.blockGold,
                Block.blockAncientMetal, Block.blockMithril, Block.blockAdamantium
        };
        for (Block mb : forgeBlocks) {
            if (mb != null) {
                addShaped(event, new ItemStack(armorForge, 1), true,
                        "BBB", "MAM", "M M", 'B', topBrick, 'A', armorStation, 'M', mb);
            }
        }
        for (Block ab : TinkerContent.ALLOY_BLOCKS.values()) {
            if (ab != null && Item.itemsList[ab.blockID] != null) {
                addShaped(event, new ItemStack(armorForge, 1), true,
                        "BBB", "MAM", "M M", 'B', topBrick, 'A', armorStation, 'M', ab);
            }
        }
        if (ticSearedBricks != null) {
            addShaped(event, new ItemStack(armorForge, 1), true,
                    "BBB", "MAM", "M M", 'B', Block.stoneBrick, 'A', armorStation, 'M', Block.blockIron);
        }

        // 5. All Original ConArm Modifier & Traveler's Accessory Crafting Recipes (adapted to MITE 1.6.4 items!)
        addShaped(event, new ItemStack(resistMat, 1), true,
                "OIO", "IPI", "OIO", 'O', Block.obsidian, 'I', Item.ingotIron, 'P', Item.paper);
        addShaped(event, new ItemStack(resistMatFire, 1), true,
                "OBO", "BRB", "OBO", 'O', Block.obsidian, 'B', Item.magmaCream, 'R', resistMat);
        addShaped(event, new ItemStack(resistMatBlast, 1), true,
                "OBO", "BRB", "OBO", 'O', Block.obsidian, 'B', Block.brick, 'R', resistMat);
        addShaped(event, new ItemStack(resistMatProj, 1), true,
                "OFO", "FRF", "OFO", 'O', Block.obsidian, 'F', Item.arrowFlint, 'R', resistMat);

        addShaped(event, new ItemStack(gauntletBase, 1), true,
                "  I", "ILI", " II", 'I', Item.ingotIron, 'L', Item.leather);
        addShaped(event, new ItemStack(gauntletAttack, 1), true,
                "QQQ", "QGQ", "QQQ", 'Q', Block.blockNetherQuartz, 'G', gauntletBase);
        addShaped(event, new ItemStack(gauntletSpeed, 1), true,
                "RRR", "RGR", "RRR", 'R', Block.blockRedstone, 'G', gauntletBase);
        addShaped(event, new ItemStack(gauntletReach, 1), true,
                "LEL", "EGE", "LEL", 'L', Block.blockLapis, 'E', Item.enderPearl, 'G', gauntletBase);

        addShapeless(event, new ItemStack(invisibleInk, 1), true,
                Item.glassBottle, new ItemStack(Item.dyePowder, 1, 4), Item.fermentedSpiderEye, Item.glowstone);
        addShaped(event, new ItemStack(frostySoles, 1), true,
                "I I", "L L", 'I', Block.ice, 'L', Block.waterlily);

        addShaped(event, new ItemStack(travelBeltBase, 1), true,
                " S ", "LLL", " I ", 'S', Item.silk, 'L', Item.leather, 'I', Item.ingotIron);
        addShaped(event, new ItemStack(travelBelt, 1), true,
                "CBC", 'C', Block.chest, 'B', travelBeltBase);
        addShapeless(event, new ItemStack(travelPotion, 1), true,
                travelBeltBase, Item.brewingStand);

        addShaped(event, new ItemStack(travelSack, 1), true,
                "SLS", "GCG", "LLL", 'S', Item.silk, 'L', Item.leather, 'G', Item.ingotGold, 'C', Block.chest);

        addShaped(event, new ItemStack(travelGogglesBase, 1), true,
                "LSL", "GLG", 'L', Item.leather, 'S', Item.silk, 'G', Block.thinGlass);
        addShaped(event, new ItemStack(travelGoggles, 1), true,
                "GBG", 'G', Block.glass, 'B', travelGogglesBase);
        addShaped(event, new ItemStack(travelNight, 1), true,
                " C ", "EBE", " G ", 'C', Item.goldenCarrot, 'E', Item.spiderEye, 'B', travelGogglesBase, 'G', Item.glowstone);
        addShaped(event, new ItemStack(travelSoul, 1), true,
                " T ", "GBG", " T ", 'T', Item.ghastTear, 'G', Block.slowSand, 'B', travelGogglesBase);

        addShaped(event, new ItemStack(travelCloak, 1), true,
                "LWL", "LWL", "L L", 'L', Item.leather, 'W', Block.cloth);
        addShaped(event, new ItemStack(travelSneak, 1), true,
                "GEG", "ICI", "GIG", 'G', Item.fermentedSpiderEye, 'E', Item.enderPearl, 'I', invisibleInk, 'C', travelCloak);
        addShaped(event, new ItemStack(travelSlowfall, 1), true,
                "FSF", "FCF", "FEF", 'F', Item.feather, 'S', Item.slimeBall, 'C', travelCloak, 'E', Item.enderPearl);
    }
}
