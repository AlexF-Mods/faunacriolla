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
 * Modelo 3D del Cóndor de los Andes con alas amplias articuladas y collarín blanco.
 */
public class CondorModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("condor"), "main");

    /** Altura del centro del cuerpo, en píxeles: el punto sobre el que se ladea. */
    private static final float BODY_Y = 16.0F;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public CondorModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.head = root.getChild("head");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.0F, -6.0F, 7.0F, 6.0F, 12.0F)
                        .texOffs(0, 18).addBox(-3.0F, -1.0F, 6.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 16.0F, 0.0F));

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(38, 0).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 4.0F, 5.0F)
                        .texOffs(24, 18).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 14.0F, -6.5F));

        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 40).addBox(0.0F, -0.5F, -4.0F, 13.0F, 1.0F, 8.0F),
                PartPose.offset(3.5F, 14.0F, -1.0F));

        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 50).addBox(-13.0F, -0.5F, -4.0F, 13.0F, 1.0F, 8.0F),
                PartPose.offset(-3.5F, 14.0F, -1.0F));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F);
        root.addOrReplaceChild("left_leg", leg, PartPose.offset(2.0F, 19.0F, 0.5F));
        root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2.0F, 19.0F, 0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;
        fly(state, state.pose);
        perch(state, 1.0F - state.pose);
    }

    /** Planea con las alas quietas y aletea a ratos; parado en el aire no deja de aletear. */
    private void fly(FolkRenderState state, float amount) {
        float speed = Math.min(1.0F, state.walkAnimationSpeed);
        float burst = IdleMotion.window(state.idleTicks, 170.0F, 60.0F, 14.0F);
        float effort = Math.max(burst, 1.0F - speed) * amount;
        float flap = Mth.sin(state.ageInTicks * 0.35F);
        float raise = flap * 0.6F * effort + 0.12F * amount;
        this.leftWing.zRot -= raise;
        this.rightWing.zRot += raise;
        // El ala gira un poco al bajar, como si empujara el aire
        float twist = Mth.cos(state.ageInTicks * 0.35F) * 0.2F * effort;
        this.leftWing.xRot += twist;
        this.rightWing.xRot += twist;

        float lift = flap * 0.7F * effort;
        for (ModelPart part : new ModelPart[] {body, head, leftWing, rightWing, leftLeg, rightLeg}) {
            part.y += lift;
        }
        float lean = Mth.sin(state.idleTicks * 0.045F) * 0.2F * (amount - effort);
        this.root.zRot += lean;
        this.root.x += BODY_Y * Mth.sin(lean);
        this.root.y += BODY_Y * (1.0F - Mth.cos(lean));
        this.leftLeg.xRot += 1.25F * amount;
        this.rightLeg.xRot += 1.25F * amount;
    }

    /** En tierra pliega las alas contra los costados y camina balanceándose. */
    private void perch(FolkRenderState state, float amount) {
        for (ModelPart wing : new ModelPart[] {leftWing, rightWing}) {
            wing.xRot += 1.75F * amount;
            wing.y += 2.0F * amount;
            wing.z -= 3.0F * amount;
        }
        this.leftWing.yRot -= 1.5F * amount;
        this.rightWing.yRot += 1.5F * amount;

        float shake = IdleMotion.window(state.idleTicks, 260.0F, 24.0F, 8.0F) * amount;
        float rattle = Mth.sin(state.ageInTicks * 1.8F) * shake * 0.12F;
        this.leftWing.yRot += shake * 0.25F + rattle;
        this.rightWing.yRot -= shake * 0.25F - rattle;

        float swing = Mth.cos(state.walkAnimationPos * 0.9F) * state.walkAnimationSpeed * amount;
        this.leftLeg.xRot += swing;
        this.rightLeg.xRot -= swing;
        this.root.zRot += swing * 0.06F;
        this.head.z -= Math.min(0.5F, Math.abs(swing));
        this.body.yScale += Mth.sin(state.idleTicks * 0.09F) * 0.015F * amount;
    }
}
