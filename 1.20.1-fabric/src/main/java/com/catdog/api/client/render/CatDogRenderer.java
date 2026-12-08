package com.catdog.api.client.render;

import com.catdog.api.core.CatDogModelData;
import com.catdog.api.object.ICatDogAnimatable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import java.util.List;

public class CatDogRenderer {

    public static void render(ICatDogAnimatable animatable, float ageInTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        CatDogModelData model = CatDogModelData.getOrLoad(animatable.getModelLocation());
        if (model == null) return;

        if (animatable.getAnimationController() != null) {
            animatable.getAnimationController().applyAnimations(model, ageInTicks);
        }

        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(animatable.getTextureLocation()));

        poseStack.pushPose();
        for (CatDogModelData.Cube cube : model.root_cubes) {
            renderCube(cube, model.meta, poseStack, buffer, packedLight, packedOverlay);
        }
        for (CatDogModelData.Mesh mesh : model.root_meshes) {
            renderMesh(mesh, model.meta, poseStack, buffer, packedLight, packedOverlay);
        }
        for (CatDogModelData.Bone bone : model.bones) {
            renderBone(bone, model.meta, poseStack, buffer, packedLight, packedOverlay);
        }
        poseStack.popPose();
    }

    private static void renderBone(CatDogModelData.Bone bone, CatDogModelData.Meta meta, PoseStack poseStack, VertexConsumer buffer, int light, int overlay) {
        poseStack.pushPose();
        float px = (bone.pivot[0] + bone.animPos[0]) / 16.0f;
        float py = (bone.pivot[1] + bone.animPos[1]) / 16.0f;
        float pz = (bone.pivot[2] + bone.animPos[2]) / 16.0f;
        poseStack.translate(px, py, pz);

        poseStack.mulPose(Axis.ZP.rotationDegrees(bone.rotation[2] + bone.animRot[2]));
        poseStack.mulPose(Axis.YP.rotationDegrees(bone.rotation[1] + bone.animRot[1]));
        poseStack.mulPose(Axis.XP.rotationDegrees(bone.rotation[0] + bone.animRot[0]));
        poseStack.scale(bone.animScale[0], bone.animScale[1], bone.animScale[2]);

        poseStack.translate(-bone.pivot[0] / 16.0f, -bone.pivot[1] / 16.0f, -bone.pivot[2] / 16.0f);

        for (CatDogModelData.Cube cube : bone.cubes) renderCube(cube, meta, poseStack, buffer, light, overlay);
        for (CatDogModelData.Mesh mesh : bone.meshes) renderMesh(mesh, meta, poseStack, buffer, light, overlay);
        for (CatDogModelData.Bone child : bone.children) renderBone(child, meta, poseStack, buffer, light, overlay);
        poseStack.popPose();
    }

    private static void renderMesh(CatDogModelData.Mesh mesh, CatDogModelData.Meta meta, PoseStack poseStack, VertexConsumer buffer, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(mesh.origin[0] / 16f, mesh.origin[1] / 16f, mesh.origin[2] / 16f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(mesh.rotation[2]));
        poseStack.mulPose(Axis.YP.rotationDegrees(mesh.rotation[1]));
        poseStack.mulPose(Axis.XP.rotationDegrees(mesh.rotation[0]));
        poseStack.translate(-mesh.origin[0] / 16f, -mesh.origin[1] / 16f, -mesh.origin[2] / 16f);

        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        for (CatDogModelData.MeshFace face : mesh.faces.values()) {
            List<String> verts = face.vertices;
            if (verts.size() < 3) continue;
            for (int i = 0; i < 4; i++) {
                String vKey = verts.get(Math.min(i, verts.size() - 1));
                float[] pos = mesh.vertices.getOrDefault(vKey, new float[]{0, 0, 0});
                float[] uv = face.uv.getOrDefault(vKey, new float[]{0, 0});
                buffer.vertex(pose, pos[0] / 16f, pos[1] / 16f, pos[2] / 16f)
                      .color(255, 255, 255, 255)
                      .uv(uv[0] / meta.texture_width, uv[1] / meta.texture_height)
                      .overlayCoords(overlay)
                      .uv2(light)
                      .normal(normal, 0, 1, 0)
                      .endVertex();
            }
        }
        poseStack.popPose();
    }

    private static void renderCube(CatDogModelData.Cube cube, CatDogModelData.Meta meta, PoseStack poseStack, VertexConsumer buffer, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(cube.origin[0] / 16f, cube.origin[1] / 16f, cube.origin[2] / 16f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(cube.rotation[2]));
        poseStack.mulPose(Axis.YP.rotationDegrees(cube.rotation[1]));
        poseStack.mulPose(Axis.XP.rotationDegrees(cube.rotation[0]));
        poseStack.translate(-cube.origin[0] / 16f, -cube.origin[1] / 16f, -cube.origin[2] / 16f);

        float x1 = (cube.from[0] - cube.inflate) / 16f;
        float y1 = (cube.from[1] - cube.inflate) / 16f;
        float z1 = (cube.from[2] - cube.inflate) / 16f;
        float x2 = (cube.to[0] + cube.inflate) / 16f;
        float y2 = (cube.to[1] + cube.inflate) / 16f;
        float z2 = (cube.to[2] + cube.inflate) / 16f;

        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        drawFace(buffer, pose, normal, cube.faces.get("north"), meta, x2, y2, z1, x1, y2, z1, x1, y1, z1, x2, y1, z1, 0, 0, -1, light, overlay);
        drawFace(buffer, pose, normal, cube.faces.get("south"), meta, x1, y2, z2, x2, y2, z2, x2, y1, z2, x1, y1, z2, 0, 0, 1, light, overlay);
        drawFace(buffer, pose, normal, cube.faces.get("west"),  meta, x1, y2, z1, x1, y2, z2, x1, y1, z2, x1, y1, z1, -1, 0, 0, light, overlay);
        drawFace(buffer, pose, normal, cube.faces.get("east"),  meta, x2, y2, z2, x2, y2, z1, x2, y1, z1, x2, y1, z2, 1, 0, 0, light, overlay);
        drawFace(buffer, pose, normal, cube.faces.get("up"),    meta, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, 0, 1, 0, light, overlay);
        drawFace(buffer, pose, normal, cube.faces.get("down"),  meta, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, 0, -1, 0, light, overlay);

        poseStack.popPose();
    }

    private static void drawFace(VertexConsumer buf, Matrix4f pose, Matrix3f norm, CatDogModelData.CubeFace face, CatDogModelData.Meta meta,
                                 float x1, float y1, float z1, float x2, float y2, float z2,
                                 float x3, float y3, float z3, float x4, float y4, float z4,
                                 float nx, float ny, float nz, int light, int overlay) {
        if (face == null) return;
        float u1 = face.uv[0] / meta.texture_width;
        float v1 = face.uv[1] / meta.texture_height;
        float u2 = face.uv[2] / meta.texture_width;
        float v2 = face.uv[3] / meta.texture_height;

        buf.vertex(pose, x1, y1, z1).color(255,255,255,255).uv(u1, v1).overlayCoords(overlay).uv2(light).normal(norm, nx, ny, nz).endVertex();
        buf.vertex(pose, x2, y2, z2).color(255,255,255,255).uv(u2, v1).overlayCoords(overlay).uv2(light).normal(norm, nx, ny, nz).endVertex();
        buf.vertex(pose, x3, y3, z3).color(255,255,255,255).uv(u2, v2).overlayCoords(overlay).uv2(light).normal(norm, nx, ny, nz).endVertex();
        buf.vertex(pose, x4, y4, z4).color(255,255,255,255).uv(u1, v2).overlayCoords(overlay).uv2(light).normal(norm, nx, ny, nz).endVertex();
    }
}
