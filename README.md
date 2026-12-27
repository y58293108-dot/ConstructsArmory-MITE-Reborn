# Construct's Armory MITE (`ConArm-MITE` v1.7.0 — GNU LGPL v3 合规开源工程仓库)

> **显著声明 (Prominent LGPL v3 Notice)**  
> 本作品使用并移植修改自 **C4** 开发的 **Construct's Armory** 库（`Copyright (C) 2018-2019 C4`，上游仓库：<https://github.com/TheIllusiveC4/ConstructsArmory>）。  
> **Construct's Armory 库以及本移植版对其所作的全部修改均受《GNU 宽通用公共许可证第 3 版或更高版本》(GNU LGPL v3.0-or-later) 保护。**  
> 用户享有获取完整对应源代码、自由修改本库、重新编译替换 `ConArm-MITE` 并与 `TConstruct-MITE` 重新链接组合以及进行逆向调试的全部权利，不受任何附加条款限制。

## 1. 许可证与合规文件导航
- `LICENSE` / `COPYING.LESSER`：GNU Lesser General Public License v3.0 原文
- `COPYING.GPL3`：GNU General Public License v3.0 原文（LGPL v3 引用基础）
- `COPYRIGHT_AND_MODIFICATION_NOTICE.txt`：原作版权保留声明、2026-12 完整修改记录与组合作品用户自由保障声明
- `LGPLv3_合规义务逐项核验清单.md`：对外发布单模组或整合包时的 4 项 LGPL v3 合规核对表

## 2. 标准源码目录结构（完整对应源代码 Corresponding Source）
- `src/main/java/c4/conarm/mite/`：全部 47 个 Java 17 源文件（每个文件头均含 `Copyright (C) 2018-2019 C4`、修改日期说明与完整 LGPL v3 声明）
- `src/main/resources/`：`fml.mod.json`、`conarm.mixins.json`、`licenses/*`、`COPYRIGHT_AND_MODIFICATION_NOTICE.txt`、`zh_cn.lang` / `zh_CN.lang` 及全部 540 个资源贴图文件
- `src/compileStubs/java/`：仅用于编译期的外部可选接口桩（不会打入最终 JAR）
- `build.gradle` / `settings.gradle`：标准 Gradle Java 17 构建脚本
- `build_jar.sh` / `build_jar.bat`：零 Gradle 依赖的纯 JDK 17 一键编译脚本
- `relink_with_tconstruct.sh` / `relink_with_tconstruct.bat`：修改代码后一键重编译并替换部署至 `.minecraft/mods/` 与 `TConstruct-MITE` 重新链接的辅助脚本

## 3. 修改本库并重新链接运行（JDK 17）
1. 将 `1.6.4-MITE.jar`、`FishModLoader-v3.4.2.jar` 与 `TConstruct-MITE-1.7.0.jar`（可由配套 MIT 源码包编译或直接从游戏 `mods/` 目录复制）放入 `libs/` 目录；
2. 任意修改 `src/main/java/` 或 `src/main/resources/` 下的代码与资源；
3. 运行重新编译与重链接脚本：
   - Linux / macOS / Termux：`./relink_with_tconstruct.sh "/path/to/.minecraft/mods"`（或仅运行 `./build_jar.sh`）
   - Windows：`relink_with_tconstruct.bat "C:\path\to\.minecraft\mods"`（或仅运行 `build_jar.bat`）
   - Gradle：`gradle jar`
