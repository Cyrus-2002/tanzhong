<div align="center">

# 🫙 坛中岁月 · Tan Zhong

**把「时间」当成一味食材的 Minecraft Fabric 模组**

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-6fa84e?style=flat-square)
![Fabric](https://img.shields.io/badge/Fabric%20Loader-0.20.1-c97845?style=flat-square)
![Fabric API](https://img.shields.io/badge/Fabric%20API-0.92.13%2B1.20.1-f2c14e?style=flat-square)
![Java](https://img.shields.io/badge/Java-17-4b8bbe?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-2b2118?style=flat-square)
![Tests](https://img.shields.io/badge/Tests-9%2F9%20passed-3f7d48?style=flat-square)

```
      ┌───────────────┐
      │   坛 中 岁 月   │
   ┌──┴───────────────┴──┐
   │   🥬 时间 × 耐心 🥬   │
   └─────────────────────┘
      静候几个游戏日，开坛见分晓 ~
```

[🌐 在线项目页](https://37qc82y3b8loxg4cwyj.traesite.cn) · [📦 下载模组](release/tanzhong-1.0.0.jar) · [📄 项目白皮书 PDF](release/tanzhong-guide.pdf) · [🎨 本地项目页](site/index.html)

</div>

---

## 🥒 这是一坛什么菜？

《坛中岁月》是一个适用于 **Minecraft Java 1.20.1 / Fabric** 的原创内容模组。

它不卷菜谱数量，只想认真回答一个问题：**同一坛菜，在第 0 天、第 3 天、第 5 天开坛，会变成什么？**

> 种菜 → 加盐封坛 → 等上几个游戏日 → 开坛 → 留卤 → 再封

你会在主世界写下「封坛日」，时间替你慢慢腌入味：
- 开早了，是一碗还能垫肚子的 **半成品渍物**；
- 开得刚刚好，是脆生生的 **酸菜 / 泡萝卜**；
- 开晚了，有概率「陈香扑鼻」，得到 **陈年渍物 + 老卤**；
- 老卤放副手再封下一坛，熟成更快、陈年更香，代代相传～

> 🌟 **本模组已上线项目主页**：<https://37qc82y3b8loxg4cwyj.traesite.cn>  
> 页面里有超可爱的 **开坛模拟器**（拖一拖天数、点一点开坛），还有 16 件物品的像素图鉴，欢迎去玩！

---

## ✨ 可爱亮点一览

| | 亮点 | 说明 |
|---|---|---|
| 🌱 | **2 种作物** | 白菜、白萝卜，种在耕地上，4 个生长阶段（age 0–3），成熟还能收 1–4 颗种子 |
| 🧂 | **4 条配方** | 干海带块烧粗盐、5 黏土球做陶坛、陶坛 + 粗盐 + 菜 = 待封坛 |
| 🫙 | **16 件物品** | 材料、种子、作物、待封坛、封坛渍物、基础渍物、陈年渍物、半成品、老卤，一家子整整齐齐 |
| ⏳ | **只按主世界游戏日熟成** | 封坛日 = `floorDiv(dayTime, 24000)`，不读现实时间；睡觉跳夜、`/time set`、下界开坛、重启服务器都按同一口径 |
| 🍶 | **老卤魔法** | 主手封坛 + 副手老卤：正好 3→2 天、超时 5→4 天、陈年概率 **35% → 60%**；陈年开坛又返还 1 个老卤 |
| 🍽️ | **克制的食物增益** | 酸菜速度 I 10 秒、泡萝卜急迫 I 8 秒、陈年渍物 15 秒；没有免费药水，只有刚好够你多挖两铲子的暖意 |
| 🏷️ | **看得见的熟成进度** | 封坛物 tooltip 会告诉你封坛第几天、已过几天、还需几天 / 何时超时；只读计算，绝不乱改 NBT |
| 🛡️ | **不吞物、不复制** | 坏 NBT 不结算不消耗；背包满时产物掉脚边；封坛/陈年/老卤 `maxCount 1` 且不进任何配方；创造模式也不额外复制 |
| 🎨 | **独立创造标签** | 创造模式物品栏新增「坛中岁月」页签，图标是一只封着老卤的封坛白菜 |
| 🧪 | **小身材大安心** | 9 项单元测试全过、专用服务器运行期核对 16/16 物品与 4/4 配方、0 Mixin、0 方块实体 |

---

## 🎬 小剧场：一坛酸菜的一生

```text
第 0 天 · 晴
  你：种下白菜种子，浇水，等它慢慢长大。
  白菜：（努力进行 age 0 → 1 → 2 → 3 的光合作用）
  你：收获白菜，烧一点粗盐，捏一只陶坛。
  你：陶坛 + 粗盐 + 白菜 → 待封白菜坛。
  你：右键！咔哒一声——
  封坛白菜：已封坛：第 0 天，静候时光。

第 2 天 · 多云
  封坛白菜：已过 2 天，还需 1 天。
  你：忍住！再等等…

第 3 天 · 晴
  你：开坛！
  封坛白菜：开坛：正好！得到基础渍物（已过 3 天）
  你：获得「酸菜 ×1」，速度 I 10 秒，感觉能多挖两铲子。

第 5 天 · 又开了一坛（这次用了老卤）
  封坛白菜：已过 4 天，已超时，可开坛。
  你：开坛！
  叮——陈香扑鼻！获得「陈年酸菜 + 老卤」。
  老卤：嘿嘿，下一坛继续找我呀。
```

---

## 📖 玩法说明书

### 1. 熟成三档

| 档位 | 普通封坛 | 副手老卤封坛 | 开坛产出 |
|---|---|---|---|
| 不足 | 0–2 天 | 0–1 天 | 半成品渍物 ×1 |
| 正好 | 3–4 天 | 2–3 天 | 酸菜 / 泡萝卜 ×1 |
| 超时 · 陈年 | ≥5 天，roll < 35% | ≥4 天，roll < 60% | 陈年渍物 ×1 + 老卤 ×1 |
| 超时 · 未陈年 | ≥5 天，roll ≥ 35% | ≥4 天，roll ≥ 60% | 基础渍物 ×1 |

- 天数差 = `max(0, 当前主世界日 - 封坛日)`，`/time set` 回拨会把差值钳到 0，刷不出成熟产物～
- 随机数 `roll` 由服务端随机源产生，范围 `[0, 1)`，**恰好等于阈值不算陈年**。
- 超时开坛才掷随机数；不足/正好档位结果固定。

### 2. 时间口径小表格

| 场景 | 会发生什么 |
|---|---|
| 跨日边界 | 第 0 天 23990 刻封坛 → 封坛日 0；次日 10 刻开坛 → 开坛日 1，已过 1 天，还是半成品 |
| 睡觉跳夜 | `dayTime` 自然跳到次日清晨，下次开坛按新天数算 |
| `/time set` 回拨 | 已过天数钳为 0，只得半成品，不会白嫖陈年 |
| 下界 / 末地开坛 | 统一读主世界 `dayTime`，结果与主世界一致 |
| 退出重进 / 重启服务器 | 封坛日保存在物品 NBT 里，回来继续熟成 |
| 背包塞满开坛 | 封坛渍物消耗，产物掉在脚边，不吞不丢 |

### 3. 坛子百货铺（16 件物品全图鉴）

| 物品 | 像素小人 | 堆叠 | 干什么用 / 吃下去怎样 |
|---|---|---:|---|
| 粗盐 `coarse_salt` | <img src="site/assets/salt.png" width="44" height="44" alt="粗盐"> | 64 | 烧干海带块获得；待封坛材料 |
| 陶坛 `clay_jar` | <img src="site/assets/clay_jar.png" width="44" height="44" alt="陶坛"> | 16 | 5 个黏土球十字合成；待封坛材料 |
| 白菜种子 `cabbage_seeds` | <img src="site/assets/cabbage_seeds.png" width="44" height="44" alt="白菜种子"> | 64 | 打草 12.5% 掉落；种下长白菜 |
| 白萝卜种子 `radish_seeds` | <img src="site/assets/radish_seeds.png" width="44" height="44" alt="白萝卜种子"> | 64 | 打草独立 12.5% 掉落；种下长白萝卜 |
| 白菜 `cabbage` | <img src="site/assets/cabbage.png" width="44" height="44" alt="白菜"> | 64 | 生吃 2 饥饿 / 0.2 饱和；封坛主料 |
| 白萝卜 `white_radish` | <img src="site/assets/radish.png" width="44" height="44" alt="白萝卜"> | 64 | 生吃 2 饥饿 / 0.2 饱和；封坛主料 |
| 待封白菜坛 `pending_cabbage_jar` | <img src="site/assets/pending_cabbage.png" width="44" height="44" alt="待封白菜坛"> | 16 | 右键封坛；多个只封 1 个 |
| 待封萝卜坛 `pending_radish_jar` | <img src="site/assets/pending_radish.png" width="44" height="44" alt="待封萝卜坛"> | 16 | 右键封坛；多个只封 1 个 |
| 封坛白菜 `sealed_cabbage_jar` | <img src="site/assets/sealed_cabbage.png" width="44" height="44" alt="封坛白菜"> | 1 | 带 `SealedDay` / `Brine` NBT；右键开坛 |
| 封坛萝卜 `sealed_radish_jar` | <img src="site/assets/sealed_radish.png" width="44" height="44" alt="封坛萝卜"> | 1 | 带 `SealedDay` / `Brine` NBT；右键开坛 |
| 酸菜 `pickled_cabbage` | <img src="site/assets/pickled_cabbage.png" width="44" height="44" alt="酸菜"> | 64 | 5 饥饿 / 0.6 饱和 + **速度 I 10 秒** |
| 泡萝卜 `pickled_radish` | <img src="site/assets/pickled_radish.png" width="44" height="44" alt="泡萝卜"> | 64 | 4 饥饿 / 0.5 饱和 + **急迫 I 8 秒** |
| 陈年酸菜 `aged_pickled_cabbage` | <img src="site/assets/aged_cabbage.png" width="44" height="44" alt="陈年酸菜"> | 1 | 7 饥饿 / 0.8 饱和 + **速度 I 15 秒** |
| 陈年泡萝卜 `aged_pickled_radish` | <img src="site/assets/aged_radish.png" width="44" height="44" alt="陈年泡萝卜"> | 1 | 6 饥饿 / 0.7 饱和 + **急迫 I 15 秒** |
| 半成品渍物 `half_pickled` | <img src="site/assets/half_pickled.png" width="44" height="44" alt="半成品渍物"> | 64 | 2 饥饿 / 0.2 饱和；不能再封坛，也没配方要它 |
| 老卤 `old_brine` | <img src="site/assets/old_brine.png" width="44" height="44" alt="老卤"> | 1 | 封坛时副手携带：熟成 -1 天、陈年率 35% → 60% |

> 小提示：封坛渍物、陈年渍物与老卤不可堆叠，也**永远不会出现在任何配方里**，所以 NBT 不会因为合成被洗掉～

### 4. 配方小厨房

| 成品 | 怎么做 | 小贴士 |
|---|---|---|
| 粗盐 ×1 | 熔炉烧炼 **干海带块**，200 tick，0.2 经验 | 已核实 1.20.1 原版没有同输入烧炼配方，放心烧！ |
| 陶坛 ×1 | 5 个 **黏土球** 摆成十字形 | 最多带 16 个，慢慢装 |
| 待封白菜坛 ×1 | 陶坛 + 粗盐 + 白菜（无序） | 主手右键封坛 |
| 待封萝卜坛 ×1 | 陶坛 + 粗盐 + 白萝卜（无序） | 主手右键封坛 |

**种子从哪来？** 空背包新世界打草、高草、蕨、大蕨：白菜种子 12.5%，白萝卜种子独立 12.5%。成熟作物破坏后掉 1 个作物 + 1–4 颗种子（受时运加成），不覆盖任何原版战利品表。

---

## 🚀 怎么装进游戏？

### 你需要准备

- Minecraft **Java 版 1.20.1**
- **Java 17**
- **Fabric Loader** ≥ 0.15.0（验证版本 0.20.1）
- **Fabric API** `0.92.13+1.20.1`

### 三步开坛

1. 安装 Fabric Loader 1.20.1（官方 Installer 或 PCL2 / HMCL / Prism 的 Fabric 安装）。
2. 下载 [Fabric API 0.92.13+1.20.1](https://modrinth.com/mod/fabric-api/version/0.92.13+1.20.1)，放进 `mods/`。
3. 下载 **[tanzhong-1.0.0.jar](release/tanzhong-1.0.0.jar)**，也放进 `mods/`（不要解压！），用 Fabric 配置启动游戏。

> 🍀 **1.20.1 联机提醒**：本模组添加了自定义物品与方块，联机时**客户端和服务端都要放同一个 jar**，原版客户端不能直连哦。专用服务器端同样安装 Fabric Server + Fabric API + 本模组即可。

### 进入游戏后

- 打开创造模式物品栏，找到 **「坛中岁月」** 标签页（图标是封坛白菜）；
- 或开生存新世界，找一片草地打草拿种子，从零开始封一坛；
- 想快速试开坛，可以用 `/time set day` 调到对应天数再右键开坛。

---

## 🛠️ 给爱折腾的开发者

### 技术栈

| 项目 | 版本 |
|---|---|
| Minecraft | 1.20.1 |
| Mappings | Yarn `1.20.1+build.10` |
| Fabric Loader | 0.20.1 |
| Fabric API | `0.92.13+1.20.1` |
| Fabric Loom | 1.10.5 |
| Gradle Wrapper | 8.14.6 |
| Java | 17 |
| 数据生成 | 无（配方 / 模型 / 战利品表 / 语言全部手写 JSON） |
| Mixin / 方块实体 / 持久数据 | 全部 0 |

### 自己构建

```bash
export JAVA_HOME=/path/to/jdk17

./gradlew clean build   # 产物：build/libs/tanzhong-1.0.0.jar
./gradlew test          # 9 项单元测试：RipeningRules 6 + SealData 3
./gradlew runServer     # 先在 run/eula.txt 写 eula=true 哦
```

### 代码地图

```text
tanzhong/
├── src/main/java/com/example/tanzhong/
│   ├── TanZhong.java              # 入口 + 运行期核对日志
│   ├── registry/                  # ModBlocks · ModItems · ModItemGroups
│   ├── block/                     # CabbageCropBlock · RadishCropBlock
│   ├── item/                      # PendingJarItem · SealedJarItem · TooltipItem
│   ├── event/                     # SeedDropHandler（LootTableEvents.MODIFY）
│   └── logic/                     # RipeningRules · SealData（纯逻辑，可单测）
├── src/test/java/.../logic/       # RipeningRulesTest · SealDataTest
├── src/main/resources/            # assets（模型/语言/图标）+ data（配方/战利品表）
├── docs/                          # 设计 · 构建事实 · 复审计与验收
├── release/                       # 成品 jar + 项目白皮书 PDF
├── site/                          # 可独立部署的可爱项目页（含开坛模拟器）
├── build.gradle · settings.gradle · gradle.properties · gradlew
└── README.md
```

### 核心规则长这样

```java
// RipeningRules.evaluate（简化版）
int fresh   = brine ? 2 : 3;
int overdue = brine ? 4 : 5;
float chance = brine ? 0.60F : 0.35F;
if (elapsed < fresh)   return Outcome.UNDER;   // 半成品渍物
if (elapsed < overdue) return Outcome.BASIC;   // 基础渍物
return agedRoll < chance ? Outcome.AGED : Outcome.BASIC; // 陈年 + 老卤 或 基础
```

### 复审计小报告 📋

交付前又独立检查了一轮，修了这些小毛病：

- 🖼️ 补上了 `icon.png`（像素陶坛图标，128×128）
- 🧪 抽出 `SealData.parse` / `writeTo` 纯函数，新增 3 项 NBT 契约测试
- 🧷 换掉不兼容的新版 Loom 模板，改用经典 Loom 1.10.5 + Gradle 8.14.6 + Yarn
- 🧹 移除了 `gradle.properties` 里的本机路径与代理配置，工程可移植
- 🔍 全量扫描原版 1.20.1 配方，确认干海带块烧炼无冲突
- 📋 新增服务端启动日志核对：**物品 16/16，配方 4/4**

**实测结果**：`./gradlew clean build` 成功；9/9 单元测试通过；Fabric 1.20.1 专用服务器真实启动，`Done (29.104s)!`，无模组异常。  
**诚实小声明**：构建环境无图形界面，右键交互、粒子/音效、物品栏视觉等 18 项客户端实机验收标为「待实机」，没有冒充通过～ 详细 22 条 AC 见 [docs/ACCEPTANCE.md](docs/ACCEPTANCE.md)。

---

## 📚 文档书架

| 文档 | 里面有什么 |
|---|---|
| [docs/DESIGN.md](docs/DESIGN.md) | 完整设计契约：决策记录、规则数值、16 物品注册表、NBT 状态机、配方、37 键文案、API 核对、22 条 AC、范围外清单 |
| [docs/BUILD_FACTS.md](docs/BUILD_FACTS.md) | 版本、模板来源、dried_kelp_block 冲突核实、代码布局 |
| [docs/ACCEPTANCE.md](docs/ACCEPTANCE.md) | 独立复审计 6 项发现与修复、真实命令输出、AC 验收表、人工实机步骤 |
| [site/index.html](site/index.html) | 线上同款可爱项目页（可离线打开，含开坛模拟器与物品图鉴） |
| [release/tanzhong-guide.pdf](release/tanzhong-guide.pdf) | 8 页专业项目白皮书（封面 / 目录 / 规则 / 架构 / 复审计 / 安装） |
| [release/tanzhong-1.0.0.jar](release/tanzhong-1.0.0.jar) | 可直接安装的模组成品 |

---

## 🍂 已知限制 & 范围外

**v1.0.0 明确不做**（不是 bug，是边界～）：

- 老卤品质词条与连续复用升级（如三年老卤、五年陈卤）
- 天气 / 温度 / 群系影响熟成、晒架、地窖
- 酱、醋、糟、糖渍分支与宴席 / 村民交易
- 复杂词条、自定义 GUI、方块实体、每刻 tick、Mixin、网络包
- 世界 / 玩家持久数据（`PersistentState` / `SavedData`）
- NeoForge / Forge 兼容
- 原创美术贴图（首版跨命名空间引用原版贴图占位，可无痛替换）

**已知限制**：图形客户端实机体验需按 [docs/ACCEPTANCE.md](docs/ACCEPTANCE.md) 的人工步骤复核；1.20.1 联机需要客户端与服务端同装同一个 jar。

---

## 📜 许可

MIT License，见 [LICENSE](LICENSE)。  
Minecraft 是 Mojang Studios 的商标，本项目为非官方作品，请遵循 Minecraft EULA 与 Fabric 社区规范。

<div align="center">

**愿你坛坛好味，岁岁有余。**  
`🫙 · 🥬 · 🧂 · ⏳ · 🍶`

</div>
