# [Plants-and-Zombies--Minecraft 1.20.1](https://github.com/yuri368/Plants-and-Zombies--Minecraft-1.20.1-Forge) Forge

这是一个给 **《我的世界》Java 版**用的植物大战僵尸主题模组（Mod）。本移植的模组版本是 **0.6.5**，运行在**游戏版本 1.20.1**上。你可以种植和培育植物，用植物抵挡僵尸进攻，还能和村民交易、收取信件和奖励。这是非官方移植版，不是原作者发布的官方版本。

## 下载和安装

**[下载模组 JAR（0.6.5）](https://github.com/yuri368/Plants-and-Zombies--Minecraft-1.20.1-Forge/releases/download/v0.6.5/Plants_and_Zombies_Forge_1.20.1_0.6.5.jar)** · [版本说明与对应源码](https://github.com/yuri368/Plants-and-Zombies--Minecraft-1.20.1-Forge/releases/tag/v0.6.5)

| 项目 | 版本 |
| --- | --- |
| 游戏版本 | 《我的世界》Java 版 **1.20.1**。不支持基岩版。 |
| Forge 模组加载器版本 | **Forge 47.4.29**（已验证）。这个版本不是给 Fabric 或 NeoForge 用的。 |
| Java 运行环境 | **64 位 Java 17**。 |
| 本移植模组版本 | **0.6.5**（下载的 JAR 版本）。 |
| 上游原版模组版本 | **Plants & Zombies 1.5.3 源码快照**（原本面向《我的世界》Java 版 **26.3**，不是安装要求）。 |

1. 在启动器里创建或选择 **《我的世界》1.20.1 + Forge 47.4.29** 的游戏实例。
2. 下载上面的 **.jar**，直接放进这个实例的 **mods** 文件夹。不要解压，也不用下载 Source code。
3. 用这个 Forge 实例启动游戏。如果已经装了本移植的旧版，先移走旧 JAR，只留一个版本。已有世界请先备份，优先用存档副本试装。

[中文入门和玩法](README-zh_CN.md) · [开发者构建说明](BUILD.md)

## 0.6.5 更新

远处信箱恢复加载后不用重启就能继续收件；修复超能僵尸待机、机械僵尸变形动画，以及小窗口下中文植物图鉴的页码排版。独立测试世界已验证 17 波进攻、重启续战及领奖；未验证真实旧存档和双客户端联机。

## 原作与移植

- **原作：** [joshxviii/plants-and-zombies](https://github.com/joshxviii/plants-and-zombies) 及上游贡献者。本移植基于[上游提交 172fcb9](https://github.com/joshxviii/plants-and-zombies/commit/172fcb99440c7a384ea1301a9f0f2be73f25ebc0)。[该提交的构建配置](https://raw.githubusercontent.com/joshxviii/plants-and-zombies/172fcb99440c7a384ea1301a9f0f2be73f25ebc0/gradle.properties)标明原版模组为 1.5.3、游戏为 26.3，配置了 Fabric 和 NeoForge。本项目是从这份源码移植，并非重打包原版 JAR。
- **移植：** 本项目的《我的世界》Java 版 1.20.1 Forge 移植工作全权由 **GPT Astra 大人**完成。
- **授权：** 移植代码按 [MPL-2.0](LICENSE) 发布。仓库是供阅读的代码快照；与发布 JAR 对应、含资源和构建辅助文件的源码 ZIP 在 [0.6.5 Releases](https://github.com/yuri368/Plants-and-Zombies--Minecraft-1.20.1-Forge/releases/tag/v0.6.5) 单独提供。见 [NOTICE.txt](NOTICE.txt) 和 [Forge 模板署名](CREDITS.txt)。

本项目不受 EA 或其许可方背书，也与其无关联；不是 Mojang、Forge 或上游作者的官方版本。

**English:** An unofficial Plants & Zombies mod for **Minecraft Java Edition 1.20.1**, using **Forge 47.4.29** and **64-bit Java 17**. Original mod by joshxviii and upstream contributors; this Forge port was completed by GPT Astra. Download the .jar from Releases and put it in your Forge instance's mods folder.
