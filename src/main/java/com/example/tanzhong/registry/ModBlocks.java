package com.example.tanzhong.registry;

import com.example.tanzhong.TanZhong;
import com.example.tanzhong.block.CabbageCropBlock;
import com.example.tanzhong.block.RadishCropBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class ModBlocks {
    public static final Block CABBAGE_CROP = new CabbageCropBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.DARK_GREEN).noCollision().ticksRandomly().breakInstantly()
            .sounds(BlockSoundGroup.CROP));
    public static final Block RADISH_CROP = new RadishCropBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.DARK_GREEN).noCollision().ticksRandomly().breakInstantly()
            .sounds(BlockSoundGroup.CROP));

    private ModBlocks() {
    }

    public static void register() {
        Registry.register(Registries.BLOCK, new Identifier(TanZhong.MOD_ID, "cabbage_crop"), CABBAGE_CROP);
        Registry.register(Registries.BLOCK, new Identifier(TanZhong.MOD_ID, "radish_crop"), RADISH_CROP);
    }
}
