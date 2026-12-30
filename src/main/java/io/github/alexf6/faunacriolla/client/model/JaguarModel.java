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
 * Jaguar: se agazapa al acechar, estira el cuerpo al saltar y se echa cuando le ordenan quedarse.
 */
public class JaguarModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("jaguar"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightBackLeg;
    private final ModelPart leftBackLeg;
    private final ModelPart tail;
    private final ModelPart tailTip;

    public JaguarModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = root.getChild("head").getChild("jaw");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightBackLeg = root.getChild("right_back_leg");
        this.leftBackLeg = root.getChild("left_back_leg");
        this.tail = root.getChild("tail");
        this.tailTip = root.getChild("tail").getChild("tail_tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 17.0F),
                PartPose.offset(0.0F, 11.5F, 1.0F));
        body.addOrReplaceChild("chest",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-4.5F, -4.5F, -4.0F, 9.0F, 9.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-4.0F, -4.5F, -6.0F, 8.0F, 7.0F, 6.0F)
                        .texOffs(70, 25).addBox(-2.5F, -1.0F, -9.0F, 5.0F, 3.0F, 3.0F)
                        .texOffs(102, 25).addBox(-5.0F, -6.5F, -3.0F, 3.0F, 2.0F, 1.0F)
                        .texOffs(102, 25).addBox(2.0F, -6.5F, -3.0F, 3.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 9.5F, -10.0F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(86, 25).addBox(-2.0F, 0.0F, -4.5F, 4.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 2.0F, -4.0F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.5F, 4.0F),
                PartPose.offset(-2.8F, 14.5F, -8.0F));
        root.addOrReplaceChild("right_back_leg",
                CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.5F, 4.0F),
                PartPose.offset(-2.8F, 14.5F, 8.0F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.5F, 4.0F),
                PartPose.offset(2.8F, 14.5F, -8.0F));
        root.addOrReplaceChild("left_back_leg",
                CubeListBuilder.create()
                        .texOffs(100, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.5F, 4.0F),
                PartPose.offset(2.8F, 14.5F, 8.0F));
        PartDefinition tail = root.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(28, 25).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 10.0F, -0.7F, 0.0F, 0.0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(50, 25).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 8.6F, 0.55F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * state.walkAnimationSpeed;
        float sway = Mth.sin(state.ageInTicks * 0.07F);
        this.tail.yRot += sway * 0.2F;
        this.tailTip.yRot += sway * 0.25F;
        this.jaw.xRot += state.angry ? 0.35F : 0.0F;
        if (state.sitting) {
            lower(7.5F);
            this.rightFrontLeg.xRot = -1.45F;
            this.leftFrontLeg.xRot = -1.45F;
            this.rightBackLeg.xRot = 1.45F;
            this.leftBackLeg.xRot = 1.45F;
            this.tail.xRot += 0.35F;
            return;
        }
        if (state.airborne && state.angry) {
            this.rightFrontLeg.xRot = -1.2F;
            this.leftFrontLeg.xRot = -1.2F;
            this.rightBackLeg.xRot = 1.1F;
            this.leftBackLeg.xRot = 1.1F;
            this.tail.xRot += 0.6F;
            return;
        }
        this.rightFrontLeg.xRot += swing;
        this.leftBackLeg.xRot += swing;
        this.leftFrontLeg.xRot -= swing;
        this.rightBackLeg.xRot -= swing;
        if (state.crouching) {
            lower(3.0F);
            this.rightFrontLeg.xRot -= 0.55F;
            this.leftFrontLeg.xRot -= 0.55F;
            this.rightBackLeg.xRot += 0.55F;
            this.leftBackLeg.xRot += 0.55F;
            this.tail.xRot += 0.5F;
        }
    }

    private void lower(float pixels) {
        this.body.y += pixels;
        this.head.y += pixels;
        this.tail.y += pixels;
        this.rightFrontLeg.y += pixels;
        this.leftFrontLeg.y += pixels;
        this.rightBackLeg.y += pixels;
        this.leftBackLeg.y += pixels;
    }
}
