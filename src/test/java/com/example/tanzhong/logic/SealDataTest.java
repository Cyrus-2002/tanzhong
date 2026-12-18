package com.example.tanzhong.logic;

import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SealDataTest {
    @Test
    void missingOrWrongTypeIsInvalidWithoutMutatingNbt() {
        assertTrue(SealData.parse(null).isEmpty());
        NbtCompound empty = new NbtCompound();
        assertTrue(SealData.parse(empty).isEmpty());
        assertTrue(empty.getKeys().isEmpty());

        NbtCompound wrongType = new NbtCompound();
        wrongType.putString(SealData.KEY_SEALED_DAY, "3");
        assertTrue(SealData.parse(wrongType).isEmpty());
        assertTrue(wrongType.contains(SealData.KEY_SEALED_DAY));

        NbtCompound negative = new NbtCompound();
        negative.putLong(SealData.KEY_SEALED_DAY, -1L);
        assertTrue(SealData.parse(negative).isEmpty());
        assertTrue(negative.contains(SealData.KEY_SEALED_DAY));
    }

    @Test
    void roundTripPlainAndBrine() {
        NbtCompound plain = new NbtCompound();
        SealData.writeTo(plain, 42L, false);
        assertEquals(Optional.of(new SealData.Data(42L, false)), SealData.parse(plain));
        assertEquals(42L, plain.getLong(SealData.KEY_SEALED_DAY));
        assertFalse(plain.contains(SealData.KEY_BRINE));

        NbtCompound brine = new NbtCompound();
        SealData.writeTo(brine, 7L, true);
        assertEquals(Optional.of(new SealData.Data(7L, true)), SealData.parse(brine));
        assertEquals(7L, brine.getLong(SealData.KEY_SEALED_DAY));
        assertTrue(brine.getBoolean(SealData.KEY_BRINE));

        // 再写回普通封坛会清除 Brine 标记
        SealData.writeTo(brine, 8L, false);
        assertEquals(Optional.of(new SealData.Data(8L, false)), SealData.parse(brine));
        assertFalse(brine.contains(SealData.KEY_BRINE));
    }

    @Test
    void wrongBrineTypeIsInvalid() {
        NbtCompound nbt = new NbtCompound();
        nbt.putLong(SealData.KEY_SEALED_DAY, 5L);
        nbt.putString(SealData.KEY_BRINE, "yes");
        assertTrue(SealData.parse(nbt).isEmpty());
    }
}
