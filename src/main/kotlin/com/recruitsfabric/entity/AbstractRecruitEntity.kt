package com.recruitsfabric.entity

import com.recruitsfabric.entity.goal.AggroTargetMonsterGoal
import com.recruitsfabric.entity.goal.AggroTargetPlayerGoal
import com.recruitsfabric.entity.goal.EatFoodGoal
import com.recruitsfabric.entity.goal.FollowOwnerGoal
import com.recruitsfabric.entity.goal.HoldPositionGoal
import com.recruitsfabric.entity.goal.NavigateToPositionGoal
import com.recruitsfabric.init.ModSounds
import net.minecraft.core.UUIDUtil
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.world.phys.Vec3
import net.minecraft.sounds.SoundEvent
import java.util.UUID

abstract class AbstractRecruitEntity(
    type: EntityType<out AbstractRecruitEntity>,
    level: Level
) : PathfinderMob(type, level) {

    val inventory = RecruitInventory(this)

    // ── Synched data accessors ────────────────────────────────────────────────
    var aggroState: AggroState
        get() = AggroState.fromId(entityData.get(DATA_AGGRO_STATE))
        set(v) { entityData.set(DATA_AGGRO_STATE, v.id) }

    var followState: FollowState
        get() = FollowState.fromId(entityData.get(DATA_FOLLOW_STATE))
        set(v) { entityData.set(DATA_FOLLOW_STATE, v.id) }

    /** Empty string means no owner. */
    var ownerUUID: UUID?
        get() {
            val s = entityData.get(DATA_OWNER_UUID)
            return if (s.isEmpty()) null else runCatching { UUID.fromString(s) }.getOrNull()
        }
        set(v) { entityData.set(DATA_OWNER_UUID, v?.toString() ?: "") }

    var variant: Int
        get() = entityData.get(DATA_VARIANT)
        set(v) { entityData.set(DATA_VARIANT, v) }

    var hunger: Int
        get() = entityData.get(DATA_HUNGER)
        set(v) { entityData.set(DATA_HUNGER, v.coerceIn(0, MAX_HUNGER)) }

    var shieldMode: Boolean
        get() = entityData.get(DATA_SHIELD_MODE)
        set(v) { entityData.set(DATA_SHIELD_MODE, v) }

    var listen: Boolean
        get() = entityData.get(DATA_LISTEN)
        set(v) { entityData.set(DATA_LISTEN, v) }

    var groupId: Int
        get() = entityData.get(DATA_GROUP_ID)
        set(v) { entityData.set(DATA_GROUP_ID, v) }

    var rangedMode: Boolean
        get() = entityData.get(DATA_RANGED_MODE)
        set(v) { entityData.set(DATA_RANGED_MODE, v) }

    /** Y = Int.MIN_VALUE signals "unset". */
    var holdPosX: Int
        get() = entityData.get(DATA_HOLD_X)
        set(v) { entityData.set(DATA_HOLD_X, v) }
    var holdPosY: Int
        get() = entityData.get(DATA_HOLD_Y)
        set(v) { entityData.set(DATA_HOLD_Y, v) }
    var holdPosZ: Int
        get() = entityData.get(DATA_HOLD_Z)
        set(v) { entityData.set(DATA_HOLD_Z, v) }

    val hasHoldPos: Boolean get() = holdPosY != Int.MIN_VALUE
    val holdVec: Vec3? get() = if (hasHoldPos) Vec3(holdPosX + 0.5, holdPosY.toDouble(), holdPosZ + 0.5) else null
    fun clearHoldPos() { holdPosY = Int.MIN_VALUE }

    // ── Helpers ───────────────────────────────────────────────────────────────
    fun isOwned(): Boolean = ownerUUID != null

    fun getOwnerEntity(): Player? {
        val uuid = ownerUUID ?: return null
        return level().players().find { it.uuid == uuid }
    }

    fun isOwnedBy(player: Player): Boolean = player.uuid == ownerUUID

    open fun supportsMountCommands(): Boolean = false

    open fun supportsRangedCommands(): Boolean = false

    // ── Inventory ─────────────────────────────────────────────────────────────
    fun onInventoryChanged() {
        setItemSlot(EquipmentSlot.HEAD, inventory.getItem(RecruitInventory.SLOT_HEAD))
        setItemSlot(EquipmentSlot.CHEST, inventory.getItem(RecruitInventory.SLOT_CHEST))
        setItemSlot(EquipmentSlot.LEGS, inventory.getItem(RecruitInventory.SLOT_LEGS))
        setItemSlot(EquipmentSlot.FEET, inventory.getItem(RecruitInventory.SLOT_FEET))
        setItemSlot(EquipmentSlot.OFFHAND, inventory.getItem(RecruitInventory.SLOT_OFFHAND))
        setItemSlot(EquipmentSlot.MAINHAND, inventory.getItem(RecruitInventory.SLOT_MAINHAND))
    }

    // ── Sound overrides ───────────────────────────────────────────────────────
    override fun getHurtSound(damageSource: DamageSource): SoundEvent = ModSounds.RECRUIT_HURT
    override fun getDeathSound(): SoundEvent = ModSounds.RECRUIT_DEATH
    override fun getAmbientSound(): SoundEvent = ModSounds.RECRUIT_AMBIENT

    // ── Lifecycle ─────────────────────────────────────────────────────────────
    override fun registerGoals() {
        goalSelector.addGoal(0, FloatGoal(this))
        goalSelector.addGoal(1, EatFoodGoal(this))
        // Priority 2: reserved for subclass attack goals
        goalSelector.addGoal(3, NavigateToPositionGoal(this))
        goalSelector.addGoal(4, FollowOwnerGoal(this))
        goalSelector.addGoal(5, HoldPositionGoal(this))
        goalSelector.addGoal(6, WaterAvoidingRandomStrollGoal(this, 0.8))
        goalSelector.addGoal(7, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(8, RandomLookAroundGoal(this))
        targetSelector.addGoal(1, AggroTargetPlayerGoal(this))
        targetSelector.addGoal(2, AggroTargetMonsterGoal(this))
        targetSelector.addGoal(3, HurtByTargetGoal(this))
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: EntitySpawnReason,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        variant = random.nextInt(20)
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS
        if (level().isClientSide) return InteractionResult.SUCCESS

        val serverPlayer = player as? net.minecraft.server.level.ServerPlayer
            ?: return super.mobInteract(player, hand)

        if (!isOwned()) {
            // Claim ownership
            ownerUUID = player.uuid
            followState = FollowState.FOLLOW
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("${name.string} is now following you!"))
            return InteractionResult.SUCCESS
        }

        if (!isOwnedBy(player)) return InteractionResult.PASS  // belongs to someone else

        if (player.isShiftKeyDown) {
            // Shift+right-click → open command screen
            com.recruitsfabric.network.ModPayloads.sendOpenCommandScreen(serverPlayer, this)
        } else {
            // Right-click → open inventory
            serverPlayer.openMenu(object : net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider<Int> {
                override fun getScreenOpeningData(p: net.minecraft.server.level.ServerPlayer): Int = this@AbstractRecruitEntity.id
                override fun getDisplayName() = name
                override fun createMenu(syncId: Int, inv: net.minecraft.world.entity.player.Inventory, p: Player) =
                    com.recruitsfabric.inventory.RecruitInventoryMenu(syncId, inv, this@AbstractRecruitEntity.id, inventory)
            })
        }
        return InteractionResult.SUCCESS
    }

    // ── Save/Load (MC 26.x uses ValueOutput/ValueInput) ──────────────────────
    override fun addAdditionalSaveData(output: ValueOutput) {
        super.addAdditionalSaveData(output)
        ownerUUID?.let { output.store("Owner", UUIDUtil.CODEC, it) }
        output.putInt("AggroState", aggroState.id)
        output.putInt("FollowState", followState.id)
        output.putInt("Variant", variant)
        output.putInt("Hunger", hunger)
        output.putInt("ShieldMode", if (shieldMode) 1 else 0)
        output.putInt("Listen", if (listen) 1 else 0)
        output.putInt("GroupId", groupId)
        output.putInt("RangedMode", if (rangedMode) 1 else 0)
        if (hasHoldPos) {
            output.putInt("HoldX", holdPosX)
            output.putInt("HoldY", holdPosY)
            output.putInt("HoldZ", holdPosZ)
        }
        inventory.storeAsItemList(output.list("Inventory", ItemStack.CODEC))
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        super.readAdditionalSaveData(input)
        ownerUUID = input.read("Owner", UUIDUtil.CODEC).orElse(null)
        aggroState = AggroState.fromId(input.getIntOr("AggroState", AggroState.NEUTRAL.id))
        followState = FollowState.fromId(input.getIntOr("FollowState", FollowState.FOLLOW.id))
        variant = input.getIntOr("Variant", 0)
        hunger = input.getIntOr("Hunger", MAX_HUNGER)
        shieldMode = input.getIntOr("ShieldMode", 0) != 0
        listen = input.getIntOr("Listen", 1) != 0
        groupId = input.getIntOr("GroupId", 0)
        val storedRangedMode = input.getIntOr("RangedMode", if (supportsRangedCommands()) 1 else 0)
        rangedMode = (storedRangedMode != 0) && supportsRangedCommands()
        val holdY = input.getIntOr("HoldY", Int.MIN_VALUE)
        if (holdY != Int.MIN_VALUE) {
            holdPosX = input.getIntOr("HoldX", 0)
            holdPosY = holdY
            holdPosZ = input.getIntOr("HoldZ", 0)
        }
        inventory.fromItemList(input.listOrEmpty("Inventory", ItemStack.CODEC))
    }

    // ── Synched data definitions ───────────────────────────────────────────────
    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(DATA_AGGRO_STATE, AggroState.NEUTRAL.id)
        builder.define(DATA_FOLLOW_STATE, FollowState.FOLLOW.id)
        builder.define(DATA_OWNER_UUID, "")         // empty = no owner
        builder.define(DATA_VARIANT, 0)
        builder.define(DATA_HUNGER, MAX_HUNGER)
        builder.define(DATA_SHIELD_MODE, false)
        builder.define(DATA_LISTEN, true)
        builder.define(DATA_GROUP_ID, 0)
        builder.define(DATA_RANGED_MODE, false)
        builder.define(DATA_HOLD_X, 0)
        builder.define(DATA_HOLD_Y, Int.MIN_VALUE)  // sentinel = unset
        builder.define(DATA_HOLD_Z, 0)
    }

    companion object {
        const val MAX_HUNGER = 200

        val DATA_AGGRO_STATE: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_FOLLOW_STATE: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_OWNER_UUID: EntityDataAccessor<String> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.STRING)
        val DATA_VARIANT: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_HUNGER: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_SHIELD_MODE: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.BOOLEAN)
        val DATA_LISTEN: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.BOOLEAN)
        val DATA_GROUP_ID: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_RANGED_MODE: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.BOOLEAN)
        val DATA_HOLD_X: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_HOLD_Y: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
        val DATA_HOLD_Z: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.INT)
    }
}