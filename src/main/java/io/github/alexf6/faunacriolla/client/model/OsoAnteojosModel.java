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
 * Modelo 3D del Oso de anteojos andino.
 */
public class OsoAnteojosModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("oso_anteojos"), "main");

    /** Cadera: punto sobre el que gira el cuerpo al pararse, en píxeles. */
    private static final float HIP_Y = 15.0F;
    private static final float HIP_Z = 7.0F;
    private static final float REAR_ANGLE = 1.15F;
    private static final float REAR_FORWARD = 3.0F;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart frontRightLeg;
    private final ModelPart frontLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart backLeftLeg;

    public OsoAnteojosModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightEar = head.getChild("right_ear");
        this.leftEar = head.getChild("left_ear");
        this.frontRightLeg = root.getChild("front_right_leg");
        this.frontLeftLeg = root.getChild("front_left_leg");
        this.backRightLeg = root.getChild("back_right_leg");
        this.backLeftLeg = root.getChild("back_left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -6.0F, -10.0F, 14.0F, 12.0F, 20.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-4.5F, -4.5F, -7.0F, 9.0F, 8.0F, 8.0F)
                        .texOffs(34, 32).addBox(-2.5F, 0.0F, -10.0F, 5.0F, 3.5F, 3.0F),
                PartPose.offset(0.0F, 10.0F, -10.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.25F, -2.0F, -1.0F, 2.5F, 2.5F, 2.0F),
                PartPose.offset(4.25F, -4.0F, -2.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.25F, -2.0F, -1.0F, 2.5F, 2.5F, 2.0F),
                PartPose.offset(-4.25F, -4.0F, -2.0F));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(70, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F);
        root.addOrReplaceChild("front_right_leg", leg, PartPose.offset(-4.0F, 16.0F, -6.5F));
        root.addOrReplaceChild("front_left_leg", leg, PartPose.offset(4.0F, 16.0F, -6.5F));
        root.addOrReplaceChild("back_right_leg", leg, PartPose.offset(-4.0F, 16.0F, 6.5F));
        root.addOrReplaceChild("back_left_leg", leg, PartPose.offset(4.0F, 16.0F, 6.5F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.1F * state.walkAnimationSpeed;
        this.frontRightLeg.xRot += swing;
        this.backLeftLeg.xRot += swing;
        this.frontLeftLeg.xRot -= swing;
        this.backRightLeg.xRot -= swing;
        // Camina pesado: el lomo rueda de un lado a otro y la cabeza va al compás
        this.body.zRot += swing * 0.07F;
        this.head.zRot -= swing * 0.05F;
        this.head.y += Mth.cos(state.walkAnimationPos * 1.3324F) * 0.7F * Math.min(1.0F, state.walkAnimationSpeed);
        rest(state);
        if (state.pose > 0.0F) {
            rearUp(state);
        }
    }

    /** Respira hondo, sacude las orejas y olfatea el suelo cuando no anda. */
    private void rest(FolkRenderState state) {
        float breath = Mth.sin(state.idleTicks * 0.06F);
        this.body.xScale += breath * 0.015F;
        this.body.yScale += breath * 0.02F;
        this.rightEar.zRot -= IdleMotion.window(state.idleTicks, 110.0F, 9.0F, 4.5F) * 0.5F;
        this.leftEar.zRot += IdleMotion.window(state.idleTicks + 60.0F, 150.0F, 9.0F, 4.5F) * 0.5F;

        float still = (1.0F - Math.min(1.0F, state.walkAnimationSpeed)) * (1.0F - state.pose);
        float sniff = IdleMotion.window(state.idleTicks, 320.0F, 80.0F, 14.0F) * still;
        this.head.y += sniff * 2.0F;
        this.head.xRot += sniff * (0.45F + Mth.sin(state.ageInTicks * 0.9F) * 0.05F);
    }

    /** Se para sobre las patas traseras y empuja el tronco con las delanteras, una y otra vez. */
    private void rearUp(FolkRenderState state) {
        float angle = state.pose * REAR_ANGLE;
        for (ModelPart part : new ModelPart[] {body, head, frontRightLeg, frontLeftLeg}) {
            turnAroundHip(part, angle);
        }
        this.backRightLeg.z -= state.pose * REAR_FORWARD;
        this.backLeftLeg.z -= state.pose * REAR_FORWARD;

        float push = Mth.sin(state.ageInTicks * 0.8F) * state.pose;
        this.body.xRot += push * 0.04F;
        this.head.xRot += angle * 0.75F + push * 0.06F;
        this.frontRightLeg.xRot -= state.pose * 0.65F - push * 0.18F;
        this.frontLeftLeg.xRot -= state.pose * 0.65F - push * 0.18F;
        this.frontRightLeg.yRot -= state.pose * 0.15F;
        this.frontLeftLeg.yRot += state.pose * 0.15F;
    }

    private void turnAroundHip(ModelPart part, float angle) {
        float y = part.y - HIP_Y;
        float z = part.z - HIP_Z;
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);
        part.y = HIP_Y + y * cos + z * sin;
        part.z = HIP_Z - y * sin + z * cos - angle / REAR_ANGLE * REAR_FORWARD;
        part.xRot -= angle;
    }
}
