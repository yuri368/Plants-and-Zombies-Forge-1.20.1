> 从 [0.6.5 发布页](https://github.com/yuri368/Plants-and-Zombies-for-Minecraft-1.20.1-Forge/releases/tag/v0.6.5) 下载名称带 Corresponding_Source 的 ZIP，再按下面的步骤构建；不要用 GitHub 自动生成的 Source code ZIP。

# 0.6.5 正式版离线重建

本包采用 Java 17 编译和 ForgeAutoRenamingTool 重映射。使用完整解压目录，保留“源码”和“验证记录”的相对位置。无需 Gradle Wrapper。build.gradle 等文件保留给开发者，未验证 Gradle 路线。

## 先准备输入

- Windows x64，JDK 17（实测 Temurin 17.0.21.1+2），Python 3.10 或更高（实测 3.15.2，仅标准库）。建议 JDK、依赖库和输出使用短英文路径，避免 Windows 的 Java 参数文件编码差异。
- 已完成客户端安装处理的 Minecraft 1.20.1、Forge 47.4.29 本地 libraries 目录。构建需要原版 SRG 客户端、Forge 补丁和 universal、官方及 MCP 映射、srgutils 0.5.6、ForgeAutoRenamingTool 0.1.22 等。具体相对路径和 SHA-256 见“验证记录/构建辅助”下的 mapping-inputs.json 和 libraries.json。依赖版本必须符合清单，普通游戏启动器可能未保留全部构建输入。脚本只读这些文件，不自动联网。
- TerraBlender Forge 3.0.1.10 仅用于编译，可从 https://modrinth.com/mod/terrablender/version/zGconCHG 获取。运行时为可选依赖。脚本会校验其 SHA-256。
- 请选择一个不存在的输出目录。原版游戏、依赖、开发映射及缓存不随包再分发。

## 在解压根目录运行 PowerShell

将示例路径替换为自己的环境。请保持输出目录在游戏实例之外。

~~~powershell
python -X utf8 ".\验证记录\构建辅助\prepare-official-local.py" --jdk "D:\JDK17" --libs "D:\MC\libraries" --tb "D:\deps\TerraBlender-forge-1.20.1-3.0.1.10.jar" --out "D:\build\plantz065"
Get-FileHash "D:\build\plantz065\result\Plants_and_Zombies_Forge_1.20.1_0.6.5.jar" -Algorithm SHA256
~~~

脚本在新目录生成双向映射，合并并重映射开发类路径，应用 Forge 的 BlockEntitySupplier 访问规则，随后调用 compile-native-recovery.py 编译正式源码，展开模组属性，重映射并检查正式 JAR。请只使用 result 下以 Plants_and_Zombies 开头的文件。不要安装过程中的 named.jar、dev.jar 或 mapped.jar。

本次重建 SHA-256 为 a77b30b9f255b7c17d15635d4be20a5ac13e233f5e6992fa040b5c377fc6f6a9。若压缩库或 JDK 不同，容器哈希可能变化，可进一步比较解压后各条目。失败时查看报错指出的阶段日志。更换输出目录再试。
