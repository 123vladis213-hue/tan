package ru.meme.ipoteka.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import ru.meme.ipoteka.registry.ModItems;

public class ShellEntity extends ThrowableItemProjectile {
    private int caliber = 45;

    public ShellEntity(EntityType<? extends ShellEntity> t, Level l) { super(t, l); }
    public ShellEntity(EntityType<? extends ShellEntity> t, LivingEntity owner, Level l) { super(t, owner, l); }

    public void setCaliber(int c) { caliber = c; }
    @Override protected Item getDefaultItem() { return ModItems.SHELLS.get(caliber).get(); }
    @Override protected double getDefaultGravity() { return 0.015; }

    @Override public void tick() { super.tick(); if (!level().isClientSide && tickCount > 200) discard(); }

    @Override protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level().isClientSide) return;
        if (hit instanceof EntityHitResult eh) eh.getEntity().hurt(damageSources().thrown(this, getOwner()), caliber / 3f);
        float power = switch (caliber) { case 45 -> 1.5f; case 76 -> 2.5f; case 122 -> 4f; default -> 6f; };
        level().explode(this, getX(), getY(), getZ(), power, caliber >= 122 ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
        discard();
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("Caliber", caliber); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.contains("Caliber")) caliber = t.getInt("Caliber"); }
}
