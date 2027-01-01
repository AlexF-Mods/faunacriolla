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
 * Modelo 3D del Chigüiro (capibara) con pose sentada cuando está domesticado.
 */
public class ChiguiroModel extends EntityModel<FolkRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FaunaCriollaMod.id("chiguiro"), "main");

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart frontRightLeg;
    private final ModelPart frontLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart backLeftLeg;

    public ChiguiroModel(ModelPart root) {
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
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -4.5F, -7.0F, 10.0F, 9.0F, 14.0F),
                PartPose.offset(0.0F, 14.5F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 23).addBox(-3.5F, -4.0F, -7.0F, 7.0F, 6.0F, 8.0F),
                PartPose.offset(0.0F, 12.0F, -6.5F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(34, 0).addBox(-0.75F, -1.5F, -1.0F, 1.5F, 2.0F, 2.0F),
                PartPose.offset(3.25F, -3.5F, -1.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(34, 0).addBox(-0.75F, -1.5F, -1.0F, 1.5F, 2.0F, 2.0F),
                PartPose.offset(-3.25F, -3.5F, -1.0F));

        CubeListBuilder leg = CubeListBuilder.create().texOffs(34, 24).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F);
        root.addOrReplaceChild("front_right_leg", leg, PartPose.offset(-3.0F, 19.0F, -4.5F));
        root.addOrReplaceChild("front_left_leg", leg, PartPose.offset(3.0F, 19.0F, -4.5F));
        root.addOrReplaceChild("back_right_leg", leg, PartPose.offset(-3.0F, 19.0F, 4.5F));
        root.addOrReplaceChild("back_left_leg", leg, PartPose.offset(3.0F, 19.0F, 4.5F));

        return LayerDefinition.create(mesh, 64, 40);
    }

    @Override
    public void setupAnim(FolkRenderState state) {
        super.setupAnim(state);
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot += state.yRot * Mth.DEG_TO_RAD;
        if (state.pose > 0.0F) {
            dance(state, state.pose);
        } else if (state.sitting) {
            sit(state);
        } else {
            walk(state);
        }

        float breath = Mth.sin(state.idleTicks * 0.08F);
        this.body.xScale += breath * 0.015F;
        this.body.yScale += breath * 0.02F;
        this.rightEar.zRot -= IdleMotion.window(state.idleTicks, 90.0F, 8.0F, 4.0F) * 0.6F;
        this.leftEar.zRot += IdleMotion.window(state.idleTicks + 50.0F, 130.0F, 8.0F, 4.0F) * 0.6F;
    }

    private void walk(FolkRenderState state) {
        float speed = Math.min(1.0F, state.walkAnimationSpeed);
        float swing = Mth.cos(state.walkAnimationPos * 0.6662F) * 1.1F * state.walkAnimationSpeed;
        this.frontRightLeg.xRot += swing;
        this.backLeftLeg.xRot += swing;
        this.frontLeftLeg.xRot -= swing;
        this.backRightLeg.xRot -= swing;
        this.body.zRot += swing * 0.04F;
        this.head.y += Mth.cos(state.walkAnimationPos * 1.3324F) * 0.5F * speed;

        // Quieto, baja la cabeza a ratos y mastica
        float graze = IdleMotion.window(state.idleTicks, 340.0F, 110.0F, 14.0F) * (1.0F - speed);
        this.head.y += graze * 2.0F;
        this.head.xRot += graze * (0.55F + Mth.sin(state.ageInTicks * 0.7F) * 0.07F);
    }

    /** Echado, cabecea de sueño. */
    private void sit(FolkRenderState state) {
        this.body.y += 3.0F;
        this.head.y += 3.0F;
        for (ModelPart leg : new ModelPart[] {frontRightLeg, frontLeftLeg, backRightLeg, backLeftLeg}) {
            leg.xRot -= 1.2F;
        }
        float nap = IdleMotion.window(state.idleTicks, 300.0F, 160.0F, 45.0F);
        this.head.xRot += nap * 0.35F + Mth.sin(state.idleTicks * 0.08F) * 0.03F;
        this.head.y += nap;
    }

    /**
     * De pie sobre las patas de atrás: caderas a un lado y a otro, brazos que se turnan en alto y, cada pocos compases,
     * una vuelta entera. {@code up} va de 0 (a cuatro patas) a 1.
     */
    private void dance(FolkRenderState state, float up) {
        float beat = state.idleTicks * 0.32F;
        float sway = Mth.sin(beat);
        float bounce = Math.abs(Mth.cos(beat));
        this.body.xRot -= up * 1.35F;
        this.body.y -= up * (1.5F + bounce * 0.9F);
        this.body.zRot += up * sway * 0.16F;
        this.head.y -= up * (6.5F + bounce * 0.9F);
        this.head.z += up * 4.5F;
        this.head.x += up * sway * 1.6F;
        this.head.zRot -= up * sway * 0.28F;
        this.head.xRot += up * (Mth.cos(beat * 2.0F) * 0.12F);
        raise(this.frontRightLeg, up, -1.0F, sway, bounce);
        raise(this.frontLeftLeg, up, 1.0F, sway, bounce);
        this.backRightLeg.z -= up * 4.0F;
        this.backLeftLeg.z -= up * 4.0F;
        this.backRightLeg.y -= up * Math.max(0.0F, sway) * 1.6F;
        this.backLeftLeg.y -= up * Math.max(0.0F, -sway) * 1.6F;
        float turn = IdleMotion.window(state.idleTicks, 157.0F, 22.0F, 11.0F);
        float side = state.idleTicks % 157.0F < 11.0F ? turn * 0.5F : 1.0F - turn * 0.5F;
        this.root.yRot += turn > 0.0F ? up * side * Mth.TWO_PI : 0.0F;
    }

    private static void raise(ModelPart arm, float up, float side, float sway, float bounce) {
        float high = 0.5F + 0.5F * sway * side;
        arm.y -= up * (9.5F + bounce * 0.9F);
        arm.z -= up * 0.6F;
        arm.x += up * (side * 1.4F + sway * 1.0F);
        arm.xRot -= up * 0.6F;
        arm.zRot -= up * side * (0.7F + high * 1.7F);
    }
}
