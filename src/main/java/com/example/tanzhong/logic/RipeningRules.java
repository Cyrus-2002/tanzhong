package com.example.tanzhong.logic;

/**
 * 纯逻辑熟成规则（不依赖 Minecraft 类，便于单元测试）。
 *
 * 规则来自 docs/DESIGN.md §1：
 *  - 时间口径：封坛日 = floorDiv(主世界 dayTime, 24000)，按整天差结算；负差值钳到 0。
 *  - 未用老卤：不足 3 天 = 半成品；3–4 天 = 基础渍物；≥5 天超时，35% 概率陈年（陈年渍物 + 老卤）。
 *  - 使用老卤：不足 2 天 = 半成品；2–3 天 = 基础渍物；≥4 天超时，60% 概率陈年（陈年渍物 + 老卤）。
 *  - 随机数 roll 为 [0,1) 的服务端随机值，仅当 roll < 概率时陈年。
 */
public final class RipeningRules {
    public static final long TICKS_PER_DAY = 24000L;
    public static final int FRESH_DAYS = 3;
    public static final int OVERDUE_DAYS = 5;
    public static final int BRINE_FRESH_DAYS = 2;
    public static final int BRINE_OVERDUE_DAYS = 4;
    public static final float AGED_CHANCE = 0.35F;
    public static final float BRINE_AGED_CHANCE = 0.60F;

    private RipeningRules() {
    }

    public enum Outcome {
        UNDER,
        BASIC,
        AGED
    }

    public static long dayOf(long timeOfDay) {
        return Math.floorDiv(timeOfDay, TICKS_PER_DAY);
    }

    public static long elapsedDays(long sealedDay, long currentDay) {
        return Math.max(0L, currentDay - sealedDay);
    }

    public static int freshDays(boolean brine) {
        return brine ? BRINE_FRESH_DAYS : FRESH_DAYS;
    }

    public static int overdueDays(boolean brine) {
        return brine ? BRINE_OVERDUE_DAYS : OVERDUE_DAYS;
    }

    public static float agedChance(boolean brine) {
        return brine ? BRINE_AGED_CHANCE : AGED_CHANCE;
    }

    public static Outcome evaluate(long elapsedDays, boolean brine, float agedRoll) {
        long elapsed = Math.max(0L, elapsedDays);
        int fresh = freshDays(brine);
        int overdue = overdueDays(brine);
        if (elapsed < fresh) {
            return Outcome.UNDER;
        }
        if (elapsed < overdue) {
            return Outcome.BASIC;
        }
        return agedRoll < agedChance(brine) ? Outcome.AGED : Outcome.BASIC;
    }
}
