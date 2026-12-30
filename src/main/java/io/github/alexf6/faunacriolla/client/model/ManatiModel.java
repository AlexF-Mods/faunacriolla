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
 * Manatí: nada despacio batiendo la cola de arriba abajo.
 */
public class ManatiModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("manati"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightFlipper;
    private final ModelPart leftFlipper;
    private final ModelPart tail;
    private final ModelPart paddle;

    public ManatiModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("body").getChild("head");
        this.rightFlipper = root.getChild("body").getChild("right_flipper");
        this.leftFlipper = root.getChild("body").getChild("left_flipper");
        this.tail = root.getChild("body").getChild("tail");
        this.paddle = root.getChild("body").getChild("tail").getChild("paddle");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, -6.0F, -9.0F, 12.0F, 12.0F, 18.0F)
                        .texOffs(60, 0).addBox(-7.0F, -4.0F, -7.5F, 14.0F, 8.0F, 15.0F),
                PartPose.offset(0.0F, 16.0F, -2.0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(34, 30).addBox(-4.5F, -4.0F, -7.0F, 9.0F, 8.0F, 7.0F)
                        .texOffs(20, 46).addBox(-3.5F, -1.0F, -10.0F, 7.0F, 5.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -8.0F));
        body.addOrReplaceChild("right_flipper",
                CubeListBuilder.create()
                        .texOffs(66, 30).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(-6.0F, 3.5F, -5.0F, 0.0F, 0.0F, 0.5F));
        body.addOrReplaceChild("left_flipper",
                CubeListBuilder.create()
                        .texOffs(66, 30).addBox(0.0F, 0.0F, -2.0F, 2.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(6.0F, 3.5F, -5.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(0, 30).addBox(-5.0F, -4.5F, 0.0F, 10.0F, 9.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 8.5F));
        tail.addOrReplaceChild("paddle",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 4.0F)
                        .texOffs(78, 30).addBox(-6.0F, -1.0F, 3.0F, 12.0F, 2.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 6.5F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float stroke = Mth.sin(state.ageInTicks * 0.12F);
        float strength = 0.12F + Math.min(state.walkAnimationSpeed, 1.0F) * 0.25F;
        this.body.xRot += state.xRot * Mth.DEG_TO_RAD - stroke * strength * 0.15F;
        this.tail.xRot += stroke * strength;
        this.paddle.xRot += Mth.sin(state.ageInTicks * 0.12F - 0.8F) * strength * 1.4F;
        this.rightFlipper.xRot += stroke * 0.25F;
        this.leftFlipper.xRot += stroke * 0.25F;
    }
}
