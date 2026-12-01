package com.dorimon.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 뿔롱 (노말). 땅까지 늘어진 복슬복슬 긴 귀를 가진 토끼 몬스터.
 * 내 뿔롱이 근처에 있으면 주인에게 점프 강화를 걸어 준다. 낙하 피해를 받지 않는다.
 */
public class Ppullong extends BaseMon {
    public Ppullong(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "ppullong");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.CARROT) || stack.is(Items.GOLDEN_CARROT);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.isTame() && this.tickCount % 100 == 0
                && this.getOwner() instanceof Player owner && this.distanceToSqr(owner) < 100.0D) {
            owner.addEffect(new MobEffectInstance(MobEffects.JUMP, 140, 0, true, true));
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }
}
