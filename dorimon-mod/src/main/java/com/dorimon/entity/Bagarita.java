package com.dorimon.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
 * 바가리타 (페어리). 날개가 있어 낙하 피해를 받지 않는다.
 * 내 바가리타가 근처에 있으면 다친 주인에게 10초마다 재생 효과를 걸어 준다.
 */
public class Bagarita extends BaseMon {
    public Bagarita(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "bagarita");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.isTame() && this.tickCount % 200 == 0
                && this.getOwner() instanceof Player owner
                && this.distanceToSqr(owner) < 64.0D
                && owner.getHealth() < owner.getMaxHealth()) {
            owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
            ((ServerLevel) this.level()).sendParticles(ParticleTypes.HEART,
                    owner.getX(), owner.getY() + 1.9, owner.getZ(), 5, 0.4, 0.3, 0.4, 0.1);
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }
}
