# 坛中岁月（Tan Zhong）构建事实 · BUILD_FACTS

> 实际执行环境：Linux 容器（非文档假设的 Windows 11），Temurin JDK 17.0.20.1（mise 安装），Gradle 由 Wrapper 提供。
> 模板来源：Fabric 官方 `fabric-example-mod` 1.20.1 分支（2026-12 拉取）；该分支最新模板已改用 `net.fabricmc.fabric-loom-remap` + Mojang mappings + Gradle 9.8.2，与本项目“Yarn + JDK 17”基线不兼容；因此仅复用 Wrapper/目录约定，构建脚本改用经典 **Fabric Loom 1.10.5** + Yarn + Gradle Wrapper 8.14.6。见 `docs/ACCEPTANCE.md` 偏差记录。

project_dir: /workspace/mc_mods/tanzhong
template_source: Fabric 官方 fabric-example-mod 1.20.1 分支（改用经典 Loom 1.10.5 + Yarn）
template_options: 单源集（无 split client source set）；无 client 入口；无 Mixin；手写资源（未启用 datagen）
gradle_wrapper_version: 8.14.6
minecraft_version: 1.20.1
yarn_mappings: 1.20.1+build.10
loader_version: 0.20.1
fabric_api_version: 0.92.13+1.20.1
loom_version: 1.10.5
java_home_method: 本机构建时通过环境变量 JAVA_HOME 指向 JDK 17（未写入 gradle.properties，保持工程可移植）
build_command: ./gradlew clean build
jar_path: build/libs/tanzhong-1.0.0.jar
has_client_source_split: no
assets_dir: src/main/resources/assets
data_dir: src/main/resources/data
has_datagen: no
datagen_output_dir: none
datagen_conclusion: 手写 JSON（配方、战利品表、模型、方块状态、语言）
has_junit: yes
junit_evidence: build.gradle 中 testImplementation org.junit.jupiter:junit-jupiter:5.10.2、testRuntimeOnly junit-platform-launcher、test { useJUnitPlatform() }；./gradlew test 通过 9 项
dried_kelp_block_smelting_recipe_exists: no
dried_kelp_related_recipe_ids: minecraft:dried_kelp_from_smelting（kelp→dried_kelp）；minecraft:dried_kelp_from_smoking；minecraft:dried_kelp_from_campfire_cooking；minecraft:dried_kelp（dried_kelp_block→9 dried_kelp）；minecraft:dried_kelp_block（9 dried_kelp→block）。全量扫描 data/minecraft/recipes/*.json：仅 dried_kelp.json 与 dried_kelp_block.json 引用 dried_kelp_block，均非烧炼输入，无冲突。
vanilla_crop_reference_paths: data/minecraft/loot_tables/blocks/beetroots.json；data/minecraft/loot_tables/blocks/wheat.json；assets/minecraft/blockstates/beetroots.json；assets/minecraft/models/block/beetroots_stage0..3.json；assets/minecraft/models/block/crop.json
entry_class: com.example.tanzhong.TanZhong
registry_package: com.example.tanzhong.registry
code_layout: com.example.tanzhong（入口）/ registry（ModBlocks、ModItems、ModItemGroups）/ block（CabbageCropBlock、RadishCropBlock）/ item（PendingJarItem、SealedJarItem、TooltipItem）/ event（SeedDropHandler）/ logic（RipeningRules、SealData，纯逻辑）/ 资源 assets/tanzhong/{lang,models,blockstates,icon.png} 与 data/tanzhong/{recipes,loot_tables/blocks}
notes: 运行期服务器核对：物品 16/16、配方 4/4；主世界读取 server.getOverworld().getTimeOfDay()；无 Mixin、无方块实体、无世界持久数据；fabric.mod.json depends fabricloader >=0.15.0、minecraft ~1.20.1、java >=17、fabric-api *。
