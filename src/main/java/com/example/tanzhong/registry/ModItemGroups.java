package com.example.tanzhong.registry;

import com.example.tanzhong.TanZhong;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModItemGroups {
    public static final RegistryKey<ItemGroup> TANZHONG_GROUP_KEY =
            RegistryKey.of(RegistryKeys.ITEM_GROUP, new Identifier(TanZhong.MOD_ID, "main"));

    private ModItemGroups() {
    }

    public static void register() {
        Registry.register(Registries.ITEM_GROUP, TANZHONG_GROUP_KEY, FabricItemGroup.builder()
                .icon(ModItems::iconStack)
                .displayName(Text.translatable("itemGroup.tanzhong"))
                .build());
        ItemGroupEvents.modifyEntriesEvent(TANZHONG_GROUP_KEY).register(entries -> {
            for (var item : ModItems.groupEntries()) {
                entries.add(new ItemStack(item));
            }
        });
    }
}
