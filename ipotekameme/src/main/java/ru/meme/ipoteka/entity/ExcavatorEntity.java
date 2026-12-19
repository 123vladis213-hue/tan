package ru.meme.ipoteka.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import ru.meme.ipoteka.logic.ApartmentBuilder;
import ru.meme.ipoteka.logic.MortgageManager;

import java.util.UUID;

/** Приезжает к дому, послойно сносит всё в радиусе 7, строит хрущёвку и уезжает. */
public class ExcavatorEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DIGGING = SynchedEntityData.defineId(ExcavatorEntity.class, EntityDataSerializers.BOOLEAN);
    private UUID owner; private BlockPos home; private int phase, layer, timer;

    public ExcavatorEntity(EntityType<? extends ExcavatorEntity> t, Level l) {
        super(t, l);
        setCustomName(Component.literal("Экскаватор ЖКХ"));
        setInvulnerable(true);
        setPersistenceRequired();
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1.0);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(DIGGING, false); }
    public boolean isDigging() { return entityData.get(DIGGING); }
    public void init(UUID o, BlockPos h) { owner = o; home = h; }
    @Override public boolean isPushable() { return false; }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide || home == null) return;
        ServerLevel sl = (ServerLevel) level();
        double hx = home.getX() + .5, hz = home.getZ() + .5;
        switch (phase) {
            case 0 -> {
                if (tickCount % 20 == 0) getNavigation().moveTo(hx, home.getY(), hz, 1.2);
                if (distanceToSqr(hx, home.getY(), hz) < 64) { phase = 1; getNavigation().stop(); entityData.set(DIGGING, true); }
                else if (tickCount > 400) teleportTo(home.getX() + 9, home.getY(), home.getZ());
            }
            case 1 -> {
                getLookControl().setLookAt(hx, home.getY(), hz);
                if (tickCount % 6 == 0) {
                    int y = home.getY() + 8 - layer++;
                    if (y < home.getY() - 1) { phase = 2; break; }
                    for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
                        BlockPos p = new BlockPos(home.getX() + dx, y, home.getZ() + dz);
                        BlockState s = sl.getBlockState(p);
                        if (!s.isAir() && s.getDestroySpeed(sl, p) >= 0) sl.destroyBlock(p, sl.random.nextInt(10) == 0);
                    }
                    sl.playSound(null, home, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.5f, 0.6f);
                    sl.sendParticles(ParticleTypes.POOF, hx, y + 1, hz, 25, 5, 0.5, 5, 0.02);
                }
            }
            case 2 -> { ApartmentBuilder.build(sl, home); MortgageManager.onEvicted(sl.getServer(), owner); phase = 3; timer = 100; entityData.set(DIGGING, false); }
            case 3 -> { if (--timer <= 0) discard(); }
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (owner != null) t.putUUID("Owner", owner);
        if (home != null) { t.putInt("hx", home.getX()); t.putInt("hy", home.getY()); t.putInt("hz", home.getZ()); }
        t.putInt("Phase", phase); t.putInt("Layer", layer);
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.hasUUID("Owner")) owner = t.getUUID("Owner");
        if (t.contains("hx")) home = new BlockPos(t.getInt("hx"), t.getInt("hy"), t.getInt("hz"));
        phase = t.getInt("Phase"); layer = t.getInt("Layer");
    }
}
