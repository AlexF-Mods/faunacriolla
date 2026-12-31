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
 * Colibrí: siempre en el aire, con las alas tan rápidas que apenas se ven, y se inclina para beber de las flores.
 */
public class ColibriModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("colibri"), "main");

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart tail;

    public ColibriModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightWing = root.getChild("body").getChild("right_wing");
        this.leftWing = root.getChild("body").getChild("left_wing");
        this.tail = root.getChild("body").getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 19.5F, 0.0F, -0.75F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(12, 7).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 0.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.2F, 1.8F, -0.25F, 0.0F, 0.0F));
        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(14, 0).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 3.0F, 3.0F)
                        .texOffs(0, 7).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offset(0.0F, 17.6F, -1.4F));
        body.addOrReplaceChild("right_wing",
                CubeListBuilder.create()
                        .texOffs(0, 13).addBox(-8.0F, 0.0F, -1.0F, 8.0F, 0.0F, 4.0F),
                PartPose.offset(-1.2F, -1.3F, -1.2F));
        body.addOrReplaceChild("left_wing",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(0.0F, 0.0F, -1.0F, 8.0F, 0.0F, 4.0F),
                PartPose.offset(1.2F, -1.3F, -1.2F));
        body.addOrReplaceChild("feet",
                CubeListBuilder.create()
                        .texOffs(24, 17).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 1.5F, 0.8F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;

        float bob = Mth.sin(state.ageInTicks * 0.35F) * 0.5F;
        float flap = Mth.sin(state.ageInTicks * 2.6F) * 0.85F;
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        this.body.y += bob;
        this.head.y += bob;
        this.rightWing.zRot += flap;
        this.leftWing.zRot -= flap;
        this.rightWing.yRot += flap * 0.3F;
        this.leftWing.yRot -= flap * 0.3F;
        // Al avanzar se tiende; al beber se endereza y mete el pico en la flor.
        this.body.xRot += speed * 0.45F;
        if (state.drinking) {
            this.body.xRot -= 0.25F;
            this.head.xRot += 0.25F + Mth.sin(state.ageInTicks * 0.6F) * 0.08F;
        }
        this.tail.xRot += Mth.sin(state.ageInTicks * 0.35F - 0.6F) * 0.18F;
    }
}
