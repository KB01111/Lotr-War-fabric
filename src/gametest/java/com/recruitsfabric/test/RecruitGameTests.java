package com.recruitsfabric.test;

import com.recruitsfabric.entity.AggroState;
import com.recruitsfabric.entity.FollowState;
import com.recruitsfabric.init.ModEntityTypes;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import com.recruitsfabric.entity.AbstractRecruitEntity;

/**
 * Game tests for the Recruits Fabric mod.
 *
 * These run inside an actual Minecraft server tick to test entity behaviour.
 * Run with: ./gradlew runGameTest
 */
public class RecruitGameTests {

    /** Verify that a Recruit entity spawns successfully and exists in the world. */
    @GameTest
    public void recruitSpawns(GameTestHelper helper) {
        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        if (recruit == null) {
            helper.fail("Recruit entity was null after spawn");
            return;
        }
        helper.succeed();
    }

    /** Verify Shieldman entity spawns with correct default attributes. */
    @GameTest
    public void shieldmanSpawns(GameTestHelper helper) {
        AbstractRecruitEntity shieldman = helper.spawn(ModEntityTypes.RECRUIT_SHIELDMAN, new BlockPos(1, 2, 1));
        if (shieldman == null) {
            helper.fail("Shieldman entity was null after spawn");
            return;
        }
        // Shieldman has more health than basic recruit
        if (shieldman.getMaxHealth() <= 20.0f) {
            helper.fail("Shieldman should have more than 20 max health, got: " + shieldman.getMaxHealth());
            return;
        }
        helper.succeed();
    }

    /** Verify default states are correctly set on spawn. */
    @GameTest
    public void recruitHasCorrectDefaultState(GameTestHelper helper) {
        AbstractRecruitEntity recruit = helper.spawn(ModEntityTypes.RECRUIT, new BlockPos(1, 2, 1));
        if (recruit == null) {
            helper.fail("Recruit entity was null");
            return;
        }
        // Should spawn unowned
        if (recruit.isOwned()) {
            helper.fail("Newly spawned recruit should not be owned");
            return;
        }
        // Default aggro state should be NEUTRAL
        if (recruit.getAggroState() != AggroState.NEUTRAL) {
            helper.fail("Default aggro state should be NEUTRAL, got: " + recruit.getAggroState());
            return;
        }
        // Default follow state should be FOLLOW
        if (recruit.getFollowState() != FollowState.FOLLOW) {
            helper.fail("Default follow state should be FOLLOW, got: " + recruit.getFollowState());
            return;
        }
        helper.succeed();
    }

    /** Verify that aggro and follow state can be changed programmatically. */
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

    /** Verify Bowman entity spawns correctly. */
    @GameTest
    public void bowmanSpawns(GameTestHelper helper) {
        var bowman = helper.spawn(ModEntityTypes.BOWMAN, new BlockPos(1, 2, 1));
        if (bowman == null) {
            helper.fail("Bowman entity was null after spawn");
            return;
        }
        helper.succeed();
    }

    /** Verify all 6 core recruit types can spawn without crashing. */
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
}
