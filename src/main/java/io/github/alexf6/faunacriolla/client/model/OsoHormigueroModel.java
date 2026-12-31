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
 * Oso hormiguero: camina con la trompa hacia el suelo, saca la lengua al olfatear y se para en dos patas para amenazar.
 */
public class OsoHormigueroModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("oso_hormiguero"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart snout;
    private final ModelPart tongue;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightBackLeg;
    private final ModelPart leftBackLeg;
    private final ModelPart tail;
    private final ModelPart tailTip;

    public OsoHormigueroModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("body").getChild("head");
        this.snout = root.getChild("body").getChild("head").getChild("snout");
        this.tongue = root.getChild("body").getChild("head").getChild("snout").getChild("tongue");
        this.rightFrontLeg = root.getChild("body").getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("body").getChild("left_front_leg");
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
                        .texOffs(0, 0).addBox(-4.0F, -4.5F, -15.0F, 8.0F, 9.0F, 16.0F)
                        .texOffs(0, 25).addBox(-1.0F, -6.5F, -13.0F, 2.0F, 2.0F, 13.0F),
                PartPose.offset(0.0F, 12.5F, 7.0F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(60, 25).addBox(-2.5F, -2.5F, -4.5F, 5.0F, 5.0F, 5.0F)
                        .texOffs(100, 25).addBox(-2.0F, -1.5F, -9.0F, 4.0F, 3.5F, 5.0F)
                        .texOffs(21, 40).addBox(-3.0F, -3.75F, -2.0F, 1.5F, 2.0F, 1.0F)
                        .texOffs(21, 40).addBox(1.5F, -3.75F, -2.0F, 1.5F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -1.5F, -14.5F, 0.25F, 0.0F, 0.0F));
        PartDefinition snout = head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(80, 25).addBox(-1.25F, -1.25F, -7.0F, 2.5F, 2.5F, 7.5F),
                PartPose.offsetAndRotation(0.0F, 0.25F, -8.5F, 0.12F, 0.0F, 0.0F));
        snout.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-0.5F, 0.0F, -5.0F, 1.0F, 0.0F, 5.0F),
                PartPose.offset(0.0F, 0.5F, -6.0F));
        body.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(46, 25).addBox(-1.75F, -1.0F, -1.75F, 3.5F, 10.5F, 3.5F)
                        .texOffs(12, 40).addBox(-1.5F, 7.5F, -3.25F, 3.0F, 2.0F, 1.5F),
                PartPose.offset(-2.6F, 2.0F, -12.5F));
        root.addOrReplaceChild("right_back_leg",
                CubeListBuilder.create()
                        .texOffs(30, 25).addBox(-1.9F, -1.5F, -1.9F, 3.8F, 11.0F, 3.8F),
                PartPose.offset(-2.6F, 14.5F, 6.0F));
        body.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(46, 25).addBox(-1.75F, -1.0F, -1.75F, 3.5F, 10.5F, 3.5F)
                        .texOffs(12, 40).addBox(-1.5F, 7.5F, -3.25F, 3.0F, 2.0F, 1.5F),
                PartPose.offset(2.6F, 2.0F, -12.5F));
        root.addOrReplaceChild("left_back_leg",
                CubeListBuilder.create()
                        .texOffs(30, 25).addBox(-1.9F, -1.5F, -1.9F, 3.8F, 11.0F, 3.8F),
                PartPose.offset(2.6F, 14.5F, 6.0F));
        PartDefinition tail = root.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(78, 0).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 9.5F, 7.5F, -0.18F, 0.0F, 0.0F));
        tail.addOrReplaceChild("tail_tip",
                CubeListBuilder.create()
                        .texOffs(48, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 11.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 7.5F, 0.1F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float sway = Mth.sin(state.ageInTicks * 0.06F);
        this.tail.yRot += sway * 0.08F;
        this.tailTip.yRot += Mth.sin(state.ageInTicks * 0.06F - 0.7F) * 0.12F;
        // Olfatea a ratos: baja la trompa y asoma la lengua.
        float sniff = Math.max(0.0F, Mth.sin(state.ageInTicks * 0.04F));
        this.snout.xRot += sniff * 0.15F;
        this.tongue.z += 4.5F - Math.max(0.0F, Mth.sin(state.ageInTicks * 0.45F)) * sniff * 4.5F;
        if (state.sitting) {
            this.body.y += 6.0F;
            this.tail.y += 6.0F;
            this.rightBackLeg.y += 6.0F;
            this.leftBackLeg.y += 6.0F;
            this.rightFrontLeg.xRot -= 1.45F;
            this.leftFrontLeg.xRot -= 1.45F;
            this.rightBackLeg.xRot -= 1.45F;
            this.leftBackLeg.xRot -= 1.45F;
            this.tail.xRot += 0.2F;
            return;
        }
        float swing = Mth.cos(state.walkAnimationPos * 0.7F) * state.walkAnimationSpeed;
        float grounded = 1.0F - state.pose;
        this.rightBackLeg.xRot -= swing;
        this.leftBackLeg.xRot += swing;
        this.rightFrontLeg.xRot += swing * grounded;
        this.leftFrontLeg.xRot -= swing * grounded;
        // En dos patas: el cuerpo gira desde la cadera, los brazos se abren y dan zarpazos.
        float swipe = Mth.sin(state.ageInTicks * 0.5F) * 0.35F;
        this.body.xRot -= state.pose * 1.05F;
        this.head.xRot += state.pose * 0.8F;
        this.rightFrontLeg.xRot -= state.pose * (0.3F + swipe);
        this.leftFrontLeg.xRot -= state.pose * (0.3F - swipe);
        this.rightFrontLeg.zRot += state.pose * 1.2F;
        this.leftFrontLeg.zRot -= state.pose * 1.2F;
    }
}
