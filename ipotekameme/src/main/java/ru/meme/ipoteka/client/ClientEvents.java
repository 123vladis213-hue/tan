package ru.meme.ipoteka.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.meme.ipoteka.IpotekaMod;
import ru.meme.ipoteka.entity.*;
import ru.meme.ipoteka.registry.ModEntities;

@Mod.EventBusSubscriber(modid = IpotekaMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(TankModel.LAYER, TankModel::createLayer);
        e.registerLayerDefinition(ExcavatorModel.LAYER, ExcavatorModel::createLayer);
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.TANK.get(), TankRenderer::new);
        e.registerEntityRenderer(ModEntities.EXCAVATOR.get(), ExcavatorRenderer::new);
        e.registerEntityRenderer(ModEntities.WORKER.get(), WorkerRenderer::new);
        e.registerEntityRenderer(ModEntities.SHELL.get(), ThrownItemRenderer::new);
    }

    static class TankRenderer extends MobRenderer<TankEntity, TankModel> {
        TankRenderer(EntityRendererProvider.Context c) { super(c, new TankModel(c.bakeLayer(TankModel.LAYER)), 1.8f); }
        @Override public ResourceLocation getTextureLocation(TankEntity e) { return IpotekaMod.id("textures/entity/tank.png"); }
    }
    static class ExcavatorRenderer extends MobRenderer<ExcavatorEntity, ExcavatorModel> {
        ExcavatorRenderer(EntityRendererProvider.Context c) { super(c, new ExcavatorModel(c.bakeLayer(ExcavatorModel.LAYER)), 1.5f); }
        @Override public ResourceLocation getTextureLocation(ExcavatorEntity e) { return IpotekaMod.id("textures/entity/excavator.png"); }
    }
    static class WorkerRenderer extends HumanoidMobRenderer<UtilityWorkerEntity, HumanoidModel<UtilityWorkerEntity>> {
        WorkerRenderer(EntityRendererProvider.Context c) { super(c, new HumanoidModel<>(c.bakeLayer(ModelLayers.ZOMBIE)), 0.5f); }
        @Override public ResourceLocation getTextureLocation(UtilityWorkerEntity e) { return IpotekaMod.id("textures/entity/utility_worker.png"); }
    }
}
