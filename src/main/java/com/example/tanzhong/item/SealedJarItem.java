package com.example.tanzhong.item;

import com.example.tanzhong.logic.RipeningRules;
import com.example.tanzhong.logic.SealData;
import com.example.tanzhong.registry.ModItems;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * 封坛渍物：右键一次性结算熟成档位。服务端结算；恰好消耗 1 个封坛渍物；背包满时产物掉落在脚边；坏 NBT 不结算不消耗。
 */
public class SealedJarItem extends Item {
    private final Item basicPickle;
    private final Item agedPickle;

    public SealedJarItem(Item basicPickle, Item agedPickle, Settings settings) {
        super(settings);
        this.basicPickle = basicPickle;
        this.agedPickle = agedPickle;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSpectator()) {
            return TypedActionResult.pass(stack);
        }
        if (world.isClient()) {
            return TypedActionResult.success(stack);
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return TypedActionResult.pass(stack);
        }

        Optional<SealData.Data> parsed = SealData.read(stack);
        if (parsed.isEmpty()) {
            user.sendMessage(Text.translatable("message.tanzhong.corrupt_seal"), true);
            return TypedActionResult.fail(stack);
        }
        SealData.Data data = parsed.get();
        long currentDay = RipeningRules.dayOf(serverWorld.getServer().getOverworld().getTimeOfDay());
        long elapsed = RipeningRules.elapsedDays(data.sealedDay(), currentDay);
        float roll = world.getRandom().nextFloat();
        RipeningRules.Outcome outcome = RipeningRules.evaluate(elapsed, data.brine(), roll);

        // 恰好消耗 1 个封坛渍物（通常 maxCount=1），再发放产物；产物走 offerOrDrop，背包满时掉在脚边，不吞物。
        stack.decrement(1);
        if (stack.isEmpty()) {
            user.setStackInHand(hand, ItemStack.EMPTY);
        }

        switch (outcome) {
            case UNDER -> {
                user.getInventory().offerOrDrop(new ItemStack(ModItems.HALF_PICKLED));
                user.sendMessage(Text.translatable("message.tanzhong.open.under", elapsed), true);
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.BLOCK_BARREL_OPEN, SoundCategory.PLAYERS, 0.7F, 0.9F);
            }
            case BASIC -> {
                user.getInventory().offerOrDrop(new ItemStack(basicPickle));
                user.sendMessage(Text.translatable("message.tanzhong.open.basic", elapsed), true);
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.PLAYERS, 0.7F, 1.2F);
            }
            case AGED -> {
                user.getInventory().offerOrDrop(new ItemStack(agedPickle));
                user.getInventory().offerOrDrop(new ItemStack(ModItems.OLD_BRINE));
                user.sendMessage(Text.translatable("message.tanzhong.open.aged", elapsed), true);
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.PLAYERS, 0.9F, 0.8F);
            }
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        Optional<SealData.Data> parsed = SealData.read(stack);
        if (parsed.isEmpty()) {
            tooltip.add(Text.translatable("tooltip.tanzhong.sealed.corrupt").formatted(Formatting.RED));
            return;
        }
        SealData.Data data = parsed.get();
        int fresh = RipeningRules.freshDays(data.brine());
        int overdue = RipeningRules.overdueDays(data.brine());
        tooltip.add(Text.translatable("tooltip.tanzhong.sealed.day", data.sealedDay()).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable(data.brine()
                ? "tooltip.tanzhong.sealed.brine" : "tooltip.tanzhong.sealed.normal")
                .formatted(data.brine() ? Formatting.AQUA : Formatting.YELLOW));
        if (world == null) {
            tooltip.add(Text.translatable("tooltip.tanzhong.sealed.hint").formatted(Formatting.DARK_GRAY));
            return;
        }
        long now = RipeningRules.dayOf(world.getTimeOfDay());
        long elapsed = RipeningRules.elapsedDays(data.sealedDay(), now);
        if (elapsed < fresh) {
            tooltip.add(Text.translatable("tooltip.tanzhong.sealed.under", elapsed, fresh - elapsed)
                    .formatted(Formatting.YELLOW));
        } else if (elapsed < overdue) {
            tooltip.add(Text.translatable("tooltip.tanzhong.sealed.ready", elapsed, overdue - elapsed)
                    .formatted(Formatting.GREEN));
        } else {
            tooltip.add(Text.translatable("tooltip.tanzhong.sealed.overdue", elapsed)
                    .formatted(Formatting.GOLD));
        }
        tooltip.add(Text.translatable("tooltip.tanzhong.sealed.hint").formatted(Formatting.DARK_GRAY));
    }
}
