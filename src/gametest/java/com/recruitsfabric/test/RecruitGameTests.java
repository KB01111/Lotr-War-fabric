package com.recruitsfabric.test;

import com.recruitsfabric.entity.AbstractRecruitEntity;
import com.recruitsfabric.entity.AggroState;
import com.recruitsfabric.entity.FollowState;
import com.recruitsfabric.init.ModBlocks;
import com.recruitsfabric.init.ModEntityTypes;
import com.recruitsfabric.network.CommandAction;
import com.recruitsfabric.network.ModPayloads;
import com.recruitsfabric.network.RecruitCommandPayload;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Game tests for the playable-core Recruits Fabric milestone.
 *
 * These run inside a real dedicated server tick. Keep them focused on ownership,
 * command execution, basic AI movement, and the noble/table recruitment loop.
 */
public class RecruitGameTests {

    @GameTest
    public void recruitSpawns(GameTestHelper helper) {
        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        if (recruit == null) {
            helper.fail("Recruit entity was null after spawn");
            return;
        }
        helper.succeed();
    }

    @GameTest
    public void shieldmanSpawns(GameTestHelper helper) {
        AbstractRecruitEntity shieldman = helper.spawn(ModEntityTypes.RECRUIT_SHIELDMAN, new BlockPos(1, 2, 1));
        if (shieldman == null) {
            helper.fail("Shieldman entity was null after spawn");
            return;
        }
        if (shieldman.getMaxHealth() <= 20.0f) {
            helper.fail("Shieldman should have more than 20 max health, got: " + shieldman.getMaxHealth());
            return;
        }
        helper.succeed();
    }

    @GameTest
    public void recruitHasCorrectDefaultState(GameTestHelper helper) {
        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        if (recruit == null) {
            helper.fail("Recruit entity was null");
            return;
        }
        if (recruit.isOwned()) {
            helper.fail("Newly spawned recruit should not be owned");
            return;
        }
        if (recruit.getAggroState() != AggroState.NEUTRAL) {
            helper.fail("Default aggro state should be NEUTRAL, got: " + recruit.getAggroState());
            return;
        }
        if (recruit.getFollowState() != FollowState.FOLLOW) {
            helper.fail("Default follow state should be FOLLOW, got: " + recruit.getFollowState());
            return;
        }
        helper.succeed();
    }

    @GameTest
    public void recruitStateChanges(GameTestHelper helper) {
        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        if (recruit == null) {
            helper.fail("Recruit entity was null");
            return;
        }

        recruit.setAggroState(AggroState.AGGRESSIVE);
        recruit.setFollowState(FollowState.HOLD_POSITION);

        if (recruit.getAggroState() != AggroState.AGGRESSIVE) {
            helper.fail("AggroState was not set to AGGRESSIVE");
            return;
        }
        if (recruit.getFollowState() != FollowState.HOLD_POSITION) {
            helper.fail("FollowState was not set to HOLD_POSITION");
            return;
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 120)
    public void nobleHiresRecruitFromNearbyTable(GameTestHelper helper) {
        buildFloor(helper, 0, 6, 0, 6, 1);
        helper.setBlock(new BlockPos(2, 2, 1), ModBlocks.RECRUIT_TABLE);
        var noble = helper.spawn(ModEntityTypes.VILLAGER_NOBLE, new BlockPos(2, 3, 2));
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 3.0, 3.5));
        player.snapTo(playerPos.x, playerPos.y, playerPos.z, 180.0f, 0.0f);
        player.getInventory().setItem(0, new ItemStack(Items.EMERALD, 12));

        int emeraldsBefore = countEmeralds(player);
        AbstractRecruitEntity recruit = noble.hireRecruit(player);

        helper.runAfterDelay(2, () -> {
            helper.assertTrue(recruit != null, "Noble should spawn a recruit when a valid table is nearby");
            helper.assertTrue(player.getUUID().equals(recruit.getOwnerUUID()), "Purchased recruit should belong to the buyer");
            helper.assertTrue(countEmeralds(player) < emeraldsBefore, "Emeralds should be deducted after hiring");
            helper.succeed();
        });
    }

    @GameTest
    public void groupAggroCommandOnlyAffectsOwnedRecruits(GameTestHelper helper) {
        buildFloor(helper, 0, 37, 0, 6, 1);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(3.5, 2.0, 3.5));
        player.snapTo(playerPos.x, playerPos.y, playerPos.z, 0.0f, 0.0f);

        AbstractRecruitEntity first = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        AbstractRecruitEntity second = helper.spawn(ModEntityTypes.BOWMAN, new BlockPos(2, 2, 1));
        AbstractRecruitEntity outsider = helper.spawn(ModEntityTypes.RECRUIT_SHIELDMAN, new BlockPos(3, 2, 1));
        AbstractRecruitEntity distantOwned = helper.spawn(ModEntityTypes.CROSSBOWMAN, new BlockPos(36, 2, 1));
        first.prepareForHire(player);
        second.prepareForHire(player);
        outsider.setOwnerUUID(UUID.randomUUID());
        distantOwned.prepareForHire(player);

        ModPayloads.INSTANCE.handleCommand(player, new RecruitCommandPayload(CommandAction.SET_AGGRO, -1, AggroState.AGGRESSIVE.getId(), 0, 0, 0));

        helper.assertTrue(first.getAggroState() == AggroState.AGGRESSIVE, "Owned recruit should receive group aggro command");
        helper.assertTrue(second.getAggroState() == AggroState.AGGRESSIVE, "Owned bowman should receive group aggro command");
        helper.assertTrue(outsider.getAggroState() == AggroState.NEUTRAL, "Unowned recruit must not receive someone else's group command");
        helper.assertTrue(distantOwned.getAggroState() == AggroState.NEUTRAL, "Owned recruits outside the command radius should be unaffected");
        helper.succeed();
    }

    @GameTest(maxTicks = 120)
    public void moveCommandPullsRecruitTowardHoldTarget(GameTestHelper helper) {
        buildFloor(helper, 0, 10, 0, 10, 1);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(1.5, 2.0, 1.5));
        player.snapTo(playerPos.x, playerPos.y, playerPos.z, 0.0f, 0.0f);

        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        recruit.prepareForHire(player);
        BlockPos absoluteMoveTarget = helper.absolutePos(new BlockPos(8, 2, 8));
        Vec3 absoluteMoveTargetCenter = Vec3.atBottomCenterOf(absoluteMoveTarget);
        double startingDistanceSq = recruit.distanceToSqr(absoluteMoveTargetCenter.x, absoluteMoveTargetCenter.y, absoluteMoveTargetCenter.z);

        ModPayloads.INSTANCE.handleCommand(
            player,
            new RecruitCommandPayload(
                CommandAction.SET_MOVE_POS,
                recruit.getId(),
                0,
                absoluteMoveTarget.getX(),
                absoluteMoveTarget.getY(),
                absoluteMoveTarget.getZ()
            )
        );

        helper.runAfterDelay(70, () -> {
            double distanceSq = recruit.distanceToSqr(
                absoluteMoveTargetCenter.x,
                absoluteMoveTargetCenter.y,
                absoluteMoveTargetCenter.z
            );
            helper.assertTrue(recruit.getFollowState() == FollowState.BACK_TO_POS, "Recruit should stay in move-to-position mode");
            helper.assertTrue(distanceSq < startingDistanceSq, "Recruit should move toward the commanded location");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 120)
    public void holdPositionKeepsRecruitNearAssignedPostWhileTargeting(GameTestHelper helper) {
        buildFloor(helper, 0, 20, 0, 6, 1);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        player.snapTo(playerPos.x, playerPos.y, playerPos.z, 0.0f, 0.0f);

        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(2, 2, 2));
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(14, 2, 2));
        recruit.prepareForHire(player);
        ModPayloads.INSTANCE.handleCommand(
            player,
            new RecruitCommandPayload(CommandAction.SET_HOLD_POS, recruit.getId(), 0, recruit.blockPosition().getX(), recruit.blockPosition().getY(), recruit.blockPosition().getZ())
        );
        recruit.setTarget(zombie);

        Vec3 holdCenter = Vec3.atBottomCenterOf(recruit.blockPosition());
        helper.runAfterDelay(60, () -> {
            double distanceSq = recruit.distanceToSqr(holdCenter.x, holdCenter.y, holdCenter.z);
            helper.assertTrue(distanceSq <= 64.0, "Recruit should stay near its hold point while it has a target");
            helper.succeed();
        });
    }

    @GameTest
    public void commandPayloadTogglesShieldAndRangedModes(GameTestHelper helper) {
        buildFloor(helper, 0, 6, 0, 6, 1);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        player.snapTo(playerPos.x, playerPos.y, playerPos.z, 0.0f, 0.0f);

        AbstractRecruitEntity shieldman = helper.spawn(ModEntityTypes.RECRUIT_SHIELDMAN, new BlockPos(1, 2, 1));
        AbstractRecruitEntity bowman = helper.spawn(ModEntityTypes.BOWMAN, new BlockPos(3, 2, 1));
        shieldman.prepareForHire(player);
        bowman.prepareForHire(player);

        // Enable modes first to ensure a state transition
        ModPayloads.INSTANCE.handleCommand(player, new RecruitCommandPayload(CommandAction.SET_SHIELD, shieldman.getId(), 0, 0, 0, 0));
        ModPayloads.INSTANCE.handleCommand(player, new RecruitCommandPayload(CommandAction.SET_RANGED, bowman.getId(), 0, 0, 0, 0));
        helper.assertTrue(shieldman.getDefensiveMode(), "Shield toggle should enable defensive stance");
        helper.assertTrue(bowman.getRangedMode(), "Ranged toggle should enable ranged combat");

        // Toggle again to disable
        ModPayloads.INSTANCE.handleCommand(player, new RecruitCommandPayload(CommandAction.SET_SHIELD, shieldman.getId(), 0, 0, 0, 0));
        ModPayloads.INSTANCE.handleCommand(player, new RecruitCommandPayload(CommandAction.SET_RANGED, bowman.getId(), 0, 0, 0, 0));

        helper.assertTrue(!shieldman.getDefensiveMode(), "Shield toggle should disable defensive stance");
        helper.assertTrue(!bowman.getRangedMode(), "Ranged toggle should disable ranged combat");
        helper.succeed();
    }

    @GameTest(maxTicks = 120)
    public void horsemanMountsNearbyHorseOnCommand(GameTestHelper helper) {
        buildFloor(helper, 0, 6, 0, 6, 1);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        player.snapTo(playerPos.x, playerPos.y, playerPos.z, 0.0f, 0.0f);

        AbstractRecruitEntity horseman = helper.spawn(ModEntityTypes.HORSEMAN, new BlockPos(2, 2, 2));
        Horse horse = helper.spawnWithNoFreeWill(EntityType.HORSE, new BlockPos(3, 2, 2));
        horseman.prepareForHire(player);

        ModPayloads.INSTANCE.handleCommand(player, new RecruitCommandPayload(CommandAction.MOUNT, horseman.getId(), 1, 0, 0, 0));

        helper.runAfterDelay(2, () -> {
            helper.assertTrue(horseman.isPassenger(), "Horseman should mount a nearby horse");
            helper.assertTrue(horse.hasPassenger(horseman), "Mounted horse should carry the horseman");
            helper.succeed();
        });
    }

    @GameTest
    public void allRecruitTypesSpawn(GameTestHelper helper) {
        helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        helper.spawn(ModEntityTypes.RECRUIT_SHIELDMAN, new BlockPos(3, 2, 1));
        helper.spawn(ModEntityTypes.BOWMAN, new BlockPos(5, 2, 1));
        helper.spawn(ModEntityTypes.CROSSBOWMAN, new BlockPos(7, 2, 1));
        helper.spawn(ModEntityTypes.HORSEMAN, new BlockPos(9, 2, 1));
        helper.spawn(ModEntityTypes.NOMAD, new BlockPos(11, 2, 1));
        helper.succeed();
    }

    private static int countEmeralds(ServerPlayer player) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(Items.EMERALD)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void buildFloor(GameTestHelper helper, int minX, int maxX, int minZ, int maxZ, int y) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
            }
        }
    }
}