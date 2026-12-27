# Construct's Armory (`ConArm-MITE` v1.7.0) — GNU LGPL v3 核心合规义务逐项核验清单

当您使用、修改或对外分发（含单模组分发或整合包组合分发）`ConArm-MITE` 时，本源码包与构建机制已逐项落实以下 **GNU LGPL v3.0-or-later** 四大核心法律义务：

## 1. 保留版权与许可证声明（已 100% 落实）
- **不得移除原有版权与许可证文本**：
  - 全部 47 个 `.java` 源文件头部均完整保留 `Copyright (C) 2018-2019 C4` 及标准三段式 GNU LGPL v3 许可声明。
  - 原版未删改的许可证原文完整存放在工程根目录（`LICENSE`、`COPYING.LESSER`、`COPYING.GPL3`）及 `src/main/resources/licenses/`（编译后自动随每个 `.jar` 副本一并分发）。
- **每一份副本显著告知**：
  - `COPYRIGHT_AND_MODIFICATION_NOTICE.txt`、`README.md`、`fml.mod.json` 模组描述栏及游戏启动日志（`ConstructsArmoryMite.onInitialize`）均显著声明：本作品使用了 C4 开发的 **Construct's Armory** 库，且该库及其修改受 **GNU LGPL v3.0-or-later** 保护。

## 2. 开源全部修改（已 100% 落实）
- 针对 Minecraft 1.6.4-MITE 与 FishModLoader 3.4 的全部移植代码、Bug 修复、数值平衡调整、3D 护甲渲染适配、Mixin 钩子及 EMI 插件代码（`c4.conarm.mite.*`），全部以 **GNU LGPL v3.0-or-later** 许可证开放，并在每个文件头与 `COPYRIGHT_AND_MODIFICATION_NOTICE.txt` 中标注了明确的修改日期（2026-12）与修改摘要（满足 GPLv3 §5(a) / LGPLv3 §2(a)）。

## 3. 提供完整对应的源代码（Corresponding Source）与重新链接能力（已 100% 落实）
- **完整对应源代码**：本压缩包完整提供了生成 `ConArm-MITE-1.7.0.jar` 所需的全部 Java 源码（`src/main/java/`）、全部贴图与语言资源（`src/main/resources/`）、全部编译期接口定义桩（`src/compileStubs/java/`）及完整构建控制脚本（`build.gradle`、`build_jar.sh`、`build_jar.bat`）。
- **目标文件与重新链接（静态/随包分发与动态链接双满足）**：
  - `ConArm-MITE-1.7.0.jar` 通过 FishModLoader / JVM 动态类加载机制与宿主模组 `TConstruct-MITE-1.7.0.jar`（通过公开接口 `TinkerAddonApi`）动态链接；
  - 宿主应用 `TConstruct-MITE-1.7.0` 不仅提供可直接用于链接的目标 JAR，而且已以完全兼容的 **MIT License** 提供了 100% 完整工程源码；
  - 用户修改本库任意代码后，只需运行 `./relink_with_tconstruct.sh <你的.minecraft/mods目录>`（或 Windows 下运行 `relink_with_tconstruct.bat`），即可自动重新编译并将修改后的 `ConArm-MITE-1.7.0.jar` 重新链接部署至游戏模组目录。

## 4. 组合作品（Combined Work）的特殊权利保障（已 100% 落实）
- 若您将 `ConArm-MITE` 与 `TConstruct-MITE` 或您的 MITE 整合包作为“组合作品”一同分发：
  1. 请随整合包附上本开源工程压缩包（或显著提供本源码包与 `TConstruct-MITE` 源码包的同版本免费下载方式）及 `COPYRIGHT_AND_MODIFICATION_NOTICE.txt`；
  2. 不得在整合包协议中添加任何限制用户**修改 `ConArm-MITE`、替换 `.minecraft/mods/ConArm-MITE-*.jar` 重新组合运行、以及为调试修改而对组合作品进行反编译/逆向工程与调试**的条款（详见 `COPYRIGHT_AND_MODIFICATION_NOTICE.txt` 第 4 节明文授权）。
