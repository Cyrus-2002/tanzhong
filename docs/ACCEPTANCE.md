# 坛中岁月（Tan Zhong）· 独立复审计与验收报告

- 审计对象：`/workspace/mc_mods/tanzhong`（`tanzhong-1.0.0.jar`）
- 审计时间：2026-12-17（本环境时区 Asia/Shanghai）
- 审计方式：逐行代码审查 + 资源/语言一致性脚本 + 纯逻辑与 NBT 单元测试 + Gradle 清洁构建 + Fabric 专用服务器真实启动与运行期核对
- 重要边界：本环境无图形界面与 Minecraft 客户端，**未进行图形客户端实机操作**；涉及右键交互、粒子/音效、物品栏视觉的 AC 均如实标为「未实机验证」，仅给出代码级检查结论。

## 1. 结论

**自动化验证全部通过；图形客户端实机项待人工复核。** 首轮实现未发现阻断性逻辑缺陷；独立复审计阶段补充了模组图标、NBT 读写单元测试与服务器运行期自检日志，并清理了临时占位结构。

## 2. 独立审计发现与修复

| 编号 | 发现 | 级别 | 处理 | 验证 |
|---|---|---|---|---|
| A-01 | `fabric.mod.json` 引用了 `assets/tanzhong/icon.png`，但资源缺失 | 中 | 生成 16×16 像素风陶坛图标（128×128 放大）并写入资源 | jar 内 `assets/tanzhong/icon.png` 存在 |
| A-02 | NBT 读写契约（缺键/错类型/负数/老卤标记）仅有代码审查，无自动化测试 | 中 | 从 `SealData` 抽出纯函数 `parse(NbtCompound)` / `writeTo`，新增 `SealDataTest` 3 项 | `./gradlew test` 通过（9/9） |
| A-03 | 首次构建模板采用 `fabric-loom-remap` 1.19-SNAPSHOT + Gradle 9.8.2 + Mojang mappings，与 Yarn/JDK17 基线不符且插件无法解析 | 高（阻塞） | 切换为经典 `fabric-loom` 1.10.5 + Gradle Wrapper 8.14.6 + Yarn 1.20.1+build.10；不修改 `gradle.properties` 写入本机路径 | `./gradlew clean build` BUILD SUCCESSFUL |
| A-04 | `gradle.properties` 含本机专用 `org.gradle.java.home` 与代理配置，不可移植 | 低 | 移除本机路径与代理配置，改用环境变量 `JAVA_HOME` | 脱离本机配置后 wrapper 构建成功 |
| A-05 | 需确认 `dried_kelp_block` 是否存在原版同输入烧炼配方 | 高（玩法契约） | 全量扫描 1.20.1 提取服务端 jar 的 `data/minecraft/recipes/*.json` | 仅 `dried_kelp.json` 与 `dried_kelp_block.json` 引用该物品，均为合成类，无冲突 |
| A-06 | 服务器启动日志出现 “Loaded 7 recipes”（dev 环境统计），需确认 4 个配方全部可用 | 中 | 增加 `ServerLifecycleEvents.SERVER_STARTED` 运行期核对日志 | 服务器日志：`物品 16/16，配方 4/4` |

### 规则/守恒复核要点（代码审查）

- **时间口径**：`PendingJarItem` 仅服务端读取 `server.getOverworld().getTimeOfDay()`；`RipeningRules.dayOf` 使用 `Math.floorDiv(dayTime, 24000)`；`elapsedDays` 用 `max(0, current - sealed)`，回拨不会给成熟产物。
- **物品守恒**：`SealedJarItem` 先 `SealData.parse`，损坏时 `fail` 且不扣物；合法时只 `decrement(1)`，产物全部走 `PlayerInventory.offerOrDrop`（背包满即掉落），陈年分支发 2 件（陈年渍物 + 老卤），不重复扣/发。
- **堆叠**：封坛/陈年/老卤 `maxCount(1)`；待封坛 `maxCount(16)`，手持多个只扣 1 个并产出 1 个封坛。
- **创造模式**：封坛仍消耗 1 个待封坛、不消耗副手老卤；开坛仍消耗 1 个封坛；不多发产物。
- **旁观者**：`use` 开头 `isSpectator()` 返回 `pass`。
- **客户端隔离**：`world.isClient()` 直接 `success`，客户端不写 NBT/不扣物/不发产物。
- **Tooltip**：只读 `SealData.read(stack)`，不调用 `getOrCreateNbt()`；`world == null` 时降级显示提示行。
- **禁用写法扫描**：无 `Identifier.of`、`SavedData`、`DataComponent`、`setDirty(`、`System.currentTimeMillis`、`FALLING_LEAVES`；8 处 `Identifier` 构造全部使用 `new Identifier(...)`。
- **资源**：62 个 JSON 全部可解析（两模组合计）；tanzhong 37 个语言键中英完全一致，所有代码引用的翻译键均存在，占位符两侧一致；物品/方块模型引用的 20 个原版贴图全部存在于 1.20.1 客户端 jar（`item/generated` 与 `block/crop` 为模型 parent 名，非贴图）。
- **范围**：无 Mixin、无方块实体、无每刻 tick、无 PersistentState、无扩展玩法。

## 3. 实跑命令与真实输出摘要

| 命令 | 退出码 | 关键输出 |
|---|---|---|
| `./gradlew clean build --no-daemon` | 0 | `BUILD SUCCESSFUL in 1m`；`build/libs/tanzhong-1.0.0.jar`（38,800 bytes） |
| `./gradlew test`（含在 build） | 0 | `RipeningRulesTest tests=6 failures=0`；`SealDataTest tests=3 failures=0` |
| `jar tf build/libs/tanzhong-1.0.0.jar` | 0 | 含 `fabric.mod.json`、`assets/tanzhong/icon.png`、16 个物品模型、2 个方块状态、8 个作物模型、`zh_cn.json`/`en_us.json`、4 个配方、2 个战利品表、全部 7 个包下的 class |
| 专用服务器 `./gradlew runServer`（headless，EULA 本地 `run/eula.txt`） | 0 | `Done (29.104s)!`；`坛中岁月（Tan Zhong）已加载：16 件物品、2 种作物、封坛熟成规则就绪。`；`坛中岁月运行期核对：物品 16/16，配方 4/4 -> [tanzhong:clay_jar, tanzhong:coarse_salt, tanzhong:pending_cabbage_jar, tanzhong:pending_radish_jar]`；RCON `list`、`stop` 正常 |
| 原版配方冲突扫描（解压 `minecraft-extracted_server.jar` 统计） | 0 | 引用 `dried_kelp_block` 的原版配方仅 `dried_kelp.json`、`dried_kelp_block.json`，无烧炼类型 |
| 资源/语言一致性脚本（Node/Python） | 0 | JSON 62/62 通过；tanzhong zh=37/en=37，无缺失、无多余；占位符一致 |

> 说明：服务器日志中出现的 Yggdrasil 公钥获取超时来自无外网认证的测试环境与 `online-mode=false`，与模组无关；模组无异常。

## 4. AC 验收表

| AC | 结果 | 证据 | 备注 |
|---|---|---|---|
| AC-01 种子获取 | 未实机验证（代码/数据审查通过） | `SeedDropHandler` 对 grass/tall_grass/fern/large_fern 注入两个 12.5% 独立池；战利品事件 API 已在 1.20.1 映射核对 | 需破坏草验证掉落 |
| AC-02 作物生长与收获 | 未实机验证（代码/数据审查通过） | `CabbageCropBlock`/`RadishCropBlock` 重写 age 0–3；战利品表同原版甜菜根结构；服务端启动无方块状态错误 | 需实际种植 |
| AC-03 粗盐/陶坛/待封坛配方 | 通过（运行期加载 4/4；合成界面未实机） | 4/4 配方存在于服务器 `RecipeManager`；JSON 均为 1.20.1 格式 | 需工作台/熔炉操作确认 |
| AC-04 封坛写入日期与 tooltip | 未实机验证（代码审查通过） | `PendingJarItem.use` 写 `SealedDay=floorDiv(overworld.dayTime,24000)`；`SealedJarItem.appendTooltip` 显示进度 | 需右键与查看 tooltip |
| AC-05 副手老卤封坛 | 未实机验证（代码审查通过） | `withBrine = hand==MAIN_HAND && offhand.isOf(OLD_BRINE)`；生存扣 1、创造不扣；写 `Brine=true` | 需实机 |
| AC-06 不足开坛 | 未实机验证（逻辑单测通过） | `RipeningRulesTest.normalThresholds`：0/2 天 → UNDER；`SealedJarItem` 发 `half_pickled`；服务器启动正常 | 需实机 |
| AC-07 正好开坛 | 未实机验证（逻辑单测通过） | 单测 3/4 天 → BASIC；`SealedJarItem` 发基础渍物 | 需实机 |
| AC-08 超时普通开坛 | 未实机验证（逻辑单测通过） | 单测 5 天 roll 0.3499 → AGED、0.35/0.99 → BASIC；`SealedJarItem` 发陈年 + 老卤 | 需多次实机 |
| AC-09 老卤超时开坛 | 未实机验证（逻辑单测通过） | 单测 4 天 roll 0.5999 → AGED、0.60 → BASIC；阈值 2/4 天 | 需多次实机 |
| AC-10 睡眠跳夜 | 未实机验证（口径一致） | 全部读取 `getOverworld().getTimeOfDay()` 整天数；无任何现实时间 API | 需床睡觉验证 |
| AC-11 `/time set` 回拨 | 未实机验证（逻辑单测通过） | `elapsedDays` 负差值钳 0；`RipeningRulesTest.elapsedDaysClampsNegativeToZero`、`negativeElapsedIsUnder` | 需命令验证 |
| AC-12 跨维度开坛 | 未实机验证（代码审查通过） | 开坛与封坛均显式取 `server.getOverworld()`，与所在维度无关 | 需下界/末地验证 |
| AC-13 重启后开坛 | 未实机验证（代码审查通过） | `SealedDay` 写入 ItemStack NBT，无内存状态依赖；服务器两次启动正常 | 需重启验证 |
| AC-14 背包满开坛 | 未实机验证（代码审查通过） | 产物逐件 `offerOrDrop`，满时掉脚边；先扣 1 再发产物 | 需塞满背包验证 |
| AC-15 创造模式 | 未实机验证（代码审查通过） | 封坛替换/递减 1 个待封坛；老卤仅 `!isCreative()` 时扣 1；开坛统一扣 1 | 需创造模式验证 |
| AC-16 旁观者 | 未实机验证（代码审查通过） | 两个 `use` 均在首行判 `isSpectator()` 返回 `pass` | 需旁观模式验证 |
| AC-17 多个待封坛只封 1 个 | 未实机验证（代码审查通过） | `count==1` 替换手持，否则 `decrement(1)` + `offerOrDrop` 1 个封坛 | 需堆叠验证 |
| AC-18 容器/展示框/死亡保留 NBT | 未实机验证（机制保证） | 状态仅存于 ItemStack NBT，未用任何外部存储；原版容器与掉落流程会保留 NBT | 需实机抽测 |
| AC-19 坏 NBT 容错 | 通过（单测 + 代码审查） | `SealDataTest` 覆盖 null/缺键/错类型/负数/Brine 错类型；`use` 返回 `fail` 且不扣物；无用封坛/陈年/老卤作输入的配方 | 实机 `/give` 展示未跑 |
| AC-20 渍物食物效果 | 未实机验证（代码审查通过） | `FoodComponent.Builder.statusEffect(..., 1.0F)`：酸菜速度 200t、泡萝卜急迫 160t、陈年 300t | 需食用验证 |
| AC-21 构建与单测 | **通过** | `./gradlew clean build` 成功；9 个测试 0 失败 | 实测 |
| AC-22 专用服务器启动 | **通过** | 日志 `运行期核对：物品 16/16，配方 4/4`，无模组异常 | 实测 |

## 5. 后续人工验收步骤（客户端）

1. 准备 1.20.1 Fabric 客户端，安装同一 `tanzhong-1.0.0.jar` 与 Fabric API `0.92.13+1.20.1`。
2. 新建创造世界，创造栏确认「坛中岁月」标签有 16 件物品；取出两枚种子与骨粉/耕地，验证生长与收获。
3. 生存测试：破坏草获取种子 → 种植 → 烧粗盐 → 合成陶坛与待封坛 → 右键封坛 → 看 tooltip → 用 `/time set day` 调整天数验证不足/正好/超时三档与老卤分支。
4. 边界：副手老卤、多待封坛堆叠、背包塞满、旁观/创造模式、下界开坛、`/time set` 回拨、退出重进、箱子/展示框转移、`/give` 无 NBT 封坛物。
5. 将现象（AC 编号 + 通过/失败 + 截图/描述）回填到本报告即可视为实机验收完成。

## 6. 遗留问题与范围外

- **MVP 内遗留**：图形客户端实机项尚未执行（见上表）；占位贴图沿用原版，后续可替换原创美术。
- **范围外方向**（未实现）：老卤品质词条与连续复用升级、天气/温度/晒架/地窖、酱醋糟糖渍分支、宴席与交易、自定义 GUI、方块实体、每刻 tick、Mixin、PersistentState、NeoForge/Forge 兼容。
- **偏差记录**：① 构建环境实际为 Linux + JDK 17.0.20.1 + Gradle Wrapper 8.14.6 + Loom 1.10.5（为兼容 Yarn/JDK17 所作替换，见 A-03/A-04）；② 模组 `fabric.mod.json` 的 fabricloader 依赖写 `>=0.15.0`（与 0.20.1 运行验证兼容）；③ 未使用 datagen，全部手写 JSON（符合 D-06）。
