package ru.meme.ipoteka.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import ru.meme.ipoteka.IpotekaMod;
import ru.meme.ipoteka.entity.TankEntity;

public class TankModel extends EntityModel<TankEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(IpotekaMod.id("tank"), "main");
    private final ModelPart root, turret, barrel;

    public TankModel(ModelPart root) { this.root = root; this.turret = root.getChild("turret"); this.barrel = turret.getChild("barrel"); }

    public static LayerDefinition createLayer() {
        MeshDefinition m = new MeshDefinition(); PartDefinition r = m.getRoot();
        r.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -14, -30, 40, 14, 60), PartPose.offset(0, 20, 0));
        r.addOrReplaceChild("track_l", CubeListBuilder.create().texOffs(0, 80).addBox(-26, -12, -32, 8, 12, 64), PartPose.offset(0, 24, 0));
        r.addOrReplaceChild("track_r", CubeListBuilder.create().texOffs(0, 80).mirror().addBox(18, -12, -32, 8, 12, 64), PartPose.offset(0, 24, 0));
        PartDefinition t = r.addOrReplaceChild("turret", CubeListBuilder.create().texOffs(0, 160).addBox(-14, -12, -14, 28, 12, 28), PartPose.offset(0, 6, -2));
        t.addOrReplaceChild("barrel", CubeListBuilder.create().texOffs(120, 160).addBox(-2, -2, -46, 4, 4, 36), PartPose.offset(0, -6, 0));
        return LayerDefinition.create(m, 256, 256);
    }

    @Override public void setupAnim(TankEntity e, float limb, float limbAmt, float age, float yaw, float pitch) {
        float rel = 0;
        if (e.getControllingPassenger() instanceof Player p) { rel = Mth.wrapDegrees(p.getYRot() - e.yBodyRot); barrel.xRot = Mth.clamp(p.getXRot(), -15f, 20f) * Mth.DEG_TO_RAD; }
        turret.yRot = rel * Mth.DEG_TO_RAD;
        int cal = e.getCaliber();
        barrel.xScale = barrel.yScale = 0.6f + cal / 100f;      // чем больше калибр, тем толще ствол
        barrel.zScale = 0.7f + cal / 200f;
    }

    @Override public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, int color) { root.render(ps, vc, light, overlay, color); }
}
