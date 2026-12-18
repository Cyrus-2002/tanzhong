package com.example.tanzhong.event;

import com.example.tanzhong.registry.ModItems;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * 空背包新世界的种子来源：破坏草/高草/蕨时有 12.5% 概率掉落对应种子（Fabric LootTableEvents.MODIFY，1.20.1 v2 包）。
 */
public final class SeedDropHandler {
    public static final float SEED_DROP_CHANCE = 0.125F;
    private static final Set<Identifier> TARGET_TABLES = Set.of(
            new Identifier("minecraft", "blocks/grass"),
            new Identifier("minecraft", "blocks/tall_grass"),
            new Identifier("minecraft", "blocks/fern"),
            new Identifier("minecraft", "blocks/large_fern")
    );

    private SeedDropHandler() {
    }

    public static void register() {
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, tableBuilder, source) -> {
            if (!TARGET_TABLES.contains(id)) {
                return;
            }
            tableBuilder.pool(LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1.0F))
                    .with(ItemEntry.builder(ModItems.CABBAGE_SEEDS))
                    .conditionally(RandomChanceLootCondition.builder(SEED_DROP_CHANCE))
                    .build());
            tableBuilder.pool(LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1.0F))
                    .with(ItemEntry.builder(ModItems.RADISH_SEEDS))
                    .conditionally(RandomChanceLootCondition.builder(SEED_DROP_CHANCE))
                    .build());
        });
    }
}
