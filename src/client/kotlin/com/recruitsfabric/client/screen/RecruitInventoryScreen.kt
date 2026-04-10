package com.recruitsfabric.client.screen

import com.recruitsfabric.entity.AbstractRecruitEntity
import com.recruitsfabric.inventory.RecruitInventoryMenu
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Inventory

/**
 * Client-side screen for viewing and editing a recruit's equipment.
 *
 * The background renders a standard menu texture; slots are rendered automatically
 * by [AbstractContainerScreen.extractContents].
 */
class RecruitInventoryScreen(
    menu: RecruitInventoryMenu,
    playerInventory: Inventory,
    title: Component
) : AbstractContainerScreen<RecruitInventoryMenu>(menu, playerInventory, title) {

    private companion object {
        val BACKGROUND = Identifier.fromNamespaceAndPath("recruitsfabric", "textures/gui/recruit_inventory.png")
    }

    override fun init() {
        super.init()
        // Move title/inventory label positions for our layout
        titleLabelX = 8
        titleLabelY = -10
        inventoryLabelX = 8
        inventoryLabelY = 75
    }

    override fun extractRenderState(ctx: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        // Dark panel background fallback (texture will show in-game when asset exists)
        ctx.fill(leftPos, topPos - 16, leftPos + imageWidth, topPos + imageHeight, 0xC0202020.toInt())

        // Recruit entity info panel
        val recruit = Minecraft.getInstance().level?.getEntity(menu.entityId) as? AbstractRecruitEntity
        if (recruit != null) {
            val infoX = leftPos + 100
            val infoY = topPos + 8
            ctx.text(font, Component.literal("♥ ${recruit.health.toInt()}/${recruit.maxHealth.toInt()}"), infoX, infoY, 0xFF5555)
            ctx.text(font, Component.literal("🍖 ${recruit.hunger}/${AbstractRecruitEntity.MAX_HUNGER}"), infoX, infoY + 10, 0xFFAA00)
            ctx.text(font, Component.literal("State: ${recruit.aggroState.name}"), infoX, infoY + 20, 0xAAAAAA)
            ctx.text(font, Component.literal("Move: ${recruit.followState.name}"), infoX, infoY + 30, 0xAAAAAA)
        }

        super.extractRenderState(ctx, mouseX, mouseY, delta)
    }
}
