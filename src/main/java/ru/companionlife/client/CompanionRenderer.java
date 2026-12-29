package ru.companionlife.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import ru.companionlife.CompanionLife;
import ru.companionlife.entity.CompanionEntity;

public class CompanionRenderer extends MobRenderer<CompanionEntity, PlayerModel<CompanionEntity>> {
    private static final ResourceLocation ALICE = ResourceLocation.fromNamespaceAndPath(CompanionLife.MOD_ID,
            "textures/entity/alice.png");
    private static final ResourceLocation MIRA = ResourceLocation.fromNamespaceAndPath(CompanionLife.MOD_ID,
            "textures/entity/mira.png");

    public CompanionRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(CompanionEntity entity) {
        return entity.getCharacterId() == 0 ? ALICE : MIRA;
    }
}
