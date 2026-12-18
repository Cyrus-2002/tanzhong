package com.example.tanzhong;

import com.example.tanzhong.event.SeedDropHandler;
import com.example.tanzhong.registry.ModBlocks;
import com.example.tanzhong.registry.ModItemGroups;
import com.example.tanzhong.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;

public class TanZhong implements ModInitializer {
    public static final String MOD_ID = "tanzhong";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModItemGroups.register();
        SeedDropHandler.register();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            long itemCount = Registries.ITEM.stream()
                    .filter(item -> Registries.ITEM.getId(item).getNamespace().equals(MOD_ID))
                    .count();
            List<Identifier> recipeIds = server.getRecipeManager().keys()
                    .filter(id -> id.getNamespace().equals(MOD_ID))
                    .sorted(Comparator.comparing(Identifier::toString))
                    .toList();
            LOGGER.info("坛中岁月运行期核对：物品 {}/16，配方 {}/4 -> {}", itemCount, recipeIds.size(), recipeIds);
        });
        LOGGER.info("坛中岁月（Tan Zhong）已加载：16 件物品、2 种作物、封坛熟成规则就绪。");
    }
}
