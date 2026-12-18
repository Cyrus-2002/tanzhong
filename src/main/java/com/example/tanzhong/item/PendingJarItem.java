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

/**
 * 待封坛：右键写入主世界封坛日并转为封坛渍物；主手使用时若副手持有老卤，则消耗 1 个老卤作为引子（创造模式不消耗老卤）。
 */
public class PendingJarItem extends Item {
    private final Item sealedItem;

    public PendingJarItem(Item sealedItem, Settings settings) {
        super(settings);
        this.sealedItem = sealedItem;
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

        long sealedDay = RipeningRules.dayOf(serverWorld.getServer().getOverworld().getTimeOfDay());
        boolean withBrine = hand == Hand.MAIN_HAND && user.getOffHandStack().isOf(ModItems.OLD_BRINE);

        ItemStack sealed = new ItemStack(sealedItem);
        SealData.write(sealed, sealedDay, withBrine);

        if (stack.getCount() == 1) {
            user.setStackInHand(hand, sealed);
        } else {
            stack.decrement(1);
            user.getInventory().offerOrDrop(sealed);
        }

        if (withBrine && !user.isCreative()) {
            ItemStack offhand = user.getOffHandStack();
            offhand.decrement(1);
            if (offhand.isEmpty()) {
                user.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
            }
        }

        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.BLOCK_BARREL_CLOSE, SoundCategory.PLAYERS, 0.8F,
                1.0F + world.getRandom().nextFloat() * 0.2F);
        user.sendMessage(Text.translatable(withBrine
                ? "message.tanzhong.sealed_with_brine" : "message.tanzhong.sealed", sealedDay), true);
        return TypedActionResult.success(user.getStackInHand(hand));
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.tanzhong.pending.hint").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.tanzhong.pending.brine").formatted(Formatting.AQUA));
    }
}
