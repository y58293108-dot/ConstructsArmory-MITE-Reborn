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

import net.minecraft.Block;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.World;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ArmorTraits {
    public static final class TraitInfo {
        public final String id;
        public final String cnName;
        public final String enName;
        public final String cnDesc;
        public final int color;

        public TraitInfo(String id, String cnName, String enName, String cnDesc, int color) {
            this.id = id;
            this.cnName = cnName;
            this.enName = enName;
            this.cnDesc = cnDesc;
            this.color = color;
        }
    }

    private static final Map<String, TraitInfo> REGISTRY = new LinkedHashMap<>();

    static {
        reg("ecological", "生态", "Ecological", "自然再生：穿戴时缓慢自我修复耐久", 0x74B72E);
        reg("cheapskate", "吝啬", "Cheapskate", "石质基底：最大耐久略降，但维修效率提升25%", 0x999999);
        reg("cheap", "廉价", "Cheap", "简易修补：每次维修额外恢复25%耐久度", 0xAAAAAA);
        reg("magnetic", "磁性 I", "Magnetic I", "受击激发磁场，吸引附近掉落物品", 0xCCCCCC);
        reg("magnetic2", "磁性 II", "Magnetic II", "强力磁场：更大范围自动吸附周围战利品", 0xE0E0E0);
        reg("mundane", "平庸 I", "Mundane I", "朴实防具：对无护甲目标或低阶攻击额外减伤", 0x787878);
        reg("mundane2", "平庸 II", "Mundane II", "强化平庸：无视花哨招式，近战基础减伤提升", 0x696969);
        reg("spiny", "多刺", "Spiny", "荆棘仙人掌：近战攻击你的敌人受到穿刺反伤", 0x00A10F);
        reg("calcic", "钙质", "Calcic", "受击吸收钙质强化骨骼，周期性获得生命恢复", 0xEDE6BF);
        reg("skeletal", "骨质", "Skeletal", "坚硬骨板：提供额外 +1.0 护甲韧性", 0xE5DEC9);
        reg("duritae", "坚韧不拔", "Duritae", "黑曜石晶格：损耗耐久时有30%概率免除消耗", 0x7E3FF2);
        reg("aridiculous", "炽热适应", "Aridiculous", "下界与炎热干燥群系获得额外防护与回血", 0xD85A38);
        reg("infernal", "炼狱", "Infernal", "对非下界生物伤害减免15%，降低火焰伤害", 0xB84F4F);
        reg("bouncy", "弹力", "Bouncy", "史莱姆缓冲：大幅减免摔落伤害并向上弹起", 0x82C873);
        reg("slimey_green", "绿黏滑", "Slimey", "受击给攻击者施加黏液迟缓效果", 0x72C863);
        reg("slimey_blue", "蓝黏滑", "Blue Slimey", "受击给攻击者施加迟缓与挖掘疲劳", 0x74C8C7);
        reg("writable1", "书写 I", "Writable I", "纸质夹层：额外增加 +1 强化槽位", 0xF5F5F5);
        reg("writable2", "书写 II", "Writable II", "纸质基底：额外增加 +2 强化槽位", 0xFFFFFF);
        reg("featherweight", "轻如鸿毛", "Featherweight", "钴制轻甲：提升移速并降低跳跃饥饿消耗", 0x2882D4);
        reg("lightweight", "轻巧", "Lightweight", "轻量化甲片：移动速度提升", 0x4CA3F5);
        reg("subterranean", "地底潜行", "Subterranean", "Y<40深层地底探索时50%概率不消耗护甲耐久", 0xD14210);
        reg("petravidity", "嗜石", "Petravidity", "身处岩石地底时缓慢吸收石质修复护甲耐久", 0xE56A28);
        reg("vengeful", "复仇", "Vengeful", "玛玉灵怒火：受击时赋予自身力量并对敌人施加虚弱", 0xA93DF5);
        reg("prideful", "傲慢", "Prideful", "满血状态下额外获得 +20% 护甲减伤", 0xC66BFF);
        reg("ambitious", "雄心", "Ambitious", "铜耀进取：拾取与战斗经验收益提升15%", 0xED9F07);
        reg("dense", "致密", "Dense", "青铜致密：剩余耐久越低，免除耐久损耗概率越高", 0xE3BD68);
        reg("indomitable", "不屈", "Indomitable", "坚毅不倒：护甲保护提高10%并降低受击击退", 0xFFA7E9);
        reg("steady", "稳重", "Steady", "精钢重甲：大幅抵抗怪物击退冲击", 0x9E9E9E);
        reg("baconlicious", "培根飘香", "Baconlicious", "受击时小概率掉落香喷喷的熟猪排", 0xF0A8A4);
        reg("tasty", "美味", "Tasty", "极度饥饿时自动消耗少量护甲耐久回复饱食度", 0xF5B5B2);
        reg("blessed", "神圣祝福", "Blessed", "MITE银光：对亡灵额外+1.5保护并虚弱攻击你的亡灵", 0xD8F0F8);
        reg("voltaic", "伏打雷击", "Voltaic", "蓄积受击电荷，满载时电击周围近战攻击者", 0xFDF55F);
        // MITE / MITE-ITE / MITE-ITF-Reborn Progression Traits
        reg("ancient_wisdom", "远古睿智", "Ancient Wisdom", "MITE远古金属：经验收益+20%，基底额外+1强化槽", 0xC8B575);
        reg("arcane_aegis", "奥术庇护", "Arcane Aegis", "MITE秘银：魔法/女巫/凋零伤害减免25%并提升移速", 0x7CE3F7);
        reg("adamant", "金刚不坏", "Adamant", "MITE艾德曼：免疫岩浆酸蚀，重击伤害-20%，耐久损耗-35%", 0xB83248);
        reg("radiance", "曜光神圣", "Radiance", "匠魂光辉合金：灼烧并致盲来犯亡灵，光照下自愈耐久", 0xFFF2A6);
        reg("corrosive_ward", "抗蚀镀层", "Corrosive Ward", "ITF镍金：100%免疫史莱姆、软泥怪与胃蛋白酶酸液腐蚀护甲！", 0xB8C4B8);
        reg("refractory", "耐熔重甲", "Refractory", "ITF钨金：无视火焰与岩浆损伤，额外+1.5护甲韧性", 0x6A7585);
        reg("godforged", "神铸乌鲁", "Godforged", "ITF乌鲁：抵御穿透与魔法，受重击雷霆反击，基底+1强化槽", 0x9B88C4);
        reg("kinetic_absorb", "动能吸收", "Kinetic Absorb", "ITE振金：吸收冲击动能并在满载时震飞强敌，基底+1强化槽", 0x9B59FF);
        reg("sacred_ward", "神圣驱邪", "Sacred Ward", "ITF神圣远古金属：迟缓亡灵攻击者，受击概率触发再生", 0xF2DC8C);
        reg("resonant_echo", "谐振回响", "Resonant Echo", "ITF伪振金：20%概率将近战冲击反弹回攻击者", 0x8A63D2);
        reg("thermal_coat", "御寒毛皮", "Thermal Coat", "ITF狼皮：抵御寒冷群系冻伤，降低低温饥饿消耗", 0xB5ACA0);
        reg("glacial_chill", "凛冬寒气", "Glacial Chill", "ITF寒冰：冻结攻击者，并缓解炎热群系下界口渴消耗", 0x9FD8FF);
                reg("absorbent", "吸水柔韧", "Absorbent", "海绵内衬：减轻溺水与酸液伤害，入水缓冲", 0xCACA4E);
        // 5 Custom MITE Special Alloy Armor Traits!
        reg("holy_eclipse_armor", "辉银净蚀甲", "Holy Eclipse Ward", "【辉银】对来犯亡灵/尸妖/暗影反射银质圣光伤害，自动净化失明与虚弱", 0xDDF6FF);
        reg("astral_conduit_armor", "奥术亲和甲", "Astral Conduit", "【奥利哈刚】任意单部件即额外赋予 +2 免费护甲强化槽，降低30%饥饿消耗", 0x6FFFE9);
        reg("hellfire_carapace_armor", "熔火淬炼甲", "Hellfire Carapace", "【熔岩钢】免疫火焰岩浆销毁，点燃近战攻击者并汲取生命恢复穿戴者", 0xC8281E);
        reg("spatial_aegis_armor", "引力破甲甲", "Spatial Aegis", "【钴钢】6格自动吸附战利品，受击20%概率触发次元相位减免50%伤害", 0x3D6BFF);
        // --- 6 Twilight Forest (暮色森林) Native Armor Traits ---
        reg("twilight_vitalroot_armor", "暮色生机甲", "Vital Root", "【铁木】森林生机缓慢自愈护甲耐久，并提升抗击退能力", 0x83764B);
        reg("twilight_synergy_armor", "锋叶灵韵甲", "Synergy", "【钢叶】快捷栏携带钢叶时无消耗自动滋养修复护甲耐久", 0x5E9648);
        reg("twilight_stalwart_armor", "幻影坚甲", "Stalwart", "【骑士金属】受近战重击反射穿刺尖刺伤害，并赋予短暂抗性提升", 0xA3B391);
        reg("twilight_fiery_armor", "炽血炎甲", "Twilit Flame", "【炽铁】免疫岩浆与火焰烧毁，被近战攻击时引燃攻击者6秒", 0xFF8C1A);
        reg("twilight_naga_armor", "蛇鳞迅捷", "Serpent Scale", "【娜迦鳞片】弹射物伤害减免20%，受击触发蛇影疾行移速加成", 0x3E742B);
        reg("twilight_yeti_armor", "雪怪霜甲", "Yeti Chill", "【雪怪毛皮】被近战攻击时冻结敌人施加迟缓II (5秒)，自动扑灭火焰", 0x7BA4E0);
        reg("singularity_aegis_armor", "泰坦重击甲", "Singularity Aegis", "【泰坦金】免酸免岩浆+50%免损耐久，受重击爆发星核冲击波以银魔真伤震退群敌", 0xB833FF);
    }

    private static void reg(String id, String cn, String en, String desc, int color) {
        REGISTRY.put(id, new TraitInfo(id, cn, en, desc, color));
    }

    public static TraitInfo get(String id) {
        return REGISTRY.get(id);
    }

    public static Map<String, TraitInfo> all() {
        return REGISTRY;
    }

    /** True if armor has complete immunity to MITE/ITF Slime/Ooze pepsin & acid corrosion! */
    public static boolean isImmuneToAcidAndSlime(ItemStack stack) {
        if (stack == null || ArmorBuilder.isBroken(stack)) return false;
        List<String> tr = ArmorBuilder.getTraits(stack);
        return tr.contains("corrosive_ward") || tr.contains("holy_eclipse_armor") || tr.contains("singularity_aegis_armor")
                || tr.contains("adamant") || tr.contains("godforged") || tr.contains("kinetic_absorb");
    }

    /** True if armor is immune to fire & lava item destruction. */
    public static boolean isImmuneToLava(ItemStack stack) {
        if (stack == null) return false;
        List<String> tr = ArmorBuilder.getTraits(stack);
        return tr.contains("adamant") || tr.contains("refractory") || (tr.contains("hellfire_carapace_armor") || tr.contains("twilight_fiery_armor")) || tr.contains("singularity_aegis_armor")
                || tr.contains("godforged") || tr.contains("kinetic_absorb")
                || ArmorBuilder.getModifierLevel(stack, "fire_resistant_armor") > 0;
    }

    /** Situational extra MITE protection points from traits & modifiers against a specific DamageSource. */
    public static float getBonusMiteProtection(ItemStack stack, DamageSource src, EntityLivingBase wearer) {
        // When src == null (MITE Inventory / HUD white-board armor rating), return 0.0f so HUD matches exact MITE tier!
        if (stack == null || src == null || ArmorBuilder.isBroken(stack)) return 0.0f;
        float bonus = 0.0f;
        List<String> tr = ArmorBuilder.getTraits(stack);

        if (tr.contains("indomitable")) {
            bonus += ArmorBuilder.getBaseMiteProtection(stack) * 0.06f;
        }
        if (tr.contains("prideful") && wearer != null && wearer.getHealth() >= wearer.getMaxHealth() - 0.5f) {
            bonus += 0.20f;
        }
        if (tr.contains("mundane") || tr.contains("mundane2")) {
            bonus += tr.contains("mundane2") ? 0.15f : 0.08f;
        }

        Entity attacker = src.getResponsibleEntity();
        if (slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage.isHardcoreTwilightLoaded()
                && attacker != null && slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage.isTwilightBossEntity(attacker)) {
            if (tr.contains("holy_eclipse_armor") || tr.contains("astral_conduit_armor")
                    || tr.contains("hellfire_carapace_armor") || tr.contains("spatial_aegis_armor")
                    || tr.contains("singularity_aegis_armor") || tr.contains("twilight_fiery_armor")) {
                bonus += 0.35f;
            }
        }
        if (attacker != null && attacker.isEntityUndead()) {
            if (tr.contains("blessed")) bonus += 0.35f;
            if (tr.contains("sacred_ward")) bonus += 0.40f;
            if (tr.contains("radiance")) bonus += 0.45f;
        }
        if (src.hasMagicAspect() || src.isPoison()) {
            if (tr.contains("arcane_aegis")) bonus += 0.40f;
            if (tr.contains("godforged")) bonus += 0.45f;
        }
        if (src.isFireDamage() || src.isLavaDamage()) {
            if (tr.contains("infernal") || tr.contains("aridiculous")) bonus += 0.30f;
            if (tr.contains("refractory")) bonus += 0.50f;
            int fireMod = ArmorBuilder.getModifierLevel(stack, "fire_resistant_armor");
            if (fireMod > 0) bonus += fireMod * 0.25f;
        }
        if (src.isExplosion()) {
            int blastMod = ArmorBuilder.getModifierLevel(stack, "blast_resistant_armor");
            if (blastMod > 0) bonus += blastMod * 0.30f;
        }
        if (src.isArrowDamage() || src.isIndirect()) {
            int projMod = ArmorBuilder.getModifierLevel(stack, "projectile_resistant_armor");
            if (projMod > 0) bonus += projMod * 0.25f;
        }
        if (src.isAcidDamage() || src.isPepsinDamage() || src.isDrowning()) {
            if (tr.contains("absorbent") || tr.contains("corrosive_ward")) bonus += 0.35f;
        }
        return bonus;
    }

    /** Returns durability damage after Reinforced & Trait reductions (0 = completely negated!). */
    public static int modifyDurabilityDamage(ItemStack stack, EntityLivingBase wearer, int amount) {
        if (amount <= 0 || stack == null) return 0;
        int reinf = ArmorBuilder.getModifierLevel(stack, "reinforced_armor");
        if (reinf >= 5) return 0; // Reinforced V = Unbreakable!
        if (reinf > 0 && wearer != null && wearer.worldObj != null) {
            if (wearer.worldObj.rand.nextFloat() < reinf * 0.20f) {
                return 0;
            }
        }
        List<String> tr = ArmorBuilder.getTraits(stack);
        if (wearer != null && wearer.worldObj != null) {
            if (tr.contains("duritae") && wearer.worldObj.rand.nextFloat() < 0.30f) return 0;
            if (tr.contains("singularity_aegis_armor") && wearer.worldObj.rand.nextFloat() < 0.50f) return 0;
            if (tr.contains("adamant") && wearer.worldObj.rand.nextFloat() < 0.35f) return 0;
            if (tr.contains("subterranean") && wearer.posY < 40.0 && wearer.worldObj.rand.nextFloat() < 0.50f) return 0;
            if (tr.contains("dense")) {
                float missingRatio = (float) stack.getItemDamage() / (float) Math.max(1, ArmorBuilder.getMaxDurability(stack));
                if (wearer.worldObj.rand.nextFloat() < missingRatio * 0.60f) return 0;
            }
        }
        return amount;
    }

    /** Reactive combat callbacks when wearer is hit by an entity. */
    public static void onWearerDamaged(ItemStack stack, EntityPlayer player, DamageSource src, float rawAmount) {
        if (stack == null || ArmorBuilder.isBroken(stack) || player == null || player.worldObj.isRemote) return;
        List<String> tr = ArmorBuilder.getTraits(stack);
        Entity attacker = src != null ? src.getResponsibleEntity() : null;
        EntityLivingBase livingAttacker = attacker instanceof EntityLivingBase ? (EntityLivingBase) attacker : null;

        if (livingAttacker != null && livingAttacker != player) {
            if (tr.contains("spiny")) {
                livingAttacker.attackEntityFrom(new net.minecraft.Damage(DamageSource.causeThornsDamage(player), 1.5f + player.worldObj.rand.nextFloat() * 1.5f));
            }
            if (tr.contains("slimey_green") || ArmorBuilder.getModifierLevel(stack, "sticky_armor") > 0) {
                livingAttacker.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
            }
            if (tr.contains("slimey_blue")) {
                livingAttacker.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
                livingAttacker.addPotionEffect(new PotionEffect(Potion.digSlowdown.id, 60, 1));
            }
            if (tr.contains("vengeful")) {
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 80, 0));
                livingAttacker.addPotionEffect(new PotionEffect(Potion.weakness.id, 80, 0));
            }
            if (tr.contains("blessed") && livingAttacker.isEntityUndead()) {
                livingAttacker.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 1));
                livingAttacker.attackEntityFrom(new net.minecraft.Damage(
                        DamageSource.causePlayerDamage(player).setSilverAspect(), 2.5f));
            }
            if (tr.contains("holy_eclipse_armor") && livingAttacker.isEntityUndead()) {
                livingAttacker.addPotionEffect(new PotionEffect(Potion.weakness.id, 120, 1));
                livingAttacker.attackEntityFrom(new net.minecraft.Damage(
                        DamageSource.causePlayerDamage(player).setSilverAspect().setMagicAspect(), 4.5f));
            }
            if ((tr.contains("hellfire_carapace_armor") || tr.contains("twilight_fiery_armor"))) {
                livingAttacker.setFire(5);
                player.heal(1.0f);
            }
            if (tr.contains("singularity_aegis_armor") && rawAmount >= 3.0f) {
                livingAttacker.attackEntityFrom(new net.minecraft.Damage(
                        DamageSource.causePlayerDamage(player).setSilverAspect().setMagicAspect(), 5.5f));
            }
            if (tr.contains("sacred_ward") && livingAttacker.isEntityUndead()) {
                livingAttacker.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1));
                if (player.worldObj.rand.nextFloat() < 0.25f) {
                    player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 0));
                }
            }
            if (tr.contains("radiance") && livingAttacker.isEntityUndead()) {
                livingAttacker.setFire(4);
            }
            if (tr.contains("glacial_chill")) {
                livingAttacker.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 80, 1));
            }
            if (tr.contains("resonant_echo") && player.worldObj.rand.nextFloat() < 0.20f) {
                livingAttacker.attackEntityFrom(new net.minecraft.Damage(DamageSource.causePlayerDamage(player), Math.max(1.5f, rawAmount * 0.25f)));
            }
            if (tr.contains("godforged") && rawAmount >= 4.0f && player.worldObj.rand.nextFloat() < 0.35f) {
                livingAttacker.attackEntityFrom(new net.minecraft.Damage(DamageSource.magic, 4.0f));
                livingAttacker.setFire(3);
            }
            if (tr.contains("voltaic") || tr.contains("kinetic_absorb")) {
                NBTTagCompound d = ArmorBuilder.getData(stack);
                if (d != null) {
                    float charge = d.getFloat("KineticCharge") + rawAmount;
                    if (charge >= 12.0f) {
                        d.setFloat("KineticCharge", 0.0f);
                        float burst = tr.contains("kinetic_absorb") ? 6.0f : 4.0f;
                        livingAttacker.attackEntityFrom(new net.minecraft.Damage(DamageSource.causePlayerDamage(player), burst));
                        double dx = livingAttacker.posX - player.posX;
                        double dz = livingAttacker.posZ - player.posZ;
                        double dist = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                        livingAttacker.addVelocity((dx / dist) * 0.75, 0.35, (dz / dist) * 0.75);
                    } else {
                        d.setFloat("KineticCharge", charge);
                    }
                }
            }
        }

        if (tr.contains("calcic") && player.worldObj.rand.nextFloat() < 0.20f) {
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 50, 0));
        }
        if (tr.contains("baconlicious") && player.worldObj.rand.nextFloat() < 0.04f) {
            EntityItem pork = new EntityItem(player.worldObj, player.posX, player.posY + 0.5, player.posZ, new ItemStack(Item.porkCooked, 1));
            player.worldObj.spawnEntityInWorld(pork);
        }
        if (tr.contains("magnetic") || tr.contains("magnetic2") || tr.contains("spatial_aegis_armor")) {
            double r = (tr.contains("magnetic2") || tr.contains("spatial_aegis_armor")) ? 6.0 : 3.5;
            List<?> items = player.worldObj.getEntitiesWithinAABB(EntityItem.class, player.boundingBox.expand(r, r, r));
            for (Object o : items) {
                EntityItem ei = (EntityItem) o;
                ei.motionX += (player.posX - ei.posX) * 0.15;
                ei.motionY += (player.posY + 0.5 - ei.posY) * 0.15;
                ei.motionZ += (player.posZ - ei.posZ) * 0.15;
            }
        }
    }

    /** Server & client per-tick armor traits and modifiers! */
    public static void onArmorTick(World world, EntityPlayer player, ItemStack stack, int slotIndex) {
        if (stack == null || ArmorBuilder.isBroken(stack)) return;
        List<String> tr = ArmorBuilder.getTraits(stack);
        long time = world.getTotalWorldTime();

        if (!world.isRemote) {
            if (tr.contains("holy_eclipse_armor") && time % 40L == 0L) { player.removePotionEffect(Potion.blindness.id); player.removePotionEffect(Potion.weakness.id); }
            // Ecological self-repair (every 5 seconds, 25% chance)
            if ((tr.contains("ecological") || tr.contains("twilight_vitalroot_armor") || tr.contains("twilight_synergy_armor")) && time % 100L == 0L && stack.getItemDamage() > 0 && world.rand.nextInt(4) == 0) {
                stack.setItemDamage(Math.max(0, stack.getItemDamage() - 1));
            }
            // Petravidity underground stone self-repair
            if (tr.contains("petravidity") && time % 120L == 0L && stack.getItemDamage() > 0) {
                int bx = (int) Math.floor(player.posX);
                int by = (int) Math.floor(player.posY);
                int bz = (int) Math.floor(player.posZ);
                if (world.getBlockId(bx, Math.max(0, by - 1), bz) == Block.stone.blockID) {
                    stack.setItemDamage(Math.max(0, stack.getItemDamage() - 1));
                }
            }
            // Radiance daylight self-repair
            if (tr.contains("radiance") && time % 80L == 0L && stack.getItemDamage() > 0) {
                int bx = (int) Math.floor(player.posX);
                int by = (int) Math.floor(player.posY);
                int bz = (int) Math.floor(player.posZ);
                if (world.getBlockLightValue(bx, Math.max(0, by), bz) >= 11) {
                    stack.setItemDamage(Math.max(0, stack.getItemDamage() - 1));
                }
            }
            // Mending Moss modifier repair (uses player XP / stored mending pool)
            int mendLvl = ArmorBuilder.getModifierLevel(stack, "mending_armor");
            if (mendLvl > 0 && time % 60L == 0L && stack.getItemDamage() > 0 && player.experience > 0) {
                stack.setItemDamage(Math.max(0, stack.getItemDamage() - mendLvl));
                if (world.rand.nextInt(3) == 0) {
                    player.addExperience(-1);
                }
            }
            // Parasitic modifier repair when player is at full HP
            if (ArmorBuilder.getModifierLevel(stack, "parasitic_armor") > 0 && time % 160L == 0L
                    && stack.getItemDamage() > 0 && player.getHealth() >= player.getMaxHealth()) {
                stack.setItemDamage(Math.max(0, stack.getItemDamage() - 2));
            }
            // Tasty trait emergency food restore
            if (tr.contains("tasty") && time % 100L == 0L && player.getFoodStats().getNutrition() < 6
                    && stack.getItemDamage() + 10 < ArmorBuilder.getMaxDurability(stack)) {
                stack.setItemDamage(stack.getItemDamage() + 8);
                player.getFoodStats().addNutrition(2);
            }
            // ITF Glacial Chill: relieves thirst drain in Nether/hot biomes every 12s via ITFEntityPlayer reflection!
            if (tr.contains("glacial_chill") && time % 240L == 0L && world.provider.isHellWorld) {
                try {
                    Method addWater = player.getClass().getMethod("itf$AddWater", int.class);
                    addWater.invoke(player, 1);
                } catch (Throwable ignored) {}
            }
            // Amphibious modifier on helmet: underwater breathing bonus
            if (slotIndex == 0 && ArmorBuilder.getModifierLevel(stack, "amphibious_armor") > 0 && player.isInsideOfMaterial(net.minecraft.Material.water)) {
                if (time % 20L == 0L && player.getAir() < 280) {
                    player.setAir(Math.min(300, player.getAir() + 15));
                }
            }
            // Frostwalker modifier on boots: freezes water -> ice & lava -> soft_obsidian
            if (slotIndex == 3 && ArmorBuilder.getModifierLevel(stack, "frostwalker_armor") > 0 && player.onGround) {
                ArmorModifiers.tickFrostWalker(world, player);
            }
            // Glowing modifier on boots: places torch/glow light or grants dark vision boost in pitch-black caves
            if (slotIndex == 3 && ArmorBuilder.getModifierLevel(stack, "glowing_armor") > 0 && time % 40L == 0L) {
                int bx = (int) Math.floor(player.posX);
                int by = (int) Math.floor(player.posY);
                int bz = (int) Math.floor(player.posZ);
                if (by >= 1 && by < 255 && world.getBlockLightValue(bx, by, bz) < 5) {
                    player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 260, 0));
                }
            }

            // Toggleable Traveler's Goggles & Cloak active effects (G key toggles ToggleActive in ConArmData)
            NBTTagCompound d = ArmorBuilder.getData(stack);
            boolean toggledOn = d == null || !d.hasKey("ToggleActive") || d.getBoolean("ToggleActive");
            if (toggledOn) {
                if (slotIndex == 0 && ArmorBuilder.getModifierLevel(stack, "night_vision_armor") > 0 && time % 40L == 0L) {
                    player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 280, 0));
                }
                if (slotIndex == 1 && ArmorBuilder.getModifierLevel(stack, "travel_sneak_armor") > 0 && player.isSneaking() && time % 20L == 0L) {
                    player.addPotionEffect(new PotionEffect(Potion.invisibility.id, 60, 0));
                }
                if (slotIndex == 1 && ArmorBuilder.getModifierLevel(stack, "travel_slowfall_armor") > 0 && !player.onGround && player.motionY < -0.15) {
                    player.motionY *= 0.62;
                    player.fallDistance = 0.0f;
                }
            }
        }

        // Both sides: Slowfall & Shulkerweight & High Stride & Bouncy fall/step physics
        NBTTagCompound d = ArmorBuilder.getData(stack);
        boolean toggledOn = d == null || !d.hasKey("ToggleActive") || d.getBoolean("ToggleActive");
        if (toggledOn && slotIndex == 1 && ArmorBuilder.getModifierLevel(stack, "travel_slowfall_armor") > 0 && !player.onGround && player.motionY < -0.15) {
            player.motionY *= 0.68;
            player.fallDistance = 0.0f;
        }
        if (ArmorBuilder.getModifierLevel(stack, "shulkerweight_armor") > 0 && player.isSneaking() && player.motionY < -0.1) {
            player.motionY *= 0.75;
            player.fallDistance *= 0.5f;
        }
        if (slotIndex == 3 && ArmorBuilder.getModifierLevel(stack, "high_stride_armor") > 0) {
            if (player.stepHeight < 1.05f) {
                player.stepHeight = 1.06f;
            }
        }
        if (tr.contains("bouncy") && player.fallDistance > 2.5f) {
            player.fallDistance *= 0.2f;
        }
    }
}
