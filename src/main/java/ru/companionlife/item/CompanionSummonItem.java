package ru.companionlife.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ru.companionlife.entity.CompanionEntity;
import ru.companionlife.registry.ModEntities;

public class CompanionSummonItem extends Item {
    private final int characterId;

    public CompanionSummonItem(int characterId, Properties properties) {
        super(properties);
        this.characterId = characterId;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) return InteractionResult.FAIL;
        companion.setCharacterId(characterId);
        companion.setOwnerUUID(player.getUUID());
        companion.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                player.getYRot(), 0);
        level.addFreshEntity(companion);
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
