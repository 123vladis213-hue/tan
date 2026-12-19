package ru.meme.ipoteka.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.meme.ipoteka.logic.MortgageManager;

public class UtilityWorkerEntity extends PathfinderMob {
    public UtilityWorkerEntity(EntityType<? extends UtilityWorkerEntity> t, Level l) {
        super(t, l);
        setCustomName(Component.literal("Коммунальщик Геннадий (ЖЭК №7)"));
        setCustomNameVisible(true);
        setPersistenceRequired();
    }
    public static AttributeSupplier.Builder createAttributes() { return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3); }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 10f));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.5));
    }

    @Override public void tick() { super.tick(); if (!level().isClientSide && tickCount > 20 * 150) discard(); }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (!level().isClientSide && p instanceof ServerPlayer sp) MortgageManager.talk(sp);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
}
