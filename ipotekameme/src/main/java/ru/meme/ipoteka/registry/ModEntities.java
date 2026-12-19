package ru.meme.ipoteka.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.*;
import ru.meme.ipoteka.IpotekaMod;
import ru.meme.ipoteka.entity.*;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, IpotekaMod.MODID);

    public static final RegistryObject<EntityType<TankEntity>> TANK = ENTITIES.register("tank",
            () -> EntityType.Builder.of(TankEntity::new, MobCategory.MISC).sized(3.4f, 2.0f).clientTrackingRange(10).build(IpotekaMod.id("tank").toString()));
    public static final RegistryObject<EntityType<UtilityWorkerEntity>> WORKER = ENTITIES.register("utility_worker",
            () -> EntityType.Builder.of(UtilityWorkerEntity::new, MobCategory.MISC).sized(0.6f, 1.95f).build(IpotekaMod.id("utility_worker").toString()));
    public static final RegistryObject<EntityType<ExcavatorEntity>> EXCAVATOR = ENTITIES.register("excavator",
            () -> EntityType.Builder.of(ExcavatorEntity::new, MobCategory.MISC).sized(3.0f, 3.0f).clientTrackingRange(12).build(IpotekaMod.id("excavator").toString()));
    public static final RegistryObject<EntityType<ShellEntity>> SHELL = ENTITIES.register("shell",
            () -> EntityType.Builder.<ShellEntity>of(ShellEntity::new, MobCategory.MISC).sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(2).build(IpotekaMod.id("shell").toString()));
}
