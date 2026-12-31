package io.github.alexf6.faunacriolla.client.model;

import io.github.alexf6.faunacriolla.FaunaCriollaMod;
import io.github.alexf6.faunacriolla.client.renderer.FolkRenderState;
import io.github.alexf6.faunacriolla.logic.BodyCurve;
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
 * Anaconda: repta ondulando, se enrosca cuando descansa y rodea a su presa en anillos.
 */
public class AnacondaModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("anaconda"), "main");

    private static final int SEGMENTS = 9;
    /** Distancia entre articulaciones, en píxeles del modelo. */
    private static final float SEGMENT_LENGTH = 7.5F;
    /** Lo que sube cada tramo al rodear a la presa, en píxeles. */
    private static final float RING_RISE = 1.7F;

    private final ModelPart[] segments = new ModelPart[SEGMENTS];
    private final float[] yaws = new float[SEGMENTS];
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tongue;

    public AnacondaModel(ModelPart root) {
        super(root);
        ModelPart parent = root;
        for (int i = 0; i < SEGMENTS; i++) {
            parent = parent.getChild("segment" + (i + 1));
            segments[i] = parent;
        }
        this.head = root.getChild("segment1").getChild("head");
        this.jaw = root.getChild("segment1").getChild("head").getChild("jaw");
        this.tongue = root.getChild("segment1").getChild("head").getChild("tongue");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition segment1 = root.addOrReplaceChild("segment1",
                CubeListBuilder.create()
                        .texOffs(28, 14).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 22.0F, -30.0F));
        PartDefinition segment2 = segment1.addOrReplaceChild("segment2",
                CubeListBuilder.create()
                        .texOffs(90, 0).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 8.0F),
                PartPose.offset(0.0F, -0.5F, 7.5F));
        PartDefinition segment3 = segment2.addOrReplaceChild("segment3",
                CubeListBuilder.create()
                        .texOffs(30, 0).addBox(-3.5F, -2.75F, 0.0F, 7.0F, 5.5F, 8.0F),
                PartPose.offset(0.0F, -0.25F, 7.5F));
        PartDefinition segment4 = segment3.addOrReplaceChild("segment4",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, -0.25F, 7.5F));
        PartDefinition segment5 = segment4.addOrReplaceChild("segment5",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-3.5F, -2.75F, 0.0F, 7.0F, 5.5F, 8.0F),
                PartPose.offset(0.0F, 0.25F, 7.5F));
        PartDefinition segment6 = segment5.addOrReplaceChild("segment6",
                CubeListBuilder.create()
                        .texOffs(0, 14).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 8.0F),
                PartPose.offset(0.0F, 0.25F, 7.5F));
        PartDefinition segment7 = segment6.addOrReplaceChild("segment7",
                CubeListBuilder.create()
                        .texOffs(54, 14).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 0.5F, 7.5F));
        PartDefinition segment8 = segment7.addOrReplaceChild("segment8",
                CubeListBuilder.create()
                        .texOffs(80, 14).addBox(-1.75F, -1.5F, 0.0F, 3.5F, 3.0F, 8.0F),
                PartPose.offset(0.0F, 0.5F, 7.5F));
        segment8.addOrReplaceChild("segment9",
                CubeListBuilder.create()
                        .texOffs(103, 14).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F),
                PartPose.offset(0.0F, 0.5F, 7.5F));
        PartDefinition head = segment1.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 27).addBox(-2.5F, -1.75F, -7.0F, 5.0F, 2.5F, 7.5F)
                        .texOffs(61, 27).addBox(-2.0F, -1.25F, -8.0F, 4.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -0.25F, 0.5F));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(25, 27).addBox(-2.0F, 0.0F, -7.0F, 4.0F, 1.0F, 7.0F),
                PartPose.offset(0.0F, 0.75F, -0.5F));
        head.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(47, 27).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 0.0F, 4.0F),
                PartPose.offset(0.0F, 0.6F, -7.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    /** Suma el movimiento a la pose inicial, que {@code super} restaura en cada fotograma. */
    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        float moving = Math.min(1.0F, state.walkAnimationSpeed * 1.5F);
        float strength = state.swimming ? Math.max(0.35F, moving) : moving;
        float phase = state.swimming ? state.ageInTicks * 0.22F : state.walkAnimationPos * 0.5F;
        for (int i = 0; i < SEGMENTS; i++) {
            float yaw = Mth.lerp(state.pose, BodyCurve.slither(i, phase, strength), BodyCurve.coil(i));
            yaws[i] = Mth.lerp(state.ring, yaw, BodyCurve.ring(i));
        }
        float tighten = state.ring * Mth.sin(state.ageInTicks * 0.3F) * 0.03F;
        for (int i = 0; i < SEGMENTS; i++) {
            segments[i].yRot += yaws[i] + (i == 0 ? 0.0F : tighten);
            // La cabeza arriba y la cola en el suelo.
            segments[i].y += state.ring * RING_RISE * (i == 0 ? -(SEGMENTS - 1) : 1);
        }
        // El centro del cuerpo queda siempre sobre la entidad, sea cual sea la postura.
        float[] center = BodyCurve.center(yaws, SEGMENT_LENGTH);
        segments[0].x = -center[0];
        segments[0].z = -center[1];

        // Con la cabeza ya girada hacia el centro del anillo, mirar a la presa la retorcería.
        float look = 1.0F - state.ring;
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD * look - state.pose * 0.3F;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD * look;
        this.head.y -= state.pose * 1.5F;
        this.jaw.xRot += state.angry || state.ring > 0.0F ? 0.45F : 0.0F;
        float flick = Math.max(0.0F, Mth.sin(state.ageInTicks * 0.12F) - 0.6F) * 2.5F;
        this.tongue.z += 4.0F * (1.0F - flick);
        this.tongue.xRot += Mth.sin(state.ageInTicks * 1.8F) * 0.25F;
    }
}
