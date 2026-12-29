package ru.companionlife.entity;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class CompanionEntity extends PathfinderMob {
    public static final int MAX_FRIENDSHIP = 100;
    private static final int GIFT_COOLDOWN_TICKS = 20 * 30;
    private static final int IDLE_COOLDOWN_TICKS = 20 * 60;

    private static final EntityDataAccessor<Integer> CHARACTER_ID =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRIENDSHIP =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FOLLOWING =
            SynchedEntityData.defineId(CompanionEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID ownerUUID;
    private int giftCooldown;
    private int idleCooldown;

    public CompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARACTER_ID, 0);
        builder.define(FRIENDSHIP, 0);
        builder.define(FOLLOWING, true);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FollowOwnerGoal(this, 1.15D, 4.0F, 2.0F, 16.0F));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D) {
            @Override
            public boolean canUse() {
                // Only wander when not following and not waiting in place.
                return !CompanionEntity.this.isFollowing() && super.canUse();
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    // ----- state -----

    public void setCharacterId(int id) { entityData.set(CHARACTER_ID, Math.max(0, Math.min(1, id))); }
    public int getCharacterId() { return entityData.get(CHARACTER_ID); }
    public String getCharacterName() { return CompanionDialogue.NAMES[getCharacterId()]; }

    public int getFriendship() { return entityData.get(FRIENDSHIP); }
    public void addFriendship(int amount) {
        entityData.set(FRIENDSHIP, Math.max(0, Math.min(MAX_FRIENDSHIP, getFriendship() + amount)));
    }

    public boolean isFollowing() { return entityData.get(FOLLOWING); }
    public void setFollowing(boolean value) {
        entityData.set(FOLLOWING, value);
        if (!value) getNavigation().stop();
    }

    public void setOwnerUUID(UUID uuid) { ownerUUID = uuid; }
    public UUID getOwnerUUID() { return ownerUUID; }

    private boolean isOwner(Player player) {
        return ownerUUID == null || ownerUUID.equals(player.getUUID());
    }

    // ----- interaction -----

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;

        if (ownerUUID == null) ownerUUID = player.getUUID();
        if (!isOwner(player)) {
            say(player, CompanionDialogue.notOwner(getCharacterId()));
            return InteractionResult.CONSUME;
        }

        // Shift + right click: toggle following / waiting.
        if (player.isShiftKeyDown()) {
            setFollowing(!isFollowing());
            player.sendSystemMessage(Component.literal(getCharacterName() + " "
                    + CompanionDialogue.followChange(getCharacterId(), isFollowing()))
                    .withStyle(ChatFormatting.GRAY));
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.DIAMOND) || held.is(Items.GOLD_INGOT) || held.is(Items.SUNFLOWER)) {
            return receiveGift(player, held);
        }

        say(player, CompanionDialogue.greet(getCharacterId(), getFriendship(), random));
        sendFriendshipLine(player);
        return InteractionResult.CONSUME;
    }

    private InteractionResult receiveGift(Player player, ItemStack held) {
        if (giftCooldown > 0) {
            say(player, CompanionDialogue.giftCooldown(getCharacterId()));
            return InteractionResult.CONSUME;
        }
        int giftIndex = held.is(Items.DIAMOND) ? 0 : held.is(Items.GOLD_INGOT) ? 1 : 2;
        int gain = giftIndex == 0 ? 10 : 5;

        if (!player.getAbilities().instabuild) held.shrink(1);
        addFriendship(gain);
        giftCooldown = GIFT_COOLDOWN_TICKS;

        say(player, CompanionDialogue.giftThanks(getCharacterId(), giftIndex));
        sendFriendshipLine(player);
        return InteractionResult.CONSUME;
    }

    private void sendFriendshipLine(Player player) {
        int f = getFriendship();
        player.sendSystemMessage(Component.literal("Дружба: " + progressBar(f) + " " + f + "/" + MAX_FRIENDSHIP)
                .withStyle(ChatFormatting.DARK_AQUA));
    }

    private static String progressBar(int friendship) {
        int filled = friendship / 10;
        return "[" + "#".repeat(filled) + "-".repeat(10 - filled) + "]";
    }

    private void say(Player player, String line) {
        player.sendSystemMessage(Component.literal(getCharacterName() + ": ")
                .withStyle(ChatFormatting.AQUA)
                .append(Component.literal(line).withStyle(ChatFormatting.WHITE)));
    }

    // ----- ticking -----

    @Override
    public void tick() {
        super.tick();
        if (giftCooldown > 0) giftCooldown--;
        if (idleCooldown > 0) idleCooldown--;

        if (!level().isClientSide && idleCooldown == 0 && random.nextInt(400) == 0 && ownerUUID != null) {
            Player owner = level().getPlayerByUUID(ownerUUID);
            if (owner != null && distanceToSqr(owner) < 64.0D) {
                say(owner, CompanionDialogue.idle(getCharacterId(), random));
                idleCooldown = IDLE_COOLDOWN_TICKS;
            }
        }
    }

    // ----- saving -----

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CharacterId", getCharacterId());
        tag.putInt("Friendship", getFriendship());
        tag.putBoolean("Following", isFollowing());
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCharacterId(tag.getInt("CharacterId"));
        entityData.set(FRIENDSHIP, Math.max(0, Math.min(MAX_FRIENDSHIP, tag.getInt("Friendship"))));
        setFollowing(!tag.contains("Following") || tag.getBoolean("Following"));
        if (tag.hasUUID("Owner")) ownerUUID = tag.getUUID("Owner");
    }

    // ----- follow behaviour -----

    private static class FollowOwnerGoal extends Goal {
        private final CompanionEntity companion;
        private final double speed;
        private final float startDistance;
        private final float stopDistance;
        private final float teleportDistance;
        private Player owner;

        FollowOwnerGoal(CompanionEntity companion, double speed, float startDistance,
                        float stopDistance, float teleportDistance) {
            this.companion = companion;
            this.speed = speed;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;
            this.teleportDistance = teleportDistance;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!companion.isFollowing() || companion.ownerUUID == null) return false;
            owner = companion.level().getPlayerByUUID(companion.ownerUUID);
            if (owner == null || !owner.isAlive()) return false;

            // Owner went far away (another part of the world): appear next to them.
            if (companion.distanceToSqr(owner) > teleportDistance * teleportDistance) {
                companion.moveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), 0);
                companion.getNavigation().stop();
                return false;
            }
            return companion.distanceToSqr(owner) > startDistance * startDistance;
        }

        @Override
        public boolean canContinueToUse() {
            return companion.isFollowing() && owner != null && owner.isAlive()
                    && companion.distanceToSqr(owner) > stopDistance * stopDistance;
        }

        @Override
        public void tick() {
            if (owner == null) return;
            companion.getLookControl().setLookAt(owner, 10.0F, companion.getMaxHeadXRot());
            companion.getNavigation().moveTo(owner, speed);
        }

        @Override
        public void stop() {
            companion.getNavigation().stop();
            owner = null;
        }
    }
}
