package com.dorimon.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * 퐁당이 (물). 강과 바다에 사는 도리몬.
 * - 물속에서는 돌고래처럼 헤엄치고(수영 모션), 땅에서는 바다표범처럼 뒤뚱뒤뚱 걷는다.
 * - 숨 쉴 걱정 없이 물속에 있을 수 있다.
 * - 내 퐁당이와 주인이 함께 물에 있으면 주인에게 수중 호흡 + 돌고래의 우아함(빨리 헤엄치기)을 걸어 준다.
 */
public class Pongdang extends BaseMon {
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.pongdang.swim");

    public Pongdang(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "pongdang");
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 0.5F, false);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0D, 10));
    }

    @Override
    protected boolean floatsInWater() {
        return false;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    // 물속에서 부드럽게 헤엄치기
    @Override
    public void travel(Vec3 input) {
        if (this.isControlledByLocalInstance() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        } else {
            super.travel(input);
        }
    }

    @Override
    protected RawAnimation pickAnimation(boolean moving) {
        if (this.isInWater()) return SWIM;
        return super.pickAnimation(moving);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.isTame() && this.tickCount % 100 == 0
                && this.getOwner() instanceof Player owner && owner.isInWater() && this.distanceToSqr(owner) < 144.0D) {
            owner.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 160, 0, true, true));
            owner.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 160, 0, true, true));
        }
    }
}
