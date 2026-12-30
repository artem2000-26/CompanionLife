package ru.companionlife.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import ru.companionlife.CompanionLife;
import ru.companionlife.entity.CompanionEntity;

/**
 * Alice uses the baked model from Blockbench, Mira uses the standard player shape.
 */
public class CompanionRenderer extends MobRenderer<CompanionEntity, EntityModel<CompanionEntity>> {
    private static final ResourceLocation ALICE_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            CompanionLife.MOD_ID, "textures/entity/alice.png");
    private static final ResourceLocation MIRA_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            CompanionLife.MOD_ID, "textures/entity/mira.png");
    private static final ResourceLocation ALICE_MODEL = ResourceLocation.fromNamespaceAndPath(
            CompanionLife.MOD_ID, "models/entity/alice_model.json");

    private final EntityModel<CompanionEntity> miraModel;
    private final EntityModel<CompanionEntity> aliceModel;

    public CompanionRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.35F);
        this.miraModel = this.model;
        EntityModel<CompanionEntity> alice;
        try {
            alice = new BakedCompanionModel(context.getResourceManager().getResourceOrThrow(ALICE_MODEL));
        } catch (Exception e) {
            CompanionLife.LOGGER.error("Could not load Alice model, using the standard shape", e);
            alice = this.miraModel;
        }
        this.aliceModel = alice;
    }

    @Override
    public void render(CompanionEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        this.model = entity.getCharacterId() == 0 ? aliceModel : miraModel;
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(CompanionEntity entity) {
        return entity.getCharacterId() == 0 ? ALICE_TEXTURE : MIRA_TEXTURE;
    }
}
