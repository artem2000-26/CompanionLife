package ru.companionlife.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import java.io.Reader;
import net.minecraft.util.FastColor;
import net.minecraft.util.GsonHelper;
import net.minecraft.client.model.EntityModel;
import net.minecraft.server.packs.resources.Resource;
import ru.companionlife.entity.CompanionEntity;

/**
 * A static model baked from a glTF export (see models/entity/alice_model.json).
 * Vertices are stored in Minecraft model pixels (16 px = 1 block), y pointing down, feet at y = 24.
 * It does not animate: the pose is the one from the Blockbench file.
 */
public final class BakedCompanionModel extends EntityModel<CompanionEntity> {
    /** Extra scale for the whole model. 1.0 = as designed in Blockbench. */
    public static final float SCALE = 1.0F;

    private final float[] pos;
    private final float[] uv;
    private final float[] nrm;
    private final int[] idx;

    public BakedCompanionModel(Resource resource) throws IOException {
        try (Reader reader = resource.openAsReader()) {
            JsonObject o = GsonHelper.parse(reader);
            pos = floats(o.getAsJsonArray("p"));
            uv = floats(o.getAsJsonArray("t"));
            nrm = floats(o.getAsJsonArray("n"));
            JsonArray ia = o.getAsJsonArray("i");
            idx = new int[ia.size()];
            for (int i = 0; i < idx.length; i++) idx[i] = ia.get(i).getAsInt();
        }
    }

    private static float[] floats(JsonArray array) {
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; i++) out[i] = array.get(i).getAsFloat();
        return out;
    }

    @Override
    public void setupAnim(CompanionEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // static model: nothing to animate
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, int color) {
        PoseStack.Pose pose = poseStack.last();
        int a = FastColor.ARGB32.alpha(color);
        int r = FastColor.ARGB32.red(color);
        int g = FastColor.ARGB32.green(color);
        int b = FastColor.ARGB32.blue(color);
        float s = SCALE / 16.0F;
        for (int v : idx) {
            buffer.addVertex(pose, pos[v * 3] * s, pos[v * 3 + 1] * s, pos[v * 3 + 2] * s)
                    .setColor(r, g, b, a)
                    .setUv(uv[v * 2], uv[v * 2 + 1])
                    .setOverlay(packedOverlay)
                    .setLight(packedLight)
                    .setNormal(pose, nrm[v * 3], nrm[v * 3 + 1], nrm[v * 3 + 2]);
        }
    }
}
