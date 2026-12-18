# 坛中岁月（Tan Zhong）设计文档 v1

> 版本基线：Minecraft Java 1.20.1 · Java 17 · Yarn 1.20.1+build.10 · Fabric API 0.92.13+1.20.1 · Fabric Loader 0.20.1 · modId `tanzhong` · 包名 `com.example.tanzhong`。
> 本文档同时是已落地实现的契约说明；实现与文档的偏差记录见 `docs/ACCEPTANCE.md`。

## 0. 决策记录（Decision Log）

| 编号 | 议题 | 候选 | 选定 | 理由/取舍 | 受影响阶段 |
|---|---|---|---|---|---|
| D-01 | 交互形态 | A 自定义 Item 子类重写 `use`；B `UseItemCallback`；C 方块/方块实体/界面 | **A**：`PendingJarItem` / `SealedJarItem` 重写 `Item.use(World, PlayerEntity, Hand)` | 状态全部在物品 NBT 与世界时间上，不需方块实体/界面/Mixin；代码集中、无事件主副手重复触发问题 | 3、6 |
| D-02 | 旁观者与创造模式 | — | 旁观者最先判 `user.isSpectator()` 并返回 `pass`；客户端返回 `success` 仅摆臂，所有结算只在服务端 `ServerWorld` 执行；创造模式封坛仍把 1 个待封坛转为封坛渍物、老卤不消耗；开坛仍消耗 1 个封坛渍物并正常产出，不额外复制 | 创造模式不刷物，流程与生存一致；客户端永远不写 NBT/不扣物品 | 3、6 |
| D-03 | 时间口径 | A 记封坛日；B 记封坛时刻 | **A**：`封坛日 = Math.floorDiv(主世界 dayTime, 24000L)`，`已过天数 = max(0, 当前日 - 封坛日)`，只在服务端读取 `server.getOverworld().getTimeOfDay()` | 整天判定符合“按游戏日熟成”，边界简单可测；负差值钳 0 防回拨刷成熟 | 1、6 |
| D-04 | 粗盐配方 | A 直接加；B 换干海带；C 覆盖原版；D 自定义配方类型 | **A**：`minecraft:smelting`，输入 `minecraft:dried_kelp_block`，输出 `tanzhong:coarse_salt`，200 tick，0.2 经验 | 已在本地 1.20.1 服务端数据核实：引用 `dried_kelp_block` 的原版配方只有 `dried_kelp_block.json`（合成）与 `dried_kelp.json`（无序拆解），无同输入烧炼配方，不会冲突 | 2、3 |
| D-05 | 种子获取 | A `LootTableEvents.MODIFY`；B 合成；C 覆盖原版战利品表 | **A**：在 `minecraft:blocks/grass`、`tall_grass`、`fern`、`large_fern` 注入两个独立池，白菜种子与萝卜种子各 12.5% | 空背包新世界即可从草丛获得第一批种子，不覆盖原版文件；1.20.1 使用 `net.fabricmc.fabric.api.loot.v2.LootTableEvents` | 4 |
| D-06 | 数据生成 | A datagen；B 手写 JSON；C 混合 | **B**：全部配方/战利品表/模型/语言手写 JSON | 本次模板未配置 `runDatagen`，手写路径确定、可审计；语言文件固定手写便于批量核对 | 2–5 |
| D-07 | 作物生长阶段 | 0–3；0–7 | **0–3（4 档）**，仿原版甜菜根：静态 `AGE = Properties.AGE_3`，重写 `getAgeProperty/getMaxAge/getSeedsItem/appendProperties` | 4 套模型/方块状态足够，生长节奏更接近根茎类蔬菜 | 4 |
| D-08 | 早期开坛产出 | 通用半成品 / 按菜区分 / 退回待封坛 | **1 个通用 `half_pickled`**；可食用（2 饥饿、0.2 饱和、无效果）；不能再封坛、不是任何配方材料 | 1:1 不吞物，简单且有“火候未到也能垫肚子”的风味 | 1、3、6 |
| D-09 | 老卤做引子 | 封坛时副手持老卤 / 事后右键加卤 / 合成 | **主手封坛时若副手为 `old_brine`**：生存消耗 1 个老卤，创造不消耗；写入 `Brine=true`。普通→老卤：正好 3→2 天、超时 5→4 天、陈年 35%→60% | 不引入额外交互步骤；副手规则清晰，主手/副手分支均安全 | 1、3、6 |
| D-10 | 数值 | — | 封坛物 1 天熟成窗口 2–4 天；食物效果见 §1，均为等级 0、8–15 秒、概率 100%，无免费药水 | 克制、短时、可感知 | 1、3 |
| D-11 | 贴图来源 | 跨命名空间引用原版 / 自产 PNG | **A 跨命名空间引用原版贴图**（清单见 §2）；另自产 16×16 风格 `icon.png` 作为模组图标 | 零 PNG 维护成本；占位清晰，后续可无痛替换 | 3、4 |
| D-12 | 创造物品栏 | 并入原版组 / 新建组 | 新建 `tanzhong:main` 创造标签（`itemGroup.tanzhong`），图标为封坛白菜，含全部 16 件物品 | 集中展示，不依赖原版 `ItemGroups` 私有字段 | 3、4 |
| D-13 | 容错 | — | 封坛渍物缺 `SealedDay`、类型错误、负数或 `Brine` 类型错误时：不结算、不消耗、返回 `fail`，动作栏提示“封坛印记模糊” | 防吞物、防坏数据扩散；tooltip 也只读不改 NBT | 3、6 |
| D-14 | 方块实体 / Mixin / 持久数据 | — | 全部不用；不使用 `PersistentState`、方块实体、Mixin、每刻 tick、睡眠事件 | 所有状态在 NBT 与世界时间，开坛一次性结算 | 全部 |

## 1. 玩法规则与数值

### 1.1 核心闭环

种白菜/白萝卜 → 干海带块烧粗盐 → 合成陶坛 → 陶坛 + 粗盐 + 蔬菜合成待封坛 → 右键封坛（记录主世界日）→ 等待游戏日 → 右键开坛 → 得半成品/基础渍物/陈年渍物 + 老卤 → 老卤副手作引子进入下一批。

### 1.2 熟成档位

| 档位 | 条件（普通封坛） | 条件（老卤引子） | 产出 |
|---|---|---|---|
| 不足（UNDER） | 已过 0–2 天 | 已过 0–1 天 | 1 个 `half_pickled` |
| 正好（BASIC） | 已过 3–4 天 | 已过 2–3 天 | 1 个对应基础渍物 |
| 超时（AGED） | 已过 ≥5 天且 `roll < 0.35` | 已过 ≥4 天且 `roll < 0.60` | 1 个对应陈年渍物 + 1 个 `old_brine` |
| 超时未陈年（BASIC） | 已过 ≥5 天且 `roll >= 0.35` | 已过 ≥4 天且 `roll >= 0.60` | 1 个对应基础渍物 |

- `roll = world.getRandom().nextFloat()`，服务端随机源，取值 [0,1)；恰好等于阈值不陈年。
- 所有判定由纯逻辑类 `com.example.tanzhong.logic.RipeningRules` 完成（`FRESH_DAYS=3 / OVERDUE_DAYS=5 / BRINE_FRESH_DAYS=2 / BRINE_OVERDUE_DAYS=4 / AGED_CHANCE=0.35 / BRINE_AGED_CHANCE=0.60`）。
- 时间边界用例：
  1. 第 0 天 23990 刻封坛、次日 10 刻开坛：封坛日 0，开坛日 1，已过 1 天 → 不足；
  2. `/time set` 回拨到更早天数：已过天数钳为 0 → 不足，不会给成熟产物；
  3. 睡眠跳夜：dayTime 自然跳到次日清晨，下一次开坛按新天数结算；
  4. 非主世界（下界/末地）开坛：统一读主世界 `getOverworld().getTimeOfDay()`，与主世界一致；
  5. 重启游戏后开坛：封坛日保存在物品 NBT，重启后仍按当前主世界日结算。

### 1.3 食物与增益

| 物品 | 饥饿 | 饱和 | 状态效果（概率 100%） | 备注 |
|---|---:|---:|---|---|
| 白菜 `cabbage` | 2 | 0.2 | 无 | 生食 |
| 白萝卜 `white_radish` | 2 | 0.2 | 无 | 生食 |
| 半成品渍物 `half_pickled` | 2 | 0.2 | 无 | 通用，不可再封坛 |
| 酸菜 `pickled_cabbage` | 5 | 0.6 | 速度 I，10 秒（200 tick） | 基础渍物 |
| 泡萝卜 `pickled_radish` | 4 | 0.5 | 急迫 I，8 秒（160 tick） | 基础渍物 |
| 陈年酸菜 `aged_pickled_cabbage` | 7 | 0.8 | 速度 I，15 秒（300 tick） | 陈年，maxCount 1 |
| 陈年泡萝卜 `aged_pickled_radish` | 6 | 0.7 | 急迫 I，15 秒（300 tick） | 陈年，maxCount 1 |
| 老卤 `old_brine` | — | — | 不可食用 | 封坛引子，maxCount 1 |

### 1.4 堆叠与消耗规则

- 封坛渍物、封坛萝卜、陈年渍物、老卤：`maxCount 1`。
- 待封坛：`maxCount 16`，一次右键只封 1 个（手持多个时扣 1 并产出 1 个封坛）。
- 陶坛：`maxCount 16`；其余材料/基础渍物/半成品：64。
- 开坛：先校验 NBT，成功才扣 1 个封坛渍物，再通过 `PlayerInventory.offerOrDrop` 逐件发放产物；背包满时掉落在玩家脚边，产物不丢、不复制。
- 创造模式：开坛与封坛都恰好消耗 1 个对应物品，不额外复制；封坛时创造模式不消耗副手老卤但仍生效。

## 2. 注册清单（物品表、方块表、物品组）

### 2.1 物品表（16 件，均注册于 `Registries.ITEM`，命名空间 `tanzhong`）

| 注册名 | 中文名 | English | maxCount | NBT | 食物/效果 | 配方输入 | 贴图（layer0） |
|---|---|---|---:|---|---|---|---|
| `coarse_salt` | 粗盐 | Coarse Salt | 64 | 否 | — | 是 | `minecraft:item/sugar` |
| `clay_jar` | 陶坛 | Clay Jar | 16 | 否 | — | 是 | `minecraft:item/flower_pot` |
| `old_brine` | 老卤 | Old Brine | 1 | 无（标记写在封坛物） | — | **否** | `minecraft:item/honey_bottle` |
| `cabbage_seeds` | 白菜种子 | Cabbage Seeds | 64 | 否 | — | 否（作物种子） | `minecraft:item/wheat_seeds` |
| `radish_seeds` | 白萝卜种子 | White Radish Seeds | 64 | 否 | — | 否 | `minecraft:item/beetroot_seeds` |
| `cabbage` | 白菜 | Napa Cabbage | 64 | 否 | 2 / 0.2 | 是 | `minecraft:item/kelp` |
| `white_radish` | 白萝卜 | White Radish | 64 | 否 | 2 / 0.2 | 是 | `minecraft:item/quartz` |
| `pending_cabbage_jar` | 待封白菜坛 | Unsealed Cabbage Jar | 16 | 否 | — | **否** | `minecraft:item/flower_pot` |
| `pending_radish_jar` | 待封萝卜坛 | Unsealed Radish Jar | 16 | 否 | — | **否** | `minecraft:item/flower_pot` |
| `sealed_cabbage_jar` | 封坛白菜 | Sealed Cabbage Jar | 1 | `SealedDay`, `Brine` | — | **否** | `minecraft:item/bundle` |
| `sealed_radish_jar` | 封坛萝卜 | Sealed Radish Jar | 1 | `SealedDay`, `Brine` | — | **否** | `minecraft:item/bundle` |
| `pickled_cabbage` | 酸菜 | Pickled Cabbage | 64 | 否 | 5 / 0.6 + 速度 I 10s | **否** | `minecraft:item/kelp` |
| `pickled_radish` | 泡萝卜 | Pickled Radish | 64 | 否 | 4 / 0.5 + 急迫 I 8s | **否** | `minecraft:item/beetroot` |
| `aged_pickled_cabbage` | 陈年酸菜 | Aged Pickled Cabbage | 1 | 否 | 7 / 0.8 + 速度 I 15s | **否** | `minecraft:item/dried_kelp` |
| `aged_pickled_radish` | 陈年泡萝卜 | Aged Pickled Radish | 1 | 否 | 6 / 0.7 + 急迫 I 15s | **否** | `minecraft:item/beetroot_soup` |
| `half_pickled` | 半成品渍物 | Half-Pickled Greens | 64 | 否 | 2 / 0.2 | **否** | `minecraft:item/bowl` |

### 2.2 方块表（2 种作物，注册于 `Registries.BLOCK`）

| 注册名 | 中文名 | English | 最大 age | 种子物品 | 贴图（作物模型键 `crop`） | 掉落 |
|---|---|---|---:|---|---|---|
| `cabbage_crop` | 白菜 | Cabbage Crop | 3 | `tanzhong:cabbage_seeds` | `minecraft:block/beetroots_stage0..3` | 成熟：1 白菜 + 1–4 种子（时运加成）；未成熟：1 种子 |
| `radish_crop` | 白萝卜 | White Radish Crop | 3 | `tanzhong:radish_seeds` | `minecraft:block/carrots_stage0..3` | 成熟：1 白萝卜 + 1–4 种子（时运加成）；未成熟：1 种子 |

### 2.3 物品组

| 项目 | 值 |
|---|---|
| 注册键 | `tanzhong:main`（`Registries.ITEM_GROUP`） |
| 标题键 | `itemGroup.tanzhong`（坛中岁月 / Tan Zhong） |
| 图标 | `sealed_cabbage_jar` |
| 内容 | 全部 16 件物品（顺序：材料→种子→作物→基础/陈年渍物→半成品→封坛→待封坛，`ModItems.GROUP_ENTRIES` 顺序） |

## 3. NBT 与状态机契约

### 3.1 NBT 键（1.20.1 NBT，不是 Data Components）

| 键名（区分大小写） | 类型 | 写入时机 | 读取时机 | 缺省/容错 |
|---|---|---|---|---|
| `SealedDay` | `long` | `PendingJarItem.use` 服务端封坛时 | `SealedJarItem.use`、tooltip | 必填且 ≥0；缺失/类型非 long/负数 → 视为损坏：不结算、不消耗、`fail` |
| `Brine` | `byte`（boolean） | 封坛时若使用老卤写 `true`，否则移除 | 开坛判定、tooltip | 缺省 `false`；存在但非 byte → 视为损坏 |

- 只读解析使用 `SealData.parse(NbtCompound)`，不调用 `getOrCreateNbt()`，不会修改或清空原 NBT。
- 封坛/陈年/老卤不进入任何配方输入或输出；原版容器、漏斗、掉落物、物品展示框对 ItemStack NBT 的保存即为完整持久化，无需额外世界数据。
- 不使用世界/玩家持久数据（无 `PersistentState` / `SavedData`）。

### 3.2 状态机

| 边 | 触发 | 前置检查 | 消耗 | 产出 | 失败/边界分支 | 执行侧 |
|---|---|---|---|---|---|---|
| 待封坛 → 封坛渍物 | 右键待封坛 | 非旁观者；服务端；主世界时间可读 | 1 个待封坛（无论创造/生存） | 1 个对应封坛渍物，写入 `SealedDay=floorDiv(dayTime,24000)`；主手+副手老卤则 `Brine=true` 并消耗 1 老卤（创造不消耗） | 主副手安全；手持多个只处理 1 个；背包满时 `offerOrDrop` 掉脚边；客户端不写 NBT | 服务端 |
| 封坛渍物 → 开坛产物 | 右键封坛渍物 | 非旁观者；服务端；NBT 合法 | 先校验后消耗 1 个封坛渍物 | UNDER→半成品；BASIC→基础渍物；AGED→陈年渍物 + 老卤 | NBT 损坏：不消耗、`fail`；背包满：产物掉脚边；同一次右键只结算一次 | 服务端 |

### 3.3 防复制/防丢失清单

| 场景 | 处理 | 结论 |
|---|---|---|
| 客户端右键 | `world.isClient` 直接 `success`，不写 NBT/不扣物/不发产物 | 安全 |
| 创造模式 | 封坛扣 1 待封坛、开坛扣 1 封坛，产出正常；老卤不扣 | 不复制 |
| 旁观者 | 方法开头 `isSpectator()` 返回 `pass` | 无效果 |
| 多物品待封坛 | `count==1` 替换手持；`count>1` 减 1 后 `offerOrDrop` 密封坛 | 数量守恒 |
| 主手/副手 | 仅主手封坛且副手为老卤时启用引子；副手封坛按普通处理 | 不误扣 |
| 背包满 | `offerOrDrop` 掉在玩家脚边 | 不吞物 |
| 坏 NBT/缺 NBT | `SealData.parse` 返回空 → 不结算不消耗 | 不吞物 |
| 公式输入 | 无配方使用封坛/陈年/老卤 | 不因配方丢 NBT/复制 |
| 配方结果 | 仅 `pending_*` 无 NBT 可合成 | 安全 |

## 4. 配方、战利品与获取途径

### 4.1 配方（1.20.1 JSON，位于 `data/tanzhong/recipes/`）

| 配方 ID | 类型 | 输入 | 输出 | 备注 |
|---|---|---|---|---|
| `coarse_salt` | `minecraft:smelting` | `minecraft:dried_kelp_block` ×1 | `tanzhong:coarse_salt` ×1 | 200 tick，0.2 经验；已核实无原版同输入冲突 |
| `clay_jar` | `minecraft:crafting_shaped` | 5 × `minecraft:clay_ball`（十字形 `[" C ","CCC"," C "]`） | `tanzhong:clay_jar` ×1 | — |
| `pending_cabbage_jar` | `minecraft:crafting_shapeless` | `clay_jar` + `coarse_salt` + `cabbage` | `tanzhong:pending_cabbage_jar` ×1 | — |
| `pending_radish_jar` | `minecraft:crafting_shapeless` | `clay_jar` + `coarse_salt` + `white_radish` | `tanzhong:pending_radish_jar` ×1 | — |

### 4.2 作物战利品表（手写 JSON，位于 `data/tanzhong/loot_tables/blocks/`）

| 方块 | 池 1 | 池 2（仅 age=3） | 时运 |
|---|---|---|---|
| `cabbage_crop` | age=3 掉 1 白菜，否则掉 1 白菜种子 | 1 白菜种子，`binomial_with_bonus_count(extra=3, probability=0.5714286)` | 同原版甜菜根 |
| `radish_crop` | age=3 掉 1 白萝卜，否则掉 1 白萝卜种子 | 1 白萝卜种子，同上 | 同上 |

### 4.3 种子获取途径

| 来源 | 掉落 | 概率 | 实现 |
|---|---|---|---|
| `minecraft:blocks/grass`、`tall_grass`、`fern`、`large_fern` | `cabbage_seeds` | 12.5% | `SeedDropHandler` 注册 `LootTableEvents.MODIFY`（1.20.1 `v2` 包），独立池 |
| 同上 | `radish_seeds` | 12.5% | 同上，独立池 |

空背包新世界：破坏草/蕨即可获得第一批种子；作物成熟收获也可回收种子（1–4 个），形成闭环。

## 5. 文案键表与物品提示模板

- 语言文件：`assets/tanzhong/lang/zh_cn.json` 与 `en_us.json`，手写 UTF-8 JSON，各 37 个键，键集合完全一致。
- 下表由实现文件自动核对生成（无缺失/无多余，占位符两侧一致）。

| 翻译键 | 中文 zh_cn | English en_us | 使用位置 |
|---|---|---|---|
| itemGroup.tanzhong | 坛中岁月 | Tan Zhong | 创造标签标题 |
| block.tanzhong.cabbage_crop | 白菜 | Cabbage Crop | 方块名（预留） |
| block.tanzhong.radish_crop | 白萝卜 | White Radish Crop | 方块名（预留） |
| item.tanzhong.coarse_salt | 粗盐 | Coarse Salt | 物品名 |
| item.tanzhong.clay_jar | 陶坛 | Clay Jar | 物品名 |
| item.tanzhong.old_brine | 老卤 | Old Brine | 物品名 |
| item.tanzhong.cabbage_seeds | 白菜种子 | Cabbage Seeds | 物品名 |
| item.tanzhong.radish_seeds | 白萝卜种子 | White Radish Seeds | 物品名 |
| item.tanzhong.cabbage | 白菜 | Napa Cabbage | 物品名 |
| item.tanzhong.white_radish | 白萝卜 | White Radish | 物品名 |
| item.tanzhong.pending_cabbage_jar | 待封白菜坛 | Unsealed Cabbage Jar | 物品名 |
| item.tanzhong.pending_radish_jar | 待封萝卜坛 | Unsealed Radish Jar | 物品名 |
| item.tanzhong.sealed_cabbage_jar | 封坛白菜 | Sealed Cabbage Jar | 物品名 |
| item.tanzhong.sealed_radish_jar | 封坛萝卜 | Sealed Radish Jar | 物品名 |
| item.tanzhong.pickled_cabbage | 酸菜 | Pickled Cabbage | 物品名 |
| item.tanzhong.pickled_radish | 泡萝卜 | Pickled Radish | 物品名 |
| item.tanzhong.aged_pickled_cabbage | 陈年酸菜 | Aged Pickled Cabbage | 物品名 |
| item.tanzhong.aged_pickled_radish | 陈年泡萝卜 | Aged Pickled Radish | 物品名 |
| item.tanzhong.half_pickled | 半成品渍物 | Half-Pickled Greens | 物品名 |
| tooltip.tanzhong.pending.hint | 右键封坛，按主世界游戏日熟成 | Right-click to seal; ripens by Overworld days | 待封坛 tooltip |
| tooltip.tanzhong.pending.brine | 主手封坛时副手持老卤：熟成更快、陈年率更高 | Hold Old Brine in the off hand while sealing: faster ripening, higher aged chance | 待封坛 tooltip |
| tooltip.tanzhong.sealed.corrupt | 封坛印记模糊……（无法开坛） | The seal is blurred... (cannot be opened) | 坏 NBT tooltip |
| tooltip.tanzhong.sealed.day | 封坛于第 %s 天 | Sealed on day %s | `%s`=SealedDay |
| tooltip.tanzhong.sealed.normal | 普通封坛：3 天正好，5 天超时 | Plain seal: ready at day 3, overdue at day 5 | tooltip |
| tooltip.tanzhong.sealed.brine | 老卤引子：2 天正好，4 天超时 | Brine starter: ready at day 2, overdue at day 4 | tooltip |
| tooltip.tanzhong.sealed.under | 已过 %s 天，还需 %s 天 | %s day(s) passed, %s more to go | `%s`=elapsed, remaining |
| tooltip.tanzhong.sealed.ready | 已过 %s 天，正可开坛（再过 %s 天超时） | %s day(s) passed - ready to open (overdue in %s day(s)) | `%s`=elapsed, days-to-overdue |
| tooltip.tanzhong.sealed.overdue | 已过 %s 天，已超时，可开坛 | %s day(s) passed - overdue, ready to open | `%s`=elapsed |
| tooltip.tanzhong.sealed.hint | 右键开坛 | Right-click to open | tooltip |
| tooltip.tanzhong.old_brine | 封坛时放在副手：缩短熟成 1 天，陈年概率 35% → 60% | Hold in off hand when sealing: -1 day to ripen, aged chance 35% -> 60% | 老卤 tooltip |
| tooltip.tanzhong.half_pickled | 火候未到，也能垫垫肚子；不能再封坛 | Not fully ripened, but still edible; cannot be resealed | 半成品 tooltip |
| message.tanzhong.sealed | 已封坛：第 %s 天，静候时光 | Sealed on day %s - let time do its work | 封坛动作栏 |
| message.tanzhong.sealed_with_brine | 已倒入老卤封坛：第 %s 天，熟成更快 | Sealed with old brine on day %s - faster ripening | 带卤封坛动作栏 |
| message.tanzhong.corrupt_seal | 封坛印记模糊，无法开坛（物品未消耗） | The seal is blurred and cannot be opened (item not consumed) | 坏 NBT 动作栏 |
| message.tanzhong.open.under | 开坛：火候未到，得到半成品渍物（已过 %s 天） | Opened: not ripe yet, got Half-Pickled Greens (%s day(s)) | 开坛动作栏 |
| message.tanzhong.open.basic | 开坛：正好！得到基础渍物（已过 %s 天） | Opened: just right! Got a basic pickle (%s day(s)) | 开坛动作栏 |
| message.tanzhong.open.aged | 开坛：陈香扑鼻！得到陈年渍物与老卤（已过 %s 天） | Opened: aged aroma! Got an aged pickle and Old Brine (%s day(s)) | 开坛动作栏 |

**物品提示（tooltip）行模板**（由 `SealedJarItem.appendTooltip` 与 `PendingJarItem.appendTooltip` 实现）：

| 状态 | 行模板（顺序） |
|---|---|
| 待封坛 | `tooltip.tanzhong.pending.hint` → `tooltip.tanzhong.pending.brine` |
| 封坛渍物·坏 NBT | `tooltip.tanzhong.sealed.corrupt` |
| 封坛渍物·合法，世界可用 | `tooltip.tanzhong.sealed.day(SealedDay)` → `normal`/`brine` → `under(elapsed, remaining)` / `ready(elapsed, overdue-elapsed)` / `overdue(elapsed)` → `hint` |
| 封坛渍物·world 为 null | `sealed.day` → `normal`/`brine` → `hint` |
| 老卤 / 半成品 | `tooltip.tanzhong.old_brine` / `tooltip.tanzhong.half_pickled` |

## 6. 1.20.1 API 核对清单

以下均已在本地 Yarn `1.20.1+build.10` 映射 jar 上用 `javap` 核对，并通过真实 `./gradlew build` 与专用服务器启动验证。

| API | 1.20.1 用法 | 状态 |
|---|---|---|
| 自定义数据 | `ItemStack.getOrCreateNbt()` / `getNbt()` / `NbtCompound` / `NbtElement.LONG_TYPE` / `NbtElement.BYTE_TYPE` | 已核实并测试 |
| 标识符 | 统一 `new Identifier("tanzhong", path)` | 已核实 |
| 注册 | `Registry.register(Registries.ITEM/BLOCK/ITEM_GROUP, ...)` | 已核实（服务器运行期 16/16 物品、4/4 配方） |
| 物品属性 | `Item.Settings.maxCount(int)`、`FoodComponent.Builder.hunger/saturationModifier/statusEffect(StatusEffectInstance, float).build()` | 已核实 |
| 交互 | `Item.use(World, PlayerEntity, Hand)` 返回 `TypedActionResult<ItemStack>`（`pass/success/fail`） | 已核实 |
| Tooltip | `Item.appendTooltip(ItemStack, @Nullable World, List<Text>, TooltipContext)`，`net.minecraft.client.item.TooltipContext` | 已核实 |
| 作物 | `CropBlock` 的 `getAgeProperty/getMaxAge/getSeedsItem/appendProperties`；`Properties.AGE_3`；`AliasedBlockItem(Block, Settings)` | 已核实 |
| 创造栏 | `FabricItemGroup.builder().icon(...).displayName(...).build()` + `ItemGroupEvents.modifyEntriesEvent(RegistryKey<ItemGroup>)` | 已核实 |
| 战利品注入 | `net.fabricmc.fabric.api.loot.v2.LootTableEvents.MODIFY`、`LootPool.builder()`、`ItemEntry.builder(ItemConvertible)`、`RandomChanceLootCondition.builder(float)`、`ConstantLootNumberProvider.create(float)` | 已核实 |
| 主世界时间 | `server.getOverworld().getTimeOfDay()`；`Math.floorDiv` | 已核实 |
| 背包发放 | `PlayerInventory.offerOrDrop(ItemStack)` | 已核实 |
| 声音/文本 | `World.playSound(...)`、`Text.translatable(...)`、`Formatting`、`user.sendMessage(text, true)` | 已核实 |

## 7. 验收标准（AC-xx）

> 状态说明：自动化可验证项已在本环境完成（见 `docs/ACCEPTANCE.md`）；带 ★ 的图形客户端交互项需在真实游戏/客户端中人工复核。

| 编号 | 玩家操作步骤 | 预期结果 |
|---|---|---|
| AC-01 ★ | 新世界空背包破坏草/高草/蕨 | 有机会获得白菜种子/白萝卜种子（各 12.5%），可开始种植 |
| AC-02 ★ | 在耕地上种下两种种子并等待成熟 | 作物按 age 0→3 生长，成熟后破坏掉落 1 作物 + 1–4 种子 |
| AC-03 ★ | 干海带块放入熔炉；5 个黏土球按十字合成；再合成两种待封坛 | 得到粗盐、陶坛、待封白菜坛/待封萝卜坛 |
| AC-04 ★ | 主手右键待封坛 | 变为封坛渍物；提示封坛日；tooltip 显示熟成进度；不可堆叠 |
| AC-05 ★ | 主手待封坛 + 副手老卤右键封坛（生存） | 老卤 -1，封坛物带老卤标记，tooltip 显示 2 天正好/4 天超时 |
| AC-06 ★ | 封坛当天右键开坛 | 得半成品渍物；封坛渍物恰好消耗 1 个 |
| AC-07 ★ | 封坛后 `/time set` 到第 3 天（或等待 3 天）右键开坛 | 正好得基础渍物（酸菜/泡萝卜） |
| AC-08 ★ | 封坛后跳到第 5 天并多次开坛 | 超时按 35% 概率得陈年渍物 + 老卤，否则基础渍物 |
| AC-09 ★ | 用老卤封坛后跳到第 4 天并多次开坛 | 按 60% 概率得陈年渍物 + 老卤，否则基础渍物 |
| AC-10 ★ | 睡眠跳夜后开坛 | 按实际主世界天数结算，不出现按现实时间结算 |
| AC-11 ★ | `/time set` 回拨到封坛日之前再开坛 | 已过天数钳 0，只得半成品，不刷成熟产物 |
| AC-12 ★ | 在下界/末地右键开坛 | 结果与主世界当前日期一致（读取主世界时间） |
| AC-13 ★ | 封坛后退出重进世界/服务器重启再开坛 | 封坛日仍在，按当前日期正确结算 |
| AC-14 ★ | 背包塞满后开坛（含出陈年+老卤） | 封坛渍物消耗，产物掉在脚边，不吞物不复制 |
| AC-15 ★ | 创造模式封坛与开坛 | 每次恰好转换/消耗 1 个封坛物，正常产出；老卤不消耗，不额外复制 |
| AC-16 ★ | 旁观模式右键待封坛/封坛物 | 无任何效果，物品不变 |
| AC-17 ★ | 手持多个待封坛右键 | 只封 1 个，其余待封坛数量 -1 |
| AC-18 ★ | 封坛物放入箱子/漏斗/展示框/死亡掉落后取回 | NBT 保留，tooltip 与开坛结果正确 |
| AC-19 ★ | 用 `/give` 给无 NBT 或错误 NBT 的封坛物右键 | 动作栏提示“封坛印记模糊”，不消耗、不结算；非法物品不得进入任何配方 |
| AC-20 ★ | 食用基础渍物/陈年渍物 | 恢复对应饥饿/饱和，并获得对应短时效果（速度/急迫 I，8–15 秒） |
| AC-21 | 运行 `./gradlew build`、`./gradlew test` | BUILD SUCCESSFUL；9 个单元测试全部通过 |
| AC-22 | 启动专用服务器 | 日志：坛中岁月运行期核对：物品 16/16，配方 4/4；无模组加载异常 |

## 8. 范围外（Out of Scope）

以下内容明确不属于首版 MVP，实现中均未加入，后续扩展也不得悄悄混入：

- 老卤品质词条与连续复用升级（如“三年老卤”“五年陈卤”）。
- 天气/温度/群系影响熟成、晒架、地窖。
- 酱、醋、糟、糖渍分支与宴席/村民交易。
- 复杂词条、交易系统、自定义 GUI、方块实体、每刻 tick 轮询、Mixin、睡眠事件、网络包。
- 世界/玩家持久数据（`PersistentState` / `SavedData` 等）——本模组所有状态都在物品 NBT 与世界时间上。
- NeoForge/Forge 兼容、专用服务器性能调优、配置文件。
- 原创美术贴图（首版全部跨命名空间引用原版占位贴图）。
