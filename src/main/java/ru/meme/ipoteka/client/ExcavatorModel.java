package ru.meme.ipoteka.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import ru.meme.ipoteka.IpotekaMod;
import ru.meme.ipoteka.entity.ExcavatorEntity;

public class ExcavatorModel extends EntityModel<ExcavatorEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(IpotekaMod.id("excavator"), "main");
    private final ModelPart root, arm, bucket;

    public ExcavatorModel(ModelPart root) { this.root = root; this.arm = root.getChild("arm"); this.bucket = arm.getChild("bucket"); }

    public static LayerDefinition createLayer() {
        MeshDefinition m = new MeshDefinition(); PartDefinition r = m.getRoot();
        r.addOrReplaceChild("track_l", CubeListBuilder.create().texOffs(0, 128).addBox(-22, -10, -20, 10, 10, 40), PartPose.offset(0, 24, 0));
        r.addOrReplaceChild("track_r", CubeListBuilder.create().texOffs(0, 128).mirror().addBox(12, -10, -20, 10, 10, 40), PartPose.offset(0, 24, 0));
        r.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-16, -12, -18, 32, 12, 36), PartPose.offset(0, 14, 0));
        r.addOrReplaceChild("cab", CubeListBuilder.create().texOffs(0, 60).addBox(-10, -16, -4, 20, 16, 20), PartPose.offset(0, 2, 0));
        PartDefinition a = r.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(0, 190).addBox(-3, -3, -36, 6, 6, 36), PartPose.offset(0, 6, -16));
        a.addOrReplaceChild("bucket", CubeListBuilder.create().texOffs(100, 190).addBox(-8, -2, -10, 16, 12, 10), PartPose.offset(0, 0, -36));
        return LayerDefinition.create(m, 256, 256);
    }

    @Override public void setupAnim(ExcavatorEntity e, float limb, float limbAmt, float age, float yaw, float pitch) {
        if (e.isDigging()) { arm.xRot = -0.4f + Mth.sin(age * 0.15f) * 0.5f; bucket.xRot = Mth.sin(age * 0.3f) * 0.7f; }
        else { arm.xRot = -0.2f; bucket.xRot = 0.4f; }
    }

    @Override public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, int color) { root.render(ps, vc, light, overlay, color); }
}
