package ru.meme.ipoteka.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import ru.meme.ipoteka.logic.Quests;
import ru.meme.ipoteka.registry.ModEntities;
import ru.meme.ipoteka.registry.ModItems;

public class TankEntity extends Mob {
    private static final EntityDataAccessor<Integer> CALIBER = SynchedEntityData.defineId(TankEntity.class, EntityDataSerializers.INT);

    public TankEntity(EntityType<? extends TankEntity> type, Level level) { super(type, level); setPersistenceRequired(); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 150).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ARMOR, 12).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CALIBER, 45); }
    public int getCaliber() { return entityData.get(CALIBER); }
    public void setCaliber(int c) { entityData.set(CALIBER, c); }
    public int reloadTicks() { return switch (getCaliber()) { case 45 -> 20; case 76 -> 35; case 122 -> 55; default -> 90; }; }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("Caliber", getCaliber()); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Caliber")) setCaliber(t.getInt("Caliber")); }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (!isVehicle()) {
            if (!level().isClientSide) p.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Nullable @Override public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    // WASD: W/S вперёд-назад, A/D поворот корпуса. Башня и пушка смотрят туда же, куда и камера.
    @Override protected Vec3 getRiddenInput(Player p, Vec3 in) { return new Vec3(0, 0, p.zza); }
    @Override protected float getRiddenSpeed(Player p) { return (float) getAttributeValue(Attributes.MOVEMENT_SPEED) * (p.zza < 0 ? 0.5f : 1f); }
    @Override protected void tickRidden(Player p, Vec3 in) {
        super.tickRidden(p, in);
        setYRot(getYRot() - p.xxa * 4f);
        yBodyRot = getYRot();
        yHeadRot = getYRot();
    }

    /** Выстрел. Вызывается из ShellItem.use на сервере. */
    public boolean fire(Player shooter, int shellCal) {
        if (shellCal != getCaliber()) {
            shooter.displayClientMessage(Component.literal("Не тот калибр! Пушка: " + getCaliber() + " мм, снаряд: " + shellCal + " мм"), true);
            return false;
        }
        ShellEntity s = new ShellEntity(ModEntities.SHELL.get(), shooter, level());
        s.setCaliber(shellCal);
        s.setItem(new ItemStack(ModItems.SHELLS.get(shellCal).get()));
        Vec3 look = shooter.getLookAngle();
        s.setPos(getX() + look.x * 3.2, shooter.getEyeY() + look.y * 3.2 - 0.3, getZ() + look.z * 3.2);
        s.shoot(look.x, look.y, look.z, 3.2f, 0.3f);
        level().addFreshEntity(s);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.HOSTILE, 4f, 0.5f);
        ((ServerLevel) level()).sendParticles(ParticleTypes.LARGE_SMOKE, getX() + look.x * 3, shooter.getEyeY(), getZ() + look.z * 3, 12, .2, .2, .2, .02);
        setDeltaMovement(getDeltaMovement().add(-look.x * 0.15, 0, -look.z * 0.15));
        return true;
    }

    @Override public void die(DamageSource src) {
        if (!level().isClientSide) {
            ServerLevel sl = (ServerLevel) level();
            if (src.getEntity() instanceof ServerPlayer killer && getControllingPassenger() != killer) Quests.grant(killer, "destroyed");
            if (getControllingPassenger() instanceof ServerPlayer rider) Quests.grant(rider, "boom");
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 3, 1, .5, 1, 0);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 40, 1.5, 1, 1.5, .05);
            sl.explode(this, getX(), getY() + 1, getZ(), 3f, Level.ExplosionInteraction.NONE);
            debris();
            ejectPassengers();
        }
        super.die(src);
        if (!level().isClientSide) discard();
    }

    private void debris() {
        for (int i = 0, n = 4 + random.nextInt(5); i < n; i++) fling(new ItemStack(ModItems.SCRAP_METAL.get(), 1 + random.nextInt(3)));
        for (int i = 0, n = 2 + random.nextInt(3); i < n; i++) fling(new ItemStack(ModItems.ARMOR_CHUNK.get()));
        if (random.nextFloat() < 0.7f) fling(new ItemStack(ModItems.CREW_HELMET.get()));
        if (random.nextFloat() < 0.6f) fling(new ItemStack(ModItems.CREW_GLOVE.get()));
        fling(new ItemStack(ModItems.CREW_SANDWICH.get(), 1 + random.nextInt(2)));
        if (random.nextFloat() < 0.5f) fling(new ItemStack(ModItems.CANNONS.get(getCaliber()).get()));
    }

    private void fling(ItemStack s) {
        ItemEntity e = new ItemEntity(level(), getX(), getY() + 1.2, getZ(), s,
                (random.nextDouble() - .5) * 0.9, 0.3 + random.nextDouble() * 0.6, (random.nextDouble() - .5) * 0.9);
        e.setDefaultPickUpDelay();
        level().addFreshEntity(e);
    }
}
