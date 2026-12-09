package com.example.reticmod.entity;

import com.example.reticmod.ReticGenetics;
import com.example.reticmod.ReticRegistry;
import com.raspix.snekcraft.entity.generics.SnakeBase;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Reticulated python: a big Snekcraft snake. Reuses SnakeBase for resting/curling,
 * breeding + egg laying, shoulder/bag handling and shedding; adds its own morphs,
 * a constricting bite and prey hunting.
 */
public class ReticulatedPythonEntity extends SnakeBase {
    // Wide, low hitbox so the snake is easy to hit; the model is shifted so the head sits at its front edge.
    private static final EntityDimensions BODY_SIZE = EntityDimensions.scalable(1.4f, 0.6f);
    private static final Ingredient FOOD = Ingredient.of(Items.CHICKEN, Items.RABBIT, Items.PORKCHOP);

    public ReticulatedPythonEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level, BODY_SIZE);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isBaby() ? BODY_SIZE.scale(0.5F) : BODY_SIZE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.1D, FOOD, false));
        // adults ambush small prey
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                e -> !this.isBaby() && isPrey(e)));
    }

    /** Animals a retic hunts and swallows whole: chickens, rabbits, pigs, bats and wild (untamed) parrots. */
    public static boolean isPrey(LivingEntity e) {
        if (e instanceof Parrot parrot) {
            return !parrot.isTame();
        }
        return e instanceof Chicken || e instanceof Rabbit || e instanceof Pig || e instanceof Bat;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return FOOD.test(stack);
    }

    /** Constrictor bite: the target is coiled and slowed for a few seconds. */
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2), this);
        }
        return hit;
    }

    // ---- SnakeBase hooks ----

    @Override
    public void addSpeciesSaveData(CompoundTag compound) {
        compound.putString("Class", this.getClass().getName());
        compound.putString("id", ForgeRegistries.ENTITY_TYPES.getKey(this.getType()).toString());
        this.saveWithoutId(compound);
    }

    @Override
    public Block GetEggType() {
        return ReticRegistry.RET_EGG.get();
    }

    @Override
    public String getSpeciesName(int color, int pattern) {
        return ReticGenetics.speciesName(color, pattern);
    }

    @Override
    public int getOffspringColor(int p1Color, int p2Color) {
        return ReticGenetics.mixColor(p1Color, p2Color, this.random::nextInt);
    }

    @Override
    public int getOffspringPattern(int p1Pattern, int p2Pattern) {
        return ReticGenetics.mixPattern(p1Pattern, p2Pattern, this.random::nextInt);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        int color = 0;
        int pattern = 0;
        if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION
                || reason == MobSpawnType.SPAWN_EGG) {
            color = ReticGenetics.wildColor(this.random::nextInt);
            pattern = ReticGenetics.wildPattern(this.random::nextInt);
        }
        this.setColor(color);
        this.setPattern(pattern);
        return result;
    }

    public static boolean checkReticSpawnRules(EntityType<ReticulatedPythonEntity> type, ServerLevelAccessor level,
                                               MobSpawnType reason, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(BlockTags.DIRT) || below.is(BlockTags.SAND);
    }
}
