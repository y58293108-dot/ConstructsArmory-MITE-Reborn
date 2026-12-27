# ConstructsArmory-MITE-Reborn (匠魂护甲 MITE 独立附属 `v1.7.1`)

> **显著声明 (Prominent GNU LGPL v3 Notice)**  
> 本作品使用并移植修改自 **C4** 开发的 **Construct's Armory** 库（`Copyright (C) 2018-2019 C4`，上游仓库：<https://github.com/TheIllusiveC4/ConstructsArmory>）。  
> **Construct's Armory 库以及本移植版对其所作的全部修改均受《GNU 宽通用公共许可证第 3 版或更高版本》(GNU LGPL v3.0-or-later) 保护。**  
> 用户享有获取完整对应源代码、自由修改本库、重新编译替换 `ConArm-MITE` 并与 `TConstruct-MITE-Reborn` 重新链接组合以及进行逆向调试的全部权利，不受任何附加条款限制。

- **本仓库地址**：<https://github.com/y58293108-dot/ConstructsArmory-MITE-Reborn>
- **前置匠魂独立本体仓库**：[TConstruct-MITE-Reborn](https://github.com/y58293108-dot/TConstruct-MITE-Reborn)（`TConstruct-MITE >= 1.7.1`, `MIT License`）

## 许可证与合规文件导航
- `LICENSE` / `COPYING.LESSER`：GNU Lesser General Public License v3.0 原文
- `COPYING.GPL3`：GNU General Public License v3.0 原文
- `COPYRIGHT_AND_MODIFICATION_NOTICE.txt`：原作版权保留声明、2026-12 修改记录与组合作品用户自由保障声明
- `LGPLv3_合规义务逐项核验清单.md`：对外发布单模组或整合包时的 4 项 LGPL v3 合规核对表

## 修改本库并重新链接运行（JDK 17）
1. 将 `1.6.4-MITE.jar`、`FishModLoader-v3.4.2.jar` 与 `TConstruct-MITE-1.7.1.jar` 放入 `libs/` 目录；
2. 修改 `src/main/java/` 或 `src/main/resources/` 下的代码与资源；
3. 运行 `./relink_with_tconstruct.sh "/path/to/.minecraft/mods"`（或 Windows 下 `relink_with_tconstruct.bat` / `gradle jar`）即可重新编译并替换部署。
