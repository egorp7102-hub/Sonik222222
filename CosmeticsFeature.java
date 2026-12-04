package dev.aura;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WHITE_TEX = Identifier.of("minecraft", "textures/misc/white.png");

    public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        if (state.invisible) return;

        Cosmetics.CosmeticItem headItem = Cosmetics.getEquipped(Cosmetics.Slot.HEAD);
        if (headItem != null) {
            renderHeadCosmetic(matrices, vertexConsumers, light, headItem);
        }

        Cosmetics.CosmeticItem backItem = Cosmetics.getEquipped(Cosmetics.Slot.BACK);
        if (backItem != null) {
            renderBackCosmetic(matrices, vertexConsumers, light, backItem);
        }

        Cosmetics.CosmeticItem capeItem = Cosmetics.getEquipped(Cosmetics.Slot.CAPE);
        if (capeItem != null) {
            renderCapeCosmetic(matrices, vertexConsumers, light, capeItem);
        }
    }

    private void renderHeadCosmetic(MatrixStack matrices, VertexConsumerProvider consumers, int light, Cosmetics.CosmeticItem item) {
        matrices.push();
        this.getContextModel().head.applyTransform(matrices);

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));
        int c1 = item.primaryColor | 0xFF000000;

        if (item.id.contains("halo")) {
            matrices.translate(0.0F, -0.62F, 0.0F);
            drawBox(matrices, vc, light, -0.22F, -0.02F, -0.22F, 0.22F, 0.02F, -0.16F, c1);
            drawBox(matrices, vc, light, -0.22F, -0.02F, 0.16F, 0.22F, 0.02F, 0.22F, c1);
            drawBox(matrices, vc, light, -0.22F, -0.02F, -0.16F, -0.16F, 0.02F, 0.16F, c1);
            drawBox(matrices, vc, light, 0.16F, -0.02F, -0.16F, 0.22F, 0.02F, 0.16F, c1);
        } else if (item.id.contains("ears") || item.id.contains("horns")) {
            matrices.translate(0.0F, -0.52F, 0.0F);
            drawBox(matrices, vc, light, -0.22F, -0.18F, -0.05F, -0.10F, 0.02F, 0.05F, c1);
            drawBox(matrices, vc, light, 0.10F, -0.18F, -0.05F, 0.22F, 0.02F, 0.05F, c1);
        } else {
            matrices.translate(0.0F, -0.54F, 0.0F);
            drawBox(matrices, vc, light, -0.28F, -0.04F, -0.28F, 0.28F, 0.02F, 0.28F, c1);
            drawBox(matrices, vc, light, -0.18F, -0.20F, -0.18F, 0.18F, -0.04F, 0.18F, item.secondaryColor | 0xFF000000);
        }

        matrices.pop();
    }

    private void renderBackCosmetic(MatrixStack matrices, VertexConsumerProvider consumers, int light, Cosmetics.CosmeticItem item) {
        matrices.push();
        this.getContextModel().body.applyTransform(matrices);

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));
        int c1 = item.primaryColor | 0xFF000000;
        int c2 = item.secondaryColor | 0xFF000000;

        if (item.id.contains("katana")) {
            matrices.translate(0.0F, 0.35F, 0.16F);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(35.0F));
            drawBox(matrices, vc, light, -0.03F, -0.55F, 0.0F, 0.03F, 0.35F, 0.04F, c1);
            drawBox(matrices, vc, light, -0.08F, -0.32F, -0.01F, 0.08F, -0.28F, 0.05F, c2);
        } else if (item.id.contains("wings")) {
            matrices.translate(0.0F, 0.15F, 0.15F);
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-25.0F));
            drawBox(matrices, vc, light, -0.68F, -0.15F, 0.0F, -0.05F, 0.38F, 0.03F, c1);
            matrices.pop();

            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(25.0F));
            drawBox(matrices, vc, light, 0.05F, -0.15F, 0.0F, 0.68F, 0.38F, 0.03F, c1);
            matrices.pop();
        } else {
            matrices.translate(0.0F, 0.12F, 0.14F);
            drawBox(matrices, vc, light, -0.20F, 0.0F, 0.0F, 0.20F, 0.48F, 0.16F, c1);
        }

        matrices.pop();
    }

    private void renderCapeCosmetic(MatrixStack matrices, VertexConsumerProvider consumers, int light, Cosmetics.CosmeticItem item) {
        matrices.push();
        this.getContextModel().body.applyTransform(matrices);
        matrices.translate(0.0F, 0.02F, 0.14F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12.0F));

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));
        drawBox(matrices, vc, light, -0.24F, 0.0F, 0.0F, 0.24F, 0.85F, 0.02F, item.primaryColor | 0xFF000000);
        matrices.pop();
    }

    private static void drawBox(MatrixStack matrices, VertexConsumer vc, int light,
                                float x1, float y1, float z1, float x2, float y2, float z2, int argb) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float a = ((argb >> 24) & 0xFF) / 255f;
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;

        quad(vc, m, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a, light, 0, 0, 1);
        quad(vc, m, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a, light, 0, 0, -1);
        quad(vc, m, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a, light, -1, 0, 0);
        quad(vc, m, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, r, g, b, a, light, 1, 0, 0);
        quad(vc, m, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, r, g, b, a, light, 0, 1, 0);
        quad(vc, m, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a, light, 0, -1, 0);
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float r, float g, float b, float a, int light,
                             float nx, float ny, float nz) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
        vc.vertex(m, x4, y4, z4).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
    }
}
