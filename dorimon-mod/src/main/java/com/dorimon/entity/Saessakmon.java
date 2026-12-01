package com.dorimon.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 새싹몬 (풀). 통통 튀어 다니는 새싹 몬스터.
 * 내 새싹몬이 근처에 있으면 15초마다 주변 3칸 안의 농작물·묘목 하나를 자라게 해 준다.
 */
public class Saessakmon extends BaseMon {
    public Saessakmon(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "saessakmon");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT_SEEDS) || stack.is(Items.BEETROOT_SEEDS)
                || stack.is(Items.MELON_SEEDS) || stack.is(Items.PUMPKIN_SEEDS);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel server && this.isTame() && this.tickCount % 300 == 0) {
            growNearbyPlant(server);
        }
    }

    private void growNearbyPlant(ServerLevel server) {
        BlockPos center = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-3, -1, -3), center.offset(3, 1, 3))) {
            BlockState state = server.getBlockState(pos);
            boolean plant = state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock
                    || state.getBlock() instanceof SaplingBlock;
            if (plant && state.getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock b
                    && b.isValidBonemealTarget(server, pos, state)) {
                b.performBonemeal(server, this.random, pos.immutable(), state);
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                        10, 0.3, 0.3, 0.3, 0.0);
                return; // 한 번에 하나씩
            }
        }
    }
}
