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
 * Mono capuchino: camina en cuatro patas con la cola en alto y se sienta erguido con las manos en el suelo.
 */
public class MonoCapuchinoModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("mono_capuchino"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart tail;
    private final ModelPart tailMiddle;
    private final ModelPart tailTip;

    public MonoCapuchinoModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("body").getChild("head");
        this.rightArm = root.getChild("body").getChild("right_arm");
        this.leftArm = root.getChild("body").getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.tail = root.getChild("body").getChild("tail");
        this.tailMiddle = root.getChild("body").getChild("tail").getChild("tail_middle");
        this.tailTip = root.getChild("body").getChild("tail").getChild("tail_middle").getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -2.5F, -7.5F, 5.0F, 5.0F, 8.0F),
                PartPose.offset(0.0F, 17.0F, 4.0F));
        body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-3.0F, -2.75F, -2.5F, 6.0F, 5.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, -6.0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(26, 0).addBox(-3.0F, -4.5F, -3.5F, 6.0F, 5.0F, 5.0F)
                        .texOffs(0, 22).addBox(-2.5F, -3.5F, -4.0F, 5.0F, 4.0F, 1.0F)
                        .texOffs(23, 22).addBox(-1.5F, -1.25F, -4.75F, 3.0F, 1.5F, 1.5F)
                        .texOffs(32, 22).addBox(-4.0F, -3.5F, -1.5F, 1.0F, 2.0F, 1.0F)
                        .texOffs(32, 22).addBox(3.0F, -3.5F, -1.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -1.5F, -8.0F));
        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(-2.3F, -0.5F, -6.0F));
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(2.3F, -0.5F, -6.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F)
                        .texOffs(12, 22).addBox(-1.25F, 6.0F, -2.5F, 2.5F, 1.0F, 3.0F),
                PartPose.offset(-1.8F, 17.0F, 3.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.5F, 2.0F)
                        .texOffs(12, 22).addBox(-1.25F, 6.0F, -2.5F, 2.5F, 1.0F, 3.0F),
                PartPose.offset(1.8F, 17.0F, 3.0F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(20, 13).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, 0.5F, 0.45F, 0.0F, 0.0F));
        PartDefinition tailMiddle = tail.addOrReplaceChild("tail_middle",
                CubeListBuilder.create()
                        .texOffs(36, 13).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.75F, 0.0F, 0.0F));
        tailMiddle.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(51, 13).addBox(-0.75F, -0.75F, 0.0F, 1.5F, 1.5F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 1.1F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float sway = Mth.sin(state.ageInTicks * 0.08F);
        this.tail.yRot += sway * 0.2F;
        this.tailMiddle.yRot += Mth.sin(state.ageInTicks * 0.08F - 0.8F) * 0.25F;
        this.tailTip.xRot += Mth.sin(state.ageInTicks * 0.05F) * 0.25F;
        // Ladea la cabeza de vez en cuando, como si algo le llamara la atención.
        this.head.zRot += Math.max(0.0F, Mth.sin(state.ageInTicks * 0.045F) - 0.8F) * 1.6F;
        if (state.sitting) {
            this.body.y += 4.5F;
            this.rightLeg.y += 4.5F;
            this.leftLeg.y += 4.5F;
            this.body.xRot -= 1.0F;
            this.head.xRot += 1.0F;
            this.rightArm.xRot += 0.35F;
            this.leftArm.xRot += 0.35F;
            this.rightLeg.xRot -= 1.4F;
            this.leftLeg.xRot -= 1.4F;
            this.rightLeg.yRot += 0.35F;
            this.leftLeg.yRot -= 0.35F;
            this.tail.xRot += 0.45F;
            return;
        }
        float swing = Mth.cos(state.walkAnimationPos * 0.9F) * state.walkAnimationSpeed;
        this.rightArm.xRot += swing;
        this.leftLeg.xRot += swing;
        this.leftArm.xRot -= swing;
        this.rightLeg.xRot -= swing;
        this.body.y -= Math.abs(swing) * 0.6F;
        this.tail.xRot += Math.min(state.walkAnimationSpeed, 1.0F) * 0.3F;
    }
}
