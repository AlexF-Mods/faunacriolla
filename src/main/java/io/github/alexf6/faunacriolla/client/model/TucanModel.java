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
 * Tucán: pliega las alas en el suelo y las abre al volar.
 */
public class TucanModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("tucan"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public TucanModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = root.getChild("body").getChild("tail");
        this.rightWing = root.getChild("body").getChild("right_wing");
        this.leftWing = root.getChild("body").getChild("left_wing");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.9F, -2.5F, -3.5F, 3.8F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 18.5F, 0.0F, -0.45F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(16, 12).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 3.0F, 0.1F, 0.0F, 0.0F));
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 4.0F, 7.0F),
                PartPose.offset(-2.0F, -2.0F, -2.5F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(50, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                        .texOffs(54, 12).addBox(-1.0F, 3.0F, -2.0F, 2.0F, 0.5F, 3.0F),
                PartPose.offset(-1.1F, 20.5F, 0.5F));
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 7.0F),
                PartPose.offset(2.0F, -2.0F, -2.5F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(50, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                        .texOffs(54, 12).addBox(-1.0F, 3.0F, -2.0F, 2.0F, 0.5F, 3.0F),
                PartPose.offset(1.1F, 20.5F, 0.5F));
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2.0F, -3.5F, -2.5F, 4.0F, 4.0F, 4.0F)
                        .texOffs(38, 0).addBox(-1.0F, -3.0F, -9.5F, 2.0F, 2.5F, 7.0F),
                PartPose.offset(0.0F, 16.0F, -2.5F));
        head.addOrReplaceChild("beak_lower",
                CubeListBuilder.create()
                        .texOffs(34, 12).addBox(-1.0F, 0.0F, -6.0F, 2.0F, 1.0F, 6.0F),
                PartPose.offset(0.0F, -0.5F, -2.5F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        if (state.airborne) {
            float flap = Mth.sin(state.ageInTicks * 0.9F) * 0.7F;
            this.body.xRot += 0.3F;
            this.rightWing.zRot += 1.35F + flap;
            this.leftWing.zRot -= 1.35F + flap;
            this.rightLeg.xRot += 0.9F;
            this.leftLeg.xRot += 0.9F;
            return;
        }
        float swing = Mth.cos(state.walkAnimationPos * 1.2F) * state.walkAnimationSpeed;
        this.rightLeg.xRot += swing;
        this.leftLeg.xRot -= swing;
        this.tail.xRot += Mth.sin(state.ageInTicks * 0.1F) * 0.05F;
        if (state.sitting) {
            this.body.y += 1.5F;
            this.head.y += 1.5F;
            this.rightLeg.visible = false;
            this.leftLeg.visible = false;
        } else {
            this.rightLeg.visible = true;
            this.leftLeg.visible = true;
        }
    }
}
