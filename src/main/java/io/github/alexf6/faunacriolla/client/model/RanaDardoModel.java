package io.github.alexf6.faunacriolla.client.model;

import io.github.alexf6.faunacriolla.logic.IdleMotion;
import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.client.renderer.FolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Modelo 3D compacto de la Rana dardo venenosa.
 */
public class RanaDardoModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("rana_dardo"), "main");

    /** Un salto completo por cada zancada. */
    private static final float HOP_RATE = 0.9F;
    private static final float HOP_HEIGHT = 3.0F;
    private static final float BLINK_DEPTH = 1.2F;

    private final ModelPart body;
    private final ModelPart rightEye;
    private final ModelPart leftEye;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;

    public RanaDardoModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.rightEye = body.getChild("right_eye");
        this.leftEye = body.getChild("left_eye");
        this.rightFrontLeg = root.getChild("front_right_leg");
        this.leftFrontLeg = root.getChild("front_left_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.5F, 6.0F, 3.5F, 7.0F),
                PartPose.offset(0.0F, 22.0F, 0.0F));
        body.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(0, 11).addBox(1.5F, -4.5F, -3.0F, 1.5F, 1.5F, 1.5F),
                PartPose.ZERO);
        body.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(0, 11).addBox(-3.0F, -4.5F, -3.0F, 1.5F, 1.5F, 1.5F),
                PartPose.ZERO);

        CubeListBuilder front = CubeListBuilder.create().texOffs(18, 11).addBox(-1.0F, 0.0F, -1.0F, 1.5F, 2.5F, 1.5F);
        root.addOrReplaceChild("front_left_leg", front, PartPose.offset(2.2F, 21.5F, -2.5F));
        root.addOrReplaceChild("front_right_leg", front, PartPose.offset(-2.0F, 21.5F, -2.5F));

        CubeListBuilder hind = CubeListBuilder.create().texOffs(8, 11).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.5F, 3.0F);
        root.addOrReplaceChild("left_hind_leg", hind, PartPose.offset(2.5F, 21.5F, 2.0F));
        root.addOrReplaceChild("right_hind_leg", hind, PartPose.offset(-2.5F, 21.5F, 2.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        float speed = Math.min(1.0F, state.walkAnimationSpeed * 1.5F);
        float wave = Mth.sin(state.walkAnimationPos * HOP_RATE);
        float leap = Math.max(0.0F, wave) * speed;
        float crouch = Math.max(0.0F, -wave) * speed;

        // En el aire estira las ancas hacia atrás; al caer se agacha sobre ellas
        this.root.y -= leap * HOP_HEIGHT;
        this.body.xRot -= leap * 0.3F - crouch * 0.1F;
        this.body.y += crouch * 0.5F;
        this.rightHindLeg.xRot += leap * 1.2F - crouch * 0.3F;
        this.leftHindLeg.xRot += leap * 1.2F - crouch * 0.3F;
        this.rightFrontLeg.xRot -= leap * 0.7F;
        this.leftFrontLeg.xRot -= leap * 0.7F;

        // La garganta late deprisa y, al parpadear, los ojos se hunden en la cabeza
        float throat = Mth.sin(state.idleTicks * 0.6F) * (1.0F - speed);
        this.body.xScale += throat * 0.03F;
        this.body.zScale += throat * 0.015F;
        float blink = IdleMotion.window(state.idleTicks, 75.0F, 7.0F, 3.0F) * BLINK_DEPTH;
        this.rightEye.y += blink;
        this.leftEye.y += blink;
    }
}
