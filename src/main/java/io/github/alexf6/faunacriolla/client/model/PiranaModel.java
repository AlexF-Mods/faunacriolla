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
 * Piraña: nada coleando, abre y cierra la mandíbula al atacar y fuera del agua cae de lado.
 */
public class PiranaModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("pirana"), "main");

    private final ModelPart body;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart rightFin;
    private final ModelPart leftFin;

    public PiranaModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.jaw = root.getChild("body").getChild("jaw");
        this.tail = root.getChild("body").getChild("tail");
        this.rightFin = root.getChild("body").getChild("right_fin");
        this.leftFin = root.getChild("body").getChild("left_fin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -3.0F, -3.0F, 3.0F, 6.0F, 6.0F)
                        .texOffs(12, 12).addBox(0.0F, -5.0F, -1.0F, 0.0F, 2.0F, 4.0F)
                        .texOffs(20, 12).addBox(0.0F, 3.0F, 0.0F, 0.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 20.5F, 0.0F));
        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, -0.5F, -3.0F));
        body.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(0, 19).addBox(-1.5F, -0.5F, -3.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, 1.5F, -3.0F));
        body.addOrReplaceChild("right_fin",
                CubeListBuilder.create()
                        .texOffs(18, 19).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, 1.0F, -1.5F, 0.0F, -0.6F, 0.0F));
        body.addOrReplaceChild("left_fin",
                CubeListBuilder.create()
                        .texOffs(18, 19).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(1.5F, 1.0F, -1.5F, 0.0F, 0.6F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(12, 19).addBox(-0.5F, -1.5F, 0.0F, 1.0F, 3.0F, 2.0F)
                        .texOffs(18, 0).addBox(0.0F, -3.5F, 1.5F, 0.0F, 7.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, 3.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.body.xRot += state.xRot * Mth.DEG_TO_RAD;
        float rate = state.angry ? 1.1F : 0.6F;
        float stroke = Mth.sin(state.ageInTicks * rate);
        this.body.yRot += stroke * 0.08F;
        this.tail.yRot -= stroke * (state.angry ? 0.65F : 0.45F);
        this.rightFin.yRot -= 0.3F + Mth.sin(state.ageInTicks * 0.4F) * 0.25F;
        this.leftFin.yRot += 0.3F + Mth.sin(state.ageInTicks * 0.4F) * 0.25F;
        this.jaw.xRot += state.angry ? 0.25F + Mth.sin(state.ageInTicks * 1.6F) * 0.25F : 0.05F;
        if (!state.swimming) {
            this.body.zRot += Mth.HALF_PI;
            this.body.y += 2.0F;
        }
    }
}
