package ru.companionlife.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import ru.companionlife.entity.CompanionDialogue;
import ru.companionlife.entity.CompanionEntity;
import ru.companionlife.registry.ModEntities;

/**
 * Amulet: right click on a block or in the air to call the companion.
 * If this player's companion of the same character already exists in the world,
 * it is moved to the player instead of creating a duplicate.
 */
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

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        return summon(level, player, context.getItemInHand(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);

        double x = player.getX() + player.getLookAngle().x * 2.0;
        double z = player.getZ() + player.getLookAngle().z * 2.0;
        InteractionResult result = summon(level, player, stack, x, player.getY(), z);
        return new InteractionResultHolder<>(result, stack);
    }

    private InteractionResult summon(Level level, Player player, ItemStack stack, double x, double y, double z) {
        CompanionEntity existing = findExisting(level, player);
        if (existing != null) {
            existing.moveTo(x, y, z, player.getYRot(), 0);
            existing.setFollowing(true);
        } else {
            CompanionEntity companion = ModEntities.COMPANION.get().create(level);
            if (companion == null) return InteractionResult.FAIL;
            companion.setCharacterId(characterId);
            companion.setOwnerUUID(player.getUUID());
            companion.moveTo(x, y, z, player.getYRot(), 0);
            level.addFreshEntity(companion);
        }

        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.sendSystemMessage(Component.literal(CompanionDialogue.NAMES[characterId]
                + " пришла на помощь!").withStyle(ChatFormatting.GREEN));
        return InteractionResult.SUCCESS;
    }

    private CompanionEntity findExisting(Level level, Player player) {
        for (CompanionEntity c : level.getEntitiesOfClass(CompanionEntity.class,
                player.getBoundingBox().inflate(512.0D),
                e -> e.getCharacterId() == characterId && player.getUUID().equals(e.getOwnerUUID()))) {
            return c;
        }
        return null;
    }
}
