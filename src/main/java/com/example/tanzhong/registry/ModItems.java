package com.example.tanzhong.registry;

import com.example.tanzhong.TanZhong;
import com.example.tanzhong.item.PendingJarItem;
import com.example.tanzhong.item.SealedJarItem;
import com.example.tanzhong.item.TooltipItem;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    private static final List<Item> GROUP_ENTRIES = new ArrayList<>();

    public static final Item COARSE_SALT = simple("coarse_salt", new Item(new Item.Settings()));
    public static final Item CLAY_JAR = simple("clay_jar", new Item(new Item.Settings().maxCount(16)));
    public static final Item OLD_BRINE = simple("old_brine",
            new TooltipItem(new Item.Settings().maxCount(1), "tooltip.tanzhong.old_brine"));

    public static final Item CABBAGE_SEEDS = simple("cabbage_seeds",
            new AliasedBlockItem(ModBlocks.CABBAGE_CROP, new Item.Settings()));
    public static final Item RADISH_SEEDS = simple("radish_seeds",
            new AliasedBlockItem(ModBlocks.RADISH_CROP, new Item.Settings()));

    public static final Item CABBAGE = simple("cabbage",
            new Item(new Item.Settings().food(food(2, 0.2F))));
    public static final Item WHITE_RADISH = simple("white_radish",
            new Item(new Item.Settings().food(food(2, 0.2F))));

    public static final Item PICKLED_CABBAGE = simple("pickled_cabbage",
            new Item(new Item.Settings().food(effectFood(5, 0.6F, StatusEffects.SPEED, 200))));
    public static final Item PICKLED_RADISH = simple("pickled_radish",
            new Item(new Item.Settings().food(effectFood(4, 0.5F, StatusEffects.HASTE, 160))));
    public static final Item AGED_PICKLED_CABBAGE = simple("aged_pickled_cabbage",
            new Item(new Item.Settings().maxCount(1)
                    .food(effectFood(7, 0.8F, StatusEffects.SPEED, 300))));
    public static final Item AGED_PICKLED_RADISH = simple("aged_pickled_radish",
            new Item(new Item.Settings().maxCount(1)
                    .food(effectFood(6, 0.7F, StatusEffects.HASTE, 300))));
    public static final Item HALF_PICKLED = simple("half_pickled",
            new TooltipItem(new Item.Settings().food(food(2, 0.2F)), "tooltip.tanzhong.half_pickled"));

    public static final Item SEALED_CABBAGE_JAR = simple("sealed_cabbage_jar",
            new SealedJarItem(PICKLED_CABBAGE, AGED_PICKLED_CABBAGE, new Item.Settings().maxCount(1)));
    public static final Item SEALED_RADISH_JAR = simple("sealed_radish_jar",
            new SealedJarItem(PICKLED_RADISH, AGED_PICKLED_RADISH, new Item.Settings().maxCount(1)));

    public static final Item PENDING_CABBAGE_JAR = simple("pending_cabbage_jar",
            new PendingJarItem(SEALED_CABBAGE_JAR, new Item.Settings().maxCount(16)));
    public static final Item PENDING_RADISH_JAR = simple("pending_radish_jar",
            new PendingJarItem(SEALED_RADISH_JAR, new Item.Settings().maxCount(16)));

    private ModItems() {
    }

    private static Item simple(String path, Item item) {
        GROUP_ENTRIES.add(item);
        return item;
    }

    private static FoodComponent food(int hunger, float saturation) {
        return new FoodComponent.Builder().hunger(hunger).saturationModifier(saturation).build();
    }

    private static FoodComponent effectFood(int hunger, float saturation, StatusEffect effect, int durationTicks) {
        return new FoodComponent.Builder()
                .hunger(hunger)
                .saturationModifier(saturation)
                .statusEffect(new StatusEffectInstance(effect, durationTicks, 0), 1.0F)
                .build();
    }

    public static void register() {
        register("coarse_salt", COARSE_SALT);
        register("clay_jar", CLAY_JAR);
        register("old_brine", OLD_BRINE);
        register("cabbage_seeds", CABBAGE_SEEDS);
        register("radish_seeds", RADISH_SEEDS);
        register("cabbage", CABBAGE);
        register("white_radish", WHITE_RADISH);
        register("pickled_cabbage", PICKLED_CABBAGE);
        register("pickled_radish", PICKLED_RADISH);
        register("aged_pickled_cabbage", AGED_PICKLED_CABBAGE);
        register("aged_pickled_radish", AGED_PICKLED_RADISH);
        register("half_pickled", HALF_PICKLED);
        register("sealed_cabbage_jar", SEALED_CABBAGE_JAR);
        register("sealed_radish_jar", SEALED_RADISH_JAR);
        register("pending_cabbage_jar", PENDING_CABBAGE_JAR);
        register("pending_radish_jar", PENDING_RADISH_JAR);
    }

    private static void register(String path, Item item) {
        Registry.register(Registries.ITEM, new Identifier(TanZhong.MOD_ID, path), item);
    }

    public static List<Item> groupEntries() {
        return List.copyOf(GROUP_ENTRIES);
    }

    public static ItemStack iconStack() {
        return new ItemStack(SEALED_CABBAGE_JAR);
    }
}
