package com.dorimon.entity;

import com.dorimon.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 세 몬스터의 공통 기능.
 * - 야생: 돌아다니다가 맞으면 반격
 * - 도리볼로 잡으면 내 몬스터가 됨: 따라다니고, 내가 싸우는 적을 같이 공격
 * - 빈손 우클릭: 앉기/일어서기, 먹이 우클릭: 체력 회복, 도리볼 우클릭: 볼에 넣기
 * - 모션: 가만히(idle), 걷기(walk), 공격(attack)
 */
public abstract class BaseMon extends TamableAnimal implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final RawAnimation idleAnim;
    private final RawAnimation walkAnim;
    private final RawAnimation attackAnim;
    protected int kills;

    protected BaseMon(EntityType<? extends TamableAnimal> type, Level level, String animKey) {
        super(type, level);
        this.idleAnim = RawAnimation.begin().thenLoop("animation." + animKey + ".ground_idle");
        this.walkAnim = RawAnimation.begin().thenLoop("animation." + animKey + ".ground_walk");
        this.attackAnim = RawAnimation.begin().thenPlay("animation." + animKey + ".attack");
    }

    @Override
    protected void registerGoals() {
        if (this.floatsInWater()) this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1D, 6.0F, 2.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    // ---------- 플레이어와 상호작용 ----------
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean client = this.level().isClientSide;
        if (this.isTame() && this.isOwnedBy(player)) {
            // 도리볼로 우클릭: 볼에 다시 넣기
            if (stack.is(ModItems.DORI_BALL.get())) {
                if (!client) {
                    ItemStack ball = toBall(this);
                    stack.consume(1, player);
                    if (!player.getInventory().add(ball)) player.drop(ball, false);
                    ((ServerLevel) this.level()).sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.5, getZ(), 12, 0.3, 0.3, 0.3, 0.02);
                    this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.4F);
                    this.discard();
                }
                return InteractionResult.sidedSuccess(client);
            }
            // 먹이: 체력 회복
            if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
                if (!client) {
                    this.heal(4.0F);
                    stack.consume(1, player);
                    ((ServerLevel) this.level()).sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(), 4, 0.3, 0.2, 0.3, 0.05);
                    this.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.3F);
                }
                return InteractionResult.sidedSuccess(client);
            }
            // 빈손: 앉기 / 일어서기
            if (stack.isEmpty()) {
                if (!client) {
                    this.setOrderedToSit(!this.isOrderedToSit());
                    this.jumping = false;
                    this.navigation.stop();
                    this.setTarget(null);
                }
                return InteractionResult.sidedSuccess(client);
            }
        }
        return InteractionResult.PASS;
    }

    /** 몬스터를 도리볼 아이템으로 만든다. (몬스터 정보는 볼 안에 그대로 저장됨) */
    public static ItemStack toBall(BaseMon mon) {
        CompoundTag monTag = new CompoundTag();
        mon.saveAsPassenger(monTag);
        monTag.remove("UUID");
        CompoundTag data = new CompoundTag();
        data.put("DoriMon", monTag);
        data.putString("DoriType", mon.getType().getDescriptionId());
        if (mon.hasCustomName() && mon.getCustomName() != null) {
            data.putString("DoriCustom", mon.getCustomName().getString());
        }
        data.putFloat("DoriHealth", mon.getHealth());
        data.putFloat("DoriMaxHealth", mon.getMaxHealth());
        data.putInt("DoriKills", mon.kills);
        ItemStack ball = new ItemStack(ModItems.FILLED_BALL.get());
        ball.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return ball;
    }

    // ---------- 전투 ----------
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) this.onSuccessfulHit(target);
        return hit;
    }

    /** 공격이 맞았을 때. 기본은 공격 모션 재생. (전설 몬스터는 따로 바꿈) */
    protected void onSuccessfulHit(Entity target) {
        this.triggerAnim("main", "attack");
    }

    /** 도리볼에 잡히는 확률 배율. 1.0 = 보통, 전설은 더 낮음 */
    public double catchRateMultiplier() {
        return 1.0D;
    }

    /** 지금 상황에 맞는 기본 모션 (물에 사는 몬스터는 수영 모션으로 바꿈) */
    protected RawAnimation pickAnimation(boolean moving) {
        return moving ? walkAnim : idleAnim;
    }

    /** 물에서 수면으로 떠오르는지 (물에 사는 몬스터는 false) */
    protected boolean floatsInWater() {
        return true;
    }

    /** 공격 외에 추가 모션이 필요하면 여기서 등록 */
    protected void addExtraTriggers(AnimationController<BaseMon> controller) {
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Player) return false;
        if (target instanceof TamableAnimal t && t.isTame()) return false;
        return true;
    }

    /** 이 몬스터가 다른 몹을 쓰러뜨렸을 때 호출됨 */
    public void onKilledMob() {
        this.kills++;
    }

    public int getKills() {
        return kills;
    }

    // ---------- 저장 ----------
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DoriKills", this.kills);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.kills = tag.getInt("DoriKills");
    }

    // 번식은 없음
    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    // ---------- 모션 (GeckoLib) ----------
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<BaseMon> controller = new AnimationController<>(this, "main", 4,
                state -> state.setAndContinue(pickAnimation(state.isMoving())));
        controller.triggerableAnim("attack", attackAnim);
        addExtraTriggers(controller);
        controllers.add(controller);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
