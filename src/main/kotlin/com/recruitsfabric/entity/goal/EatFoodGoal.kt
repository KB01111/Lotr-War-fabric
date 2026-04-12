package com.recruitsfabric.entity.goal

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.RecruitBehaviorRules
import com.recruitsfabric.entity.RecruitInventory
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.item.ItemStack
import java.util.EnumSet

class EatFoodGoal(
    private val recruit: AbstractRecruitEntity
) : Goal() {

    private var eatCooldown = 0
    private var eatingTick = 0
    private var foodSlot = -1

    init {
        setFlags(EnumSet.of(Flag.MOVE))
    }

    override fun canUse(): Boolean {
        if (recruit.level().isClientSide) return false
        if (eatCooldown > 0) { eatCooldown--; return false }
        if (!RecruitBehaviorRules.shouldEat(recruit.hunger) || recruit.target != null) return false
        foodSlot = findFoodSlot()
        return foodSlot >= 0
    }

    override fun canContinueToUse(): Boolean {
        if (recruit.level().isClientSide) return false
        if (recruit.target != null) return false
        return eatingTick < 30 && foodSlot >= 0
    }

    override fun start() {
        eatingTick = 0
        recruit.navigation.stop()
    }

    override fun tick() {
        eatingTick++
        if (eatingTick >= 30) {
            consumeFood()
        }
    }

    override fun stop() {
        eatCooldown = 200 // ~10 s before trying again
        foodSlot = -1
        eatingTick = 0
    }

    private fun findFoodSlot(): Int {
        for (i in RecruitInventory.GENERAL_START..RecruitInventory.GENERAL_END) {
            val stack = recruit.inventory.getItem(i)
            if (!stack.isEmpty && isFoodItem(stack)) return i
        }
        return -1
    }

    private fun isFoodItem(stack: ItemStack): Boolean =
        stack.get(DataComponents.FOOD) != null

    private fun consumeFood() {
        if (foodSlot < 0) return
        val stack = recruit.inventory.getItem(foodSlot)
        val food = stack.get(DataComponents.FOOD) ?: return

        recruit.inventory.removeItem(foodSlot, 1)
        // Scale nutrition to hunger bar (0–200): nutrition * 10
        recruit.hunger = minOf(AbstractRecruitEntity.MAX_HUNGER, recruit.hunger + food.nutrition * 10)
        recruit.heal(food.nutrition.toFloat())
    }
}