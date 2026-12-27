package pl.bombelq.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class Cosmetics extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public Cosmetics(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> ctx) { super(ctx); }

    @Override
    public void render(MatrixStack m, VertexConsumerProvider buffers, int light, PlayerEntityRenderState state,
                       float limbAngle, float limbDistance) {
        var me = MinecraftClient.getInstance().player;
        if (me == null || state.id != me.getId() || state.invisible) return;
        VertexConsumer v = buffers.getBuffer(RenderLayer.getDebugQuads());

        m.push();
        getContextModel().head.rotate(m);
        Matrix4f h = m.peek().getPositionMatrix();
        for (int s = -1; s <= 1; s += 2) {
            if (Config.is("cat_ears")) {
                tri(v, h, s * 4.5f, -8, s * 1f, -8, s * 4f, -12, -1, 0xFF222222);
                tri(v, h, s * 3.8f, -8.3f, s * 2f, -8.3f, s * 3.6f, -10.8f, -1.1f, 0xFFFF77BB);
            }
            if (Config.is("bunny_ears")) {
                quad(v, h, s * 1f, -15, s * 3.5f, -8, 0, 0xFFF5F5F5);
                quad(v, h, s * 1.7f, -14, s * 2.8f, -9, -0.1f, 0xFFFF99CC);
            }
        }
        if (Config.is("halo")) {
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8, b = (i + 1) * Math.PI / 8;
                float x1 = (float) Math.cos(a), z1 = (float) Math.sin(a), x2 = (float) Math.cos(b), z2 = (float) Math.sin(b);
                face(v, h, 0xFFFFDD33, new float[]{x1 * 5, -11, z1 * 5}, new float[]{x2 * 5, -11, z2 * 5},
                        new float[]{x2 * 4, -11, z2 * 4}, new float[]{x1 * 4, -11, z1 * 4});
            }
        }
        m.pop();

        if (Config.is("wings")) {
            m.push();
            getContextModel().body.rotate(m);
            Matrix4f b = m.peek().getPositionMatrix();
            float flap = 4 + 3 * (float) Math.sin(System.currentTimeMillis() / 180.0);
            for (int s = -1; s <= 1; s += 2) {
                face(v, b, 0xFFA020F0, new float[]{s, 2, 2.2f}, new float[]{s * 13, -5, 2 + flap},
                        new float[]{s * 14, 3, 2 + flap}, new float[]{s, 6, 2.2f});
                face(v, b, 0xFFFF66CC, new float[]{s, 6, 2.2f}, new float[]{s * 11, 7, 2 + flap},
                        new float[]{s * 8, 13, 2 + flap * 0.7f}, new float[]{s, 9, 2.2f});
            }
            m.pop();
        }
    }

    private static void quad(VertexConsumer v, Matrix4f m, float x1, float y1, float x2, float y2, float z, int c) {
        face(v, m, c, new float[]{x1, y1, z}, new float[]{x2, y1, z}, new float[]{x2, y2, z}, new float[]{x1, y2, z});
    }

    private static void tri(VertexConsumer v, Matrix4f m, float ax, float ay, float bx, float by,
                            float cx, float cy, float z, int c) {
        face(v, m, c, new float[]{ax, ay, z}, new float[]{bx, by, z}, new float[]{cx, cy, z}, new float[]{cx, cy, z});
    }

    /** Rysuje czworokat z obu stron; wspolrzedne w pikselach modelu. */
    private static void face(VertexConsumer v, Matrix4f m, int c, float[]... p) {
        for (int i = 0; i < 4; i++) v.vertex(m, p[i][0] / 16, p[i][1] / 16, p[i][2] / 16).color(c);
        for (int i = 3; i >= 0; i--) v.vertex(m, p[i][0] / 16, p[i][1] / 16, p[i][2] / 16).color(c);
    }
}
