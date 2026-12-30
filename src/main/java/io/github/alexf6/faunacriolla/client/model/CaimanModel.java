package io.github.alexf6.faunacriolla.client.model;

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
 * Caimán: en el agua recoge las patas y ondula la cola; al atrapar una presa gira sobre sí mismo.
 */
public class CaimanModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("caiman"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart tailMiddle;
    private final ModelPart tailTip;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightBackLeg;
    private final ModelPart leftBackLeg;

    public CaimanModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("body").getChild("head");
        this.jaw = root.getChild("body").getChild("head").getChild("jaw");
        this.tail = root.getChild("body").getChild("tail");
        this.tailMiddle = root.getChild("body").getChild("tail").getChild("tail_middle");
        this.tailTip = root.getChild("body").getChild("tail").getChild("tail_middle").getChild("tail_tip");
        this.rightFrontLeg = root.getChild("body").getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("body").getChild("left_front_leg");
        this.rightBackLeg = root.getChild("body").getChild("right_back_leg");
        this.leftBackLeg = root.getChild("body").getChild("left_back_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -2.5F, -8.0F, 10.0F, 5.0F, 17.0F)
                        .texOffs(86, 0).addBox(-3.5F, -3.5F, -7.0F, 1.0F, 1.0F, 15.0F)
                        .texOffs(54, 0).addBox(-0.5F, -3.75F, -7.0F, 1.0F, 1.25F, 15.0F)
                        .texOffs(86, 0).addBox(2.5F, -3.5F, -7.0F, 1.0F, 1.0F, 15.0F),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(46, 36).addBox(-3.5F, -2.0F, -6.0F, 7.0F, 3.5F, 6.0F)
                        .texOffs(20, 36).addBox(-2.5F, -1.0F, -14.0F, 5.0F, 2.5F, 8.0F)
                        .texOffs(0, 47).addBox(-3.25F, -3.25F, -5.0F, 2.0F, 1.5F, 2.0F)
                        .texOffs(0, 47).addBox(1.25F, -3.25F, -5.0F, 2.0F, 1.5F, 2.0F),
                PartPose.offset(0.0F, -0.5F, -7.5F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-2.5F, 0.0F, -12.5F, 5.0F, 1.25F, 12.0F),
                PartPose.offset(0.0F, 1.5F, -1.0F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(34, 22).addBox(-3.5F, -1.75F, 0.0F, 7.0F, 4.0F, 8.0F)
                        .texOffs(90, 36).addBox(-2.0F, -2.75F, 0.0F, 1.0F, 1.0F, 8.0F)
                        .texOffs(90, 36).addBox(1.0F, -2.75F, 0.0F, 1.0F, 1.0F, 8.0F),
                PartPose.offset(0.0F, -0.5F, 8.5F));
        PartDefinition tailMiddle = tail.addOrReplaceChild("tail_middle",
                CubeListBuilder.create()
                        .texOffs(64, 22).addBox(-2.5F, -1.5F, 0.0F, 5.0F, 3.5F, 8.0F)
                        .texOffs(72, 36).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 1.5F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 7.5F));
        tailMiddle.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(90, 22).addBox(-1.5F, -1.25F, 0.0F, 3.0F, 2.5F, 9.0F)
                        .texOffs(0, 36).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 1.75F, 9.0F),
                PartPose.offset(0.0F, 0.25F, 7.5F));
        body.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(108, 36).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 1.0F, -5.0F, 0.0F, 0.0F, 0.35F));
        body.addOrReplaceChild("right_back_leg",
                CubeListBuilder.create()
                        .texOffs(108, 36).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 1.0F, 6.0F, 0.0F, 0.0F, 0.35F));
        body.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(108, 36).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 1.0F, -5.0F, 0.0F, 0.0F, -0.35F));
        body.addOrReplaceChild("left_back_leg",
                CubeListBuilder.create()
                        .texOffs(108, 36).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 1.0F, 6.0F, 0.0F, 0.0F, -0.35F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float speed = Math.max(state.walkAnimationSpeed, state.swimming ? 0.25F : 0.0F);
        float phase = state.swimming ? state.ageInTicks * 0.25F : state.walkAnimationPos * 0.6F;
        this.tail.yRot += Mth.sin(phase) * 0.35F * speed;
        this.tailMiddle.yRot += Mth.sin(phase - 0.9F) * 0.5F * speed;
        this.tailTip.yRot += Mth.sin(phase - 1.8F) * 0.6F * speed;
        this.jaw.xRot += state.angry ? 0.4F + Mth.sin(state.ageInTicks * 0.3F) * 0.12F : 0.03F;
        this.body.zRot += state.rollAngle;
        if (state.swimming) {
            this.rightFrontLeg.xRot += 1.2F;
            this.leftFrontLeg.xRot += 1.2F;
            this.rightBackLeg.xRot += 1.2F;
            this.leftBackLeg.xRot += 1.2F;
            return;
        }
        float swing = Mth.cos(state.walkAnimationPos * 0.9F) * state.walkAnimationSpeed;
        this.rightFrontLeg.xRot += swing;
        this.leftBackLeg.xRot += swing;
        this.leftFrontLeg.xRot -= swing;
        this.rightBackLeg.xRot -= swing;
    }
}
