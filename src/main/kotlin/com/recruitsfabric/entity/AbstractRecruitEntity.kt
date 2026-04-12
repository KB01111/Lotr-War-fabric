package com.recruitsfabric.entity

import com.recruitsfabric.init.ModSounds
import net.minecraft.core.component.DataComponents
import net.minecraft.core.UUIDUtil
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.DifficultyInstance
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.animal.equine.AbstractHorse
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.monster.RangedAttackMob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.world.phys.Vec3
import java.util.UUID
import kotlin.math.sqrt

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

    var defensiveMode: Boolean
        get() = entityData.get(DATA_DEFENSIVE_MODE)
        set(v) { entityData.set(DATA_DEFENSIVE_MODE, v) }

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

    private var rangedAttackCooldown = 0

    // ── Helpers ───────────────────────────────────────────────────────────────
    fun isOwned(): Boolean = ownerUUID != null

    fun getOwnerEntity(): Player? {
        val uuid = ownerUUID ?: return null
        return level().players().find { it.uuid == uuid }
    }

    fun isOwnedBy(player: Player): Boolean = player.uuid == ownerUUID

    open fun defaultDefensiveMode(): Boolean = false

    open fun defaultRangedMode(): Boolean = false

    open fun canUseShieldWall(): Boolean = false

    open fun canUseRangedCombat(): Boolean = false

    open fun prefersMountedCombat(): Boolean = false

    open fun supportsMountCommands(): Boolean = prefersMountedCombat()

    open fun supportsRangedCommands(): Boolean = canUseRangedCombat()

    open fun followSpeed(): Double = 1.05

    open fun rangedAttackInterval(): Int = 30

    open fun rangedAttackRange(): Double = 14.0

    protected open fun applyDefaultLoadout() {
        ensureSlotItem(RecruitInventory.SLOT_MAINHAND, ItemStack(Items.IRON_SWORD))
    }

    fun prepareForHire(player: Player) {
        ownerUUID = player.uuid
        aggroState = AggroState.NEUTRAL
        followState = FollowState.FOLLOW
        hunger = MAX_HUNGER
        clearHoldPos()
        target = null
        defensiveMode = defaultDefensiveMode() && canUseShieldWall()
        rangedMode = defaultRangedMode() && supportsRangedCommands()
        applyDefaultLoadout()
        health = maxHealth
        navigation.stop()
    }

    // ── Inventory ─────────────────────────────────────────────────────────────
    fun onInventoryChanged() {
        setItemSlot(EquipmentSlot.HEAD, inventory.getItem(RecruitInventory.SLOT_HEAD))
        setItemSlot(EquipmentSlot.CHEST, inventory.getItem(RecruitInventory.SLOT_CHEST))
        setItemSlot(EquipmentSlot.LEGS, inventory.getItem(RecruitInventory.SLOT_LEGS))
        setItemSlot(EquipmentSlot.FEET, inventory.getItem(RecruitInventory.SLOT_FEET))
        setItemSlot(EquipmentSlot.OFFHAND, inventory.getItem(RecruitInventory.SLOT_OFFHAND))
        setItemSlot(EquipmentSlot.MAINHAND, inventory.getItem(RecruitInventory.SLOT_MAINHAND))
    }

    override fun getHurtSound(damageSource: DamageSource): SoundEvent = ModSounds.RECRUIT_HURT

    override fun getDeathSound(): SoundEvent = ModSounds.RECRUIT_DEATH

    override fun getAmbientSound(): SoundEvent = ModSounds.RECRUIT_AMBIENT

    // ── Lifecycle ─────────────────────────────────────────────────────────────
    override fun registerGoals() {
        goalSelector.addGoal(0, FloatGoal(this))
        goalSelector.addGoal(6, WaterAvoidingRandomStrollGoal(this, 0.8))
        goalSelector.addGoal(7, LookAtPlayerGoal(this, Player::class.java, 8.0f))
        goalSelector.addGoal(8, RandomLookAroundGoal(this))
        targetSelector.addGoal(3, HurtByTargetGoal(this))
    }

    override fun finalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: EntitySpawnReason,
        spawnGroupData: SpawnGroupData?
    ): SpawnGroupData? {
        variant = random.nextInt(20)
        defensiveMode = defaultDefensiveMode() && canUseShieldWall()
        rangedMode = defaultRangedMode() && supportsRangedCommands()
        applyDefaultLoadout()
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData)
    }

    override fun aiStep() {
        super.aiStep()
        if (level().isClientSide) return

        if (rangedAttackCooldown > 0) {
            rangedAttackCooldown--
        }

        tickNeeds()
        tickTargetSelection()
        tickMountedBehavior()
        tickOwnerMovement()
        tickShieldBehavior()
        tickRangedCombat()
    }

    override fun mobInteract(player: Player, hand: InteractionHand): InteractionResult {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS
        if (level().isClientSide) return InteractionResult.SUCCESS

        val serverPlayer = player as? ServerPlayer
            ?: return super.mobInteract(player, hand)

        if (!isOwned()) return InteractionResult.PASS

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
        output.putInt("DefensiveMode", if (defensiveMode) 1 else 0)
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
        defensiveMode = input.getIntOr("DefensiveMode", if (defaultDefensiveMode()) 1 else 0) != 0 && canUseShieldWall()
        rangedMode = input.getIntOr("RangedMode", if (defaultRangedMode()) 1 else 0) != 0 && supportsRangedCommands()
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
        builder.define(DATA_DEFENSIVE_MODE, false)
        builder.define(DATA_RANGED_MODE, false)
        builder.define(DATA_HOLD_X, 0)
        builder.define(DATA_HOLD_Y, Int.MIN_VALUE)  // sentinel = unset
        builder.define(DATA_HOLD_Z, 0)
    }

    private fun tickNeeds() {
        if (tickCount % 80 == 0 && hunger > 0) {
            hunger -= 1
        }
        if (tickCount % 40 == 0 && health < maxHealth && hunger > 10) {
            heal(1.0f)
        }
        if (tickCount % 60 != 0) return
        if (health >= maxHealth && hunger >= MAX_HUNGER / 2) return

        val slot = (RecruitInventory.GENERAL_START..RecruitInventory.GENERAL_END).firstOrNull { index ->
            inventory.getItem(index).has(DataComponents.FOOD)
        } ?: return

        val stack = inventory.getItem(slot)
        stack.shrink(1)
        if (stack.isEmpty) {
            inventory.setItem(slot, ItemStack.EMPTY)
        } else {
            inventory.setItem(slot, stack)
        }
        hunger = (hunger + 40).coerceAtMost(MAX_HUNGER)
        heal(3.0f)
    }

    private fun tickTargetSelection() {
        val currentTarget = target
        val maxRange = if (aggroState == AggroState.RAID) 28.0 else getAttributeValue(Attributes.FOLLOW_RANGE).coerceAtLeast(16.0)
        if (currentTarget != null && (!currentTarget.isAlive || distanceToSqr(currentTarget) > maxRange * maxRange * 2.0)) {
            target = null
        }
        if (tickCount % 20 != 0) return
        val newTarget = chooseTarget()
        if (newTarget != null || aggroState == AggroState.PASSIVE) {
            target = newTarget
        }
    }

    private fun tickOwnerMovement() {
        val currentTarget = target
        if (currentTarget != null && currentTarget.isAlive) {
            if (shouldReturnToHoldBoundary(currentTarget)) {
                moveBackToHoldArea()
                return
            }
            val distanceSq = distanceToSqr(currentTarget)
            if (!canUseRangedCombat() || !rangedMode || distanceSq < 16.0) {
                navigation.moveTo(currentTarget, followSpeed() + 0.15)
            } else if (distanceSq > rangedAttackRange() * rangedAttackRange()) {
                navigation.moveTo(currentTarget, followSpeed())
            } else {
                navigation.stop()
            }
            return
        }

        when (followState) {
            FollowState.FOLLOW -> {
                val owner = getOwnerEntity() ?: return
                val distanceSq = distanceToSqr(owner)
                when {
                    distanceSq > 20.0 * 20.0 -> teleportNear(owner)
                    distanceSq > 5.0 * 5.0 -> navigation.moveTo(owner, followSpeed())
                    else -> navigation.stop()
                }
            }
            FollowState.HOLD_POSITION -> holdCurrentPosition(strict = true)
            FollowState.BACK_TO_POS -> holdCurrentPosition(strict = false)
            FollowState.WANDER -> { /* random stroll goal handles this */ }
        }
    }

    private fun shouldReturnToHoldBoundary(currentTarget: LivingEntity): Boolean {
        val maxDistanceSq = when (followState) {
            FollowState.HOLD_POSITION -> HOLD_POSITION_TETHER_SQ
            FollowState.BACK_TO_POS -> BACK_TO_POS_TETHER_SQ
            else -> return false
        }
        if (!hasHoldPos) return false

        val recruitDistanceSq = distanceToHoldPosition()
        val targetDistanceSq = distanceSqToHoldPosition(currentTarget.x, currentTarget.y, currentTarget.z)
        return recruitDistanceSq > maxDistanceSq || targetDistanceSq > maxDistanceSq
    }

    private fun moveBackToHoldArea() {
        if (!hasHoldPos) return
        if (distanceToHoldPosition() > 4.0) {
            navigation.moveTo(holdPosX + 0.5, holdPosY.toDouble(), holdPosZ + 0.5, followSpeed())
        } else {
            navigation.stop()
        }
    }

    private fun tickMountedBehavior() {
        if (!prefersMountedCombat() || tickCount % 20 != 0) return
        if (isPassenger) {
            if (followState == FollowState.HOLD_POSITION && target == null) {
                stopRiding()
            }
            return
        }

        val owner = getOwnerEntity()
        val shouldMount = target != null || (owner != null && distanceToSqr(owner) > 9.0 * 9.0)
        if (!shouldMount) return

        val horse = level().getEntitiesOfClass(AbstractHorse::class.java, boundingBox.inflate(6.0)) {
            it.isAlive && it.passengers.isEmpty() && it.isTamed
        }.minByOrNull { distanceToSqr(it) } ?: return

        startRiding(horse)
    }

    private fun tickShieldBehavior() {
        if (!canUseShieldWall() || !defensiveMode || !getItemBySlot(EquipmentSlot.OFFHAND).`is`(Items.SHIELD)) {
            if (isUsingItem) stopUsingItem()
            return
        }

        val currentTarget = target
        if (currentTarget != null && currentTarget.isAlive && distanceToSqr(currentTarget) <= 25.0) {
            if (!isUsingItem) startUsingItem(InteractionHand.OFF_HAND)
        } else if (isUsingItem) {
            stopUsingItem()
        }
    }

    private fun tickRangedCombat() {
        if (!canUseRangedCombat() || !rangedMode || rangedAttackCooldown > 0) return

        val currentTarget = target ?: return
        if (!currentTarget.isAlive) return
        val range = rangedAttackRange()
        val distanceSq = distanceToSqr(currentTarget)
        if (distanceSq > range * range || !hasLineOfSight(currentTarget)) return

        navigation.stop()
        lookControl.setLookAt(currentTarget, 30.0f, 30.0f)
        (this as? RangedAttackMob)?.performRangedAttack(currentTarget, (sqrt(distanceSq) / range).toFloat())
        rangedAttackCooldown = rangedAttackInterval()
    }

    private fun chooseTarget(): LivingEntity? {
        val owner = getOwnerEntity()
        val retaliation = retaliationTarget(owner)
        return when (aggroState) {
            AggroState.PASSIVE -> retaliation
            AggroState.NEUTRAL -> retaliation ?: hostileTarget(owner, aggressive = false)
            AggroState.AGGRESSIVE -> retaliation ?: hostileTarget(owner, aggressive = true)
            AggroState.RAID -> retaliation ?: hostileTarget(owner, aggressive = true, raidRange = true)
        }
    }

    private fun retaliationTarget(owner: Player?): LivingEntity? =
        listOfNotNull(lastHurtByMob, owner?.lastHurtByMob)
            .firstOrNull { isTargetCandidate(it, owner, aggressive = true) }

    private fun hostileTarget(owner: Player?, aggressive: Boolean, raidRange: Boolean = false): LivingEntity? {
        val range = if (raidRange) 28.0 else getAttributeValue(Attributes.FOLLOW_RANGE).coerceAtLeast(16.0)
        return level().getEntitiesOfClass(LivingEntity::class.java, boundingBox.inflate(range)) { candidate ->
            isTargetCandidate(candidate, owner, aggressive)
        }.minByOrNull { distanceToSqr(it) }
    }

    private fun isTargetCandidate(candidate: LivingEntity?, owner: Player?, aggressive: Boolean): Boolean {
        if (candidate == null || !candidate.isAlive || candidate == this) return false
        if (isExcludedPlayer(candidate, owner)) return false
        if (candidate is AbstractRecruitEntity && candidate.ownerUUID == ownerUUID) return false
        if (candidate is VillagerNobleEntity) return false

        val mobThreat = candidate is Mob && (candidate.target == this || (owner != null && candidate.target == owner))
        return if (aggressive) {
            candidate is Enemy || mobThreat
        } else {
            mobThreat || candidate == lastHurtByMob || candidate == owner?.lastHurtByMob
        }
    }

    private fun isExcludedPlayer(candidate: LivingEntity, owner: Player?): Boolean {
        return candidate is Player && (candidate == owner || candidate.isCreative || candidate.isSpectator)
    }

    private fun holdCurrentPosition(strict: Boolean) {
        if (!hasHoldPos) {
            holdPosX = blockX
            holdPosY = blockY
            holdPosZ = blockZ
        }
        val distanceSq = distanceToHoldPosition()
        if (distanceSq > 4.0) {
            navigation.moveTo(holdPosX + 0.5, holdPosY.toDouble(), holdPosZ + 0.5, followSpeed())
        } else if (strict) {
            navigation.stop()
        }
    }

    private fun distanceToHoldPosition(): Double {
        return distanceSqToHoldPosition(x, y, z)
    }

    private fun distanceSqToHoldPosition(xPos: Double, yPos: Double, zPos: Double): Double {
        val dx = holdPosX + 0.5 - xPos
        val dy = holdPosY.toDouble() - yPos
        val dz = holdPosZ + 0.5 - zPos
        return dx * dx + dy * dy + dz * dz
    }

    private fun teleportNear(owner: Player) {
        snapTo(owner.x + random.nextDouble() * 2.0 - 1.0, owner.y, owner.z + random.nextDouble() * 2.0 - 1.0, yRot, xRot)
        navigation.stop()
    }

    protected fun ensureSlotItem(slot: Int, stack: ItemStack) {
        if (inventory.getItem(slot).isEmpty) {
            inventory.setItem(slot, stack)
        }
    }

    companion object {
        const val MAX_HUNGER = 200

        /** Maximum squared distance (in blocks) from hold position before HOLD_POSITION recruits return to post. */
        private const val HOLD_POSITION_TETHER_SQ = 8.0 * 8.0

        /** Maximum squared distance (in blocks) from hold position before BACK_TO_POS recruits return to post. */
        private const val BACK_TO_POS_TETHER_SQ = 12.0 * 12.0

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
        val DATA_DEFENSIVE_MODE: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AbstractRecruitEntity::class.java, EntityDataSerializers.BOOLEAN)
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