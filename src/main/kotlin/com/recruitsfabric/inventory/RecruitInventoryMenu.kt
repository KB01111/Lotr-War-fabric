package com.recruitsfabric.inventory

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.entity.RecruitInventory
import com.recruitsfabric.init.ModMenuTypes
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

/**
 * Server-side menu for a recruit's equipment and general inventory.
 *
 * Slot layout:
 *   0–3   : Head, Chest, Legs, Feet (armor)
 *   4      : Offhand (shield)
 *   5      : Mainhand (weapon)
 *   6–14   : General inventory (9 slots)
 *   15–50  : Player inventory (36 slots)
 */
class RecruitInventoryMenu(
    syncId: Int,
    val playerInventory: Inventory,
    val entityId: Int,
    recruitContainer: Container
) : AbstractContainerMenu(ModMenuTypes.RECRUIT_INVENTORY as MenuType<*>, syncId) {

    constructor(syncId: Int, playerInventory: Inventory, entityId: Int)
        : this(syncId, playerInventory, entityId, findRecruitContainer(playerInventory, entityId))

    init {
        // Recruit equipment slots (top row)
        for (i in 0 until RecruitInventory.SIZE) {
            addSlot(Slot(recruitContainer, i, getRecruitSlotX(i), getRecruitSlotY(i)))
        }

        // Player main inventory (3 rows × 9)
        for (row in 0..2) {
            for (col in 0..8) {
                addSlot(Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 104 + row * 18))
            }
        }
        // Player hotbar
        for (col in 0..8) {
            addSlot(Slot(playerInventory, col, 8 + col * 18, 162))
        }
    }

    override fun stillValid(player: Player): Boolean {
        val level = player.level()
        val recruit = level.getEntity(entityId) as? AbstractRecruitEntity ?: return false
        return !recruit.isRemoved && recruit.isOwnedBy(player) && recruit.distanceToSqr(player) <= 64.0
    }

    override fun quickMoveStack(player: Player, index: Int): ItemStack {
        var result = ItemStack.EMPTY
        val slot = slots.getOrNull(index) ?: return result
        if (!slot.hasItem()) return result

        val stack = slot.item
        result = stack.copy()

        val recruitSlots = RecruitInventory.SIZE  // 0..14
        val playerStart = recruitSlots             // 15..50

        if (index < recruitSlots) {
            // Recruit slot → player inventory
            if (!moveItemStackTo(stack, playerStart, slots.size, true)) return ItemStack.EMPTY
        } else {
            // Player inventory → recruit general slots first, then equipment
            if (!moveItemStackTo(stack, RecruitInventory.GENERAL_START, recruitSlots, false) &&
                !moveItemStackTo(stack, 0, RecruitInventory.GENERAL_START, false)
            ) return ItemStack.EMPTY
        }

        if (stack.isEmpty) slot.set(ItemStack.EMPTY) else slot.setChanged()
        return result
    }

    companion object {
        /** Fallback: if entity not found, return an empty dummy container. */
        private fun findRecruitContainer(inv: Inventory, entityId: Int): Container {
            val level = inv.player.level()
            val entity = level.getEntity(entityId) as? AbstractRecruitEntity
            return entity?.inventory ?: RecruitInventory(null as AbstractRecruitEntity? ?: return emptyContainer())
        }

        private fun emptyContainer(): Container = object : Container {
            private val items = Array(RecruitInventory.SIZE) { ItemStack.EMPTY }
            override fun getContainerSize() = RecruitInventory.SIZE
            override fun isEmpty() = true
            override fun getItem(slot: Int) = items[slot]
            override fun removeItem(slot: Int, amount: Int) = ItemStack.EMPTY
            override fun removeItemNoUpdate(slot: Int) = ItemStack.EMPTY
            override fun setItem(slot: Int, stack: ItemStack) {}
            override fun setChanged() {}
            override fun stillValid(player: Player) = false
            override fun clearContent() {}
        }

        // Slot positions in the GUI (relative to background texture origin)
        private fun getRecruitSlotX(slot: Int): Int = when {
            slot in 0..3 -> 8 + (slot % 2) * 18   // armor: 2 columns
            slot == RecruitInventory.SLOT_OFFHAND -> 62
            slot == RecruitInventory.SLOT_MAINHAND -> 80
            else -> 8 + ((slot - RecruitInventory.GENERAL_START) % 9) * 18  // general 9-wide
        }

        private fun getRecruitSlotY(slot: Int): Int = when {
            slot in 0..3 -> 8 + (slot / 2) * 18    // armor: 2 rows
            slot == RecruitInventory.SLOT_OFFHAND || slot == RecruitInventory.SLOT_MAINHAND -> 8
            else -> 44  // general inventory row
        }
    }
}
