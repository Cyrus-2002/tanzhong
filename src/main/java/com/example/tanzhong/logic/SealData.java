package com.example.tanzhong.logic;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 封坛物品 NBT 契约（1.20.1 NBT，非 Data Components）。
 * 键名区分大小写：SealedDay (long，必填，>=0)，Brine (boolean/byte，可选，缺省 false)。
 */
public final class SealData {
    public static final String KEY_SEALED_DAY = "SealedDay";
    public static final String KEY_BRINE = "Brine";

    private SealData() {
    }

    public record Data(long sealedDay, boolean brine) {
    }

    public static void write(ItemStack stack, long sealedDay, boolean brine) {
        writeTo(stack.getOrCreateNbt(), sealedDay, brine);
    }

    public static void writeTo(NbtCompound nbt, long sealedDay, boolean brine) {
        nbt.putLong(KEY_SEALED_DAY, sealedDay);
        if (brine) {
            nbt.putBoolean(KEY_BRINE, true);
        } else {
            nbt.remove(KEY_BRINE);
        }
    }

    /**
     * 只读解析：不创建、不清空 NBT；缺键、类型错误或负数封坛日返回 empty 视为损坏。
     */
    public static Optional<Data> read(ItemStack stack) {
        return parse(stack.getNbt());
    }

    public static Optional<Data> parse(@Nullable NbtCompound nbt) {
        if (nbt == null) {
            return Optional.empty();
        }
        if (!nbt.contains(KEY_SEALED_DAY, NbtElement.LONG_TYPE)) {
            return Optional.empty();
        }
        long sealedDay = nbt.getLong(KEY_SEALED_DAY);
        if (sealedDay < 0L) {
            return Optional.empty();
        }
        boolean brine = false;
        if (nbt.contains(KEY_BRINE, NbtElement.BYTE_TYPE)) {
            brine = nbt.getBoolean(KEY_BRINE);
        } else if (nbt.contains(KEY_BRINE)) {
            return Optional.empty();
        }
        return Optional.of(new Data(sealedDay, brine));
    }
}
