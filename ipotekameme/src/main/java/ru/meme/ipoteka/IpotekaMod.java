package ru.meme.ipoteka;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.meme.ipoteka.entity.*;
import ru.meme.ipoteka.logic.ForgeEvents;
import ru.meme.ipoteka.registry.*;

@Mod(IpotekaMod.MODID)
public class IpotekaMod {
    public static final String MODID = "ipotekameme";
    public static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(MODID, path); }

    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.literal("Ипотека: Мем-мод"))
            .icon(() -> new ItemStack(ModItems.MORTGAGE_CONTRACT.get()))
            .displayItems((p, out) -> ModItems.ITEMS.getEntries().forEach(i -> out.accept(i.get())))
            .build());

    public IpotekaMod(FMLJavaModLoadingContext ctx) {
        IEventBus bus = ctx.getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.TANK.get(), TankEntity.createAttributes().build());
        e.put(ModEntities.WORKER.get(), UtilityWorkerEntity.createAttributes().build());
        e.put(ModEntities.EXCAVATOR.get(), ExcavatorEntity.createAttributes().build());
    }
}
