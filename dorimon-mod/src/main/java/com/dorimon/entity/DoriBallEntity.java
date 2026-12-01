package com.dorimon.entity;

import com.dorimon.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 던져진 도리볼.
 * 야생 몬스터에 맞으면 확률로 잡힘 (체력이 적을수록 잘 잡힘: 30% ~ 90%).
 * 몬스터가 아닌 곳에 맞으면 볼이 바닥에 떨어져서 다시 주울 수 있다.
 */
public class DoriBallEntity extends ThrowableItemProjectile {
    public DoriBallEntity(EntityType<? extends DoriBallEntity> type, Level level) {
        super(type, level);
    }

    public DoriBallEntity(Level level, LivingEntity shooter) {
        super(ModEntities.DORI_BALL.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.DORI_BALL.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(this.level() instanceof ServerLevel server)) return;
        Entity target = result.getEntity();
        if (!(target instanceof BaseMon mon) || !(this.getOwner() instanceof Player player)) {
            dropBall();
            return;
        }
        boolean mine = mon.isTame() && mon.isOwnedBy(player);
        if (mon.isTame() && !mine) {
            player.displayClientMessage(Component.translatable("message.dorimon.not_yours"), true);
            dropBall();
            return;
        }
        double chance = mine ? 1.0D
                : (0.3D + 0.6D * (1.0D - mon.getHealth() / mon.getMaxHealth())) * mon.catchRateMultiplier();
        if (this.random.nextDouble() < chance) {
            if (!mine) {
                mon.tame(player);
                mon.setTarget(null);
                mon.setOrderedToSit(false);
                String key = mon.catchRateMultiplier() < 1.0D ? "message.dorimon.legend_caught" : "message.dorimon.caught";
                player.displayClientMessage(Component.translatable(key, mon.getDisplayName()), false);
            }
            ItemStack ball = BaseMon.toBall(mon);
            if (!player.getInventory().add(ball)) player.drop(ball, false);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, mon.getX(), mon.getY() + 0.5, mon.getZ(), 20, 0.4, 0.4, 0.4, 0.1);
            server.playSound(null, mon.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.8F);
            mon.discard();
        } else {
            server.sendParticles(ParticleTypes.POOF, mon.getX(), mon.getY() + 0.5, mon.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
            server.playSound(null, mon.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.8F, 1.2F);
            player.displayClientMessage(Component.translatable("message.dorimon.escaped", mon.getDisplayName()), true);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) dropBall();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) this.discard();
    }

    private void dropBall() {
        this.spawnAtLocation(new ItemStack(ModItems.DORI_BALL.get()));
    }
}
