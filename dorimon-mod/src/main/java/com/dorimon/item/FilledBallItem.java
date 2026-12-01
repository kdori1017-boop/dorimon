package com.dorimon.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/** 몬스터가 들어 있는 도리볼. 블록에 우클릭하면 그 자리에 몬스터가 나온다. */
public class FilledBallItem extends Item {
    public FilledBallItem(Properties properties) {
        super(properties);
    }

    private static CompoundTag data(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        return custom == null ? new CompoundTag() : custom.copyTag();
    }

    private static Component monName(CompoundTag d) {
        if (d.contains("DoriCustom")) return Component.literal(d.getString("DoriCustom"));
        return Component.translatable(d.getString("DoriType"));
    }

    @Override
    public Component getName(ItemStack stack) {
        CompoundTag d = data(stack);
        if (!d.contains("DoriType")) return super.getName(stack);
        return Component.translatable("item.dorimon.filled_ball.named", monName(d));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        CompoundTag d = data(stack);
        if (!d.contains("DoriMon")) return InteractionResult.FAIL;

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        CompoundTag monTag = d.getCompound("DoriMon");
        monTag.remove("UUID");
        float yaw = context.getRotation() + 180.0F;
        Entity mon = EntityType.loadEntityRecursive(monTag, server, e -> {
            e.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            return e;
        });
        if (mon == null) return InteractionResult.FAIL;
        server.addFreshEntity(mon);
        server.sendParticles(ParticleTypes.CLOUD, mon.getX(), mon.getY() + 0.5, mon.getZ(), 15, 0.3, 0.3, 0.3, 0.03);
        server.playSound(null, pos, SoundEvents.CHICKEN_EGG, SoundSource.PLAYERS, 1.0F, 1.5F);

        Player player = context.getPlayer();
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
            ItemStack empty = new ItemStack(ModItems.DORI_BALL.get());
            if (player != null && !player.getInventory().add(empty)) player.drop(empty, false);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag d = data(stack);
        if (d.contains("DoriType")) {
            tooltip.add(Component.translatable("tooltip.dorimon.health",
                    Math.round(d.getFloat("DoriHealth")), Math.round(d.getFloat("DoriMaxHealth"))).withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.dorimon.kills", d.getInt("DoriKills")).withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(Component.translatable("tooltip.dorimon.release").withStyle(ChatFormatting.GRAY));
    }
}
