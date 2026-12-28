package ru.companionlife.entity;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class CompanionEntity extends PathfinderMob {
    private static final EntityDataAccessor<Integer> CHARACTER_ID =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRIENDSHIP =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FOLLOWING =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);
    private UUID ownerUUID;

    public CompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARACTER_ID, 0);
        builder.define(FRIENDSHIP, 0);
        builder.define(FOLLOWING, true);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FollowOwnerSimpleGoal(this, 1.12D, 3.0F, 1.5F));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    public void setCharacterId(int id) { entityData.set(CHARACTER_ID, Math.max(0, Math.min(1, id))); }
    public int getCharacterId() { return entityData.get(CHARACTER_ID); }
    public int getFriendship() { return entityData.get(FRIENDSHIP); }
    public void addFriendship(int amount) { entityData.set(FRIENDSHIP, Math.max(0, Math.min(100, getFriendship() + amount))); }
    public boolean isFollowing() { return entityData.get(FOLLOWING); }
    public void setFollowing(boolean value) { entityData.set(FOLLOWING, value); }
    public void setOwnerUUID(UUID uuid) { ownerUUID = uuid; }
    public UUID getOwnerUUID() { return ownerUUID; }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level().isClientSide) return InteractionResult.SUCCESS;

        if (player.isCrouching()) {
            setFollowing(!isFollowing());
            player.sendSystemMessage(Component.literal(getCharacterName() + (isFollowing()
                    ? " теперь следует за тобой." : " будет ждать здесь.")));
            return InteractionResult.CONSUME;
        }

        if (held.is(Items.DIAMOND) || held.is(Items.GOLD_INGOT) || held.is(Items.SUNFLOWER)) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            addFriendship(held.is(Items.DIAMOND) ? 10 : 5);
            player.sendSystemMessage(Component.literal(getCharacterName() + ": " +
                    (getCharacterId() == 0 ? "Спасибо! Мне очень приятно!" : "Ой, спасибо. Это мило.")));
            player.sendSystemMessage(Component.literal("Дружба: " + getFriendship() + "/100"));
            return InteractionResult.CONSUME;
        }

        String line;
        if (getCharacterId() == 0) {
            line = getFriendship() >= 30 ? "Рада тебя видеть! Чем займёмся сегодня?" : "Привет! Давай познакомимся поближе.";
        } else {
            line = getFriendship() >= 30 ? "Хорошо, что ты заглянул." : "Привет. Я пока осматриваюсь.";
        }
        player.sendSystemMessage(Component.literal(getCharacterName() + ": " + line));
        player.sendSystemMessage(Component.literal("Дружба: " + getFriendship() + "/100. Зажми Shift и нажми ПКМ, чтобы переключить следование."));
        return InteractionResult.CONSUME;
    }

    public String getCharacterName() { return getCharacterId() == 0 ? "Алиса" : "Мира"; }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CharacterId", getCharacterId());
        tag.putInt("Friendship", getFriendship());
        tag.putBoolean("Following", isFollowing());
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCharacterId(tag.getInt("CharacterId"));
        entityData.set(FRIENDSHIP, Math.max(0, Math.min(100, tag.getInt("Friendship"))));
        setFollowing(!tag.contains("Following") || tag.getBoolean("Following"));
        if (tag.hasUUID("Owner")) ownerUUID = tag.getUUID("Owner");
    }

    private static class FollowOwnerSimpleGoal extends Goal {
        private final CompanionEntity companion;
        private final double speed;
        private final float startDistance;
        private final float stopDistance;
        private Player owner;

        FollowOwnerSimpleGoal(CompanionEntity companion, double speed, float startDistance, float stopDistance) {
            this.companion = companion; this.speed = speed;
            this.startDistance = startDistance; this.stopDistance = stopDistance;
        }
        @Override public boolean canUse() {
            if (!companion.isFollowing() || companion.ownerUUID == null) return false;
            owner = companion.level().getPlayerByUUID(companion.ownerUUID);
            return owner != null && companion.distanceToSqr(owner) > startDistance * startDistance;
        }
        @Override public boolean canContinueToUse() {
            return companion.isFollowing() && owner != null && owner.isAlive()
                    && companion.distanceToSqr(owner) > stopDistance * stopDistance;
        }
        @Override public void tick() { if (owner != null) companion.getNavigation().moveTo(owner, speed); }
        @Override public void stop() { companion.getNavigation().stop(); owner = null; }
    }
}
