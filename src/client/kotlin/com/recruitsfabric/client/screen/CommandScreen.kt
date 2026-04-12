package com.recruitsfabric.client.screen

import com.recruitsfabric.entity.AggroState
import com.recruitsfabric.entity.FollowState
import com.recruitsfabric.network.CommandAction
import com.recruitsfabric.client.ClientNetworking
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

/**
 * Command screen for issuing orders to a specific recruit (or all owned recruits via entityId = -1).
 *
 * Opened on the client via a S2C [OpenCommandScreenPayload].
 * Buttons send [RecruitCommandPayload] packets to the server.
 */
class CommandScreen(
    private val entityId: Int,
    private var currentAggro: AggroState,
    private var currentFollow: FollowState,
    private var shieldEnabled: Boolean,
    private var rangedEnabled: Boolean
) : Screen(Component.translatable(if (entityId == -1) "screen.recruitsfabric.command_all" else "screen.recruitsfabric.command")) {

    private val buttonW = 90
    private val buttonH = 20
    private val padding = 4

    override fun init() {
        val cx = width / 2
        val topY = height / 2 - 70

        // ── Movement row ─────────────────────────────────────────────────────
        addRenderableWidget(btn("recruitsfabric.command.follow") {
            sendFollow(FollowState.FOLLOW)
        }.bounds(cx - buttonW - padding / 2, topY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.command.hold") {
            sendHoldPosition()
        }.bounds(cx + padding / 2, topY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.command.move_here") {
            sendMoveHere()
        }.bounds(cx - buttonW - padding / 2, topY + buttonH + padding, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.command.wander") {
            sendFollow(FollowState.WANDER)
        }.bounds(cx + padding / 2, topY + buttonH + padding, buttonW, buttonH).build())

        // ── Combat row ───────────────────────────────────────────────────────
        val aggroY = topY + (buttonH + padding) * 2 + padding * 2

        addRenderableWidget(btn("recruitsfabric.aggro.passive") {
            sendAggro(AggroState.PASSIVE)
        }.bounds(cx - buttonW * 2 - padding, aggroY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.aggro.neutral") {
            sendAggro(AggroState.NEUTRAL)
        }.bounds(cx - buttonW - padding / 2, aggroY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.aggro.aggressive") {
            sendAggro(AggroState.AGGRESSIVE)
        }.bounds(cx + padding / 2, aggroY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.aggro.raid") {
            sendAggro(AggroState.RAID)
        }.bounds(cx + buttonW + padding, aggroY, buttonW, buttonH).build())

        // ── Utility row ──────────────────────────────────────────────────────
        val utilY = aggroY + (buttonH + padding) * 2

        val shieldButton = btn(toggleKey("recruitsfabric.command.shield", shieldEnabled)) {
            shieldEnabled = !shieldEnabled
            ClientNetworking.sendCommand(entityId, CommandAction.SET_SHIELD, if (shieldEnabled) 1 else 0)
            rebuildWidgets()
        }.bounds(cx - buttonW * 2 - padding, utilY, buttonW, buttonH).build()
        addRenderableWidget(shieldButton)

        val rangedButton = btn(toggleKey("recruitsfabric.command.ranged", rangedEnabled)) {
            rangedEnabled = !rangedEnabled
            ClientNetworking.sendCommand(entityId, CommandAction.SET_RANGED, if (rangedEnabled) 1 else 0)
            rebuildWidgets()
        }.bounds(cx - buttonW - padding / 2, utilY, buttonW, buttonH).build()
        addRenderableWidget(rangedButton)

        addRenderableWidget(btn("recruitsfabric.command.mount") {
            ClientNetworking.sendCommand(entityId, CommandAction.MOUNT, 1)
        }.bounds(cx + padding / 2, utilY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.command.dismount") {
            ClientNetworking.sendCommand(entityId, CommandAction.DISMOUNT, 0)
        }.bounds(cx + buttonW + padding, utilY, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.command.clear_target") {
            ClientNetworking.sendCommand(entityId, CommandAction.CLEAR_TARGET, 0)
        }.bounds(cx - buttonW - padding / 2, utilY + buttonH + padding, buttonW, buttonH).build())

        addRenderableWidget(btn("recruitsfabric.command.disband") {
            ClientNetworking.sendCommand(entityId, CommandAction.DISBAND, 0)
            onClose()
        }.bounds(cx + padding / 2, utilY + buttonH + padding, buttonW, buttonH).build())

        // ── Close ────────────────────────────────────────────────────────────
        addRenderableWidget(
            btn("gui.done") { onClose() }
                .bounds(cx - 50, utilY + (buttonH + padding) * 2 + padding, 100, buttonH).build()
        )
    }

    override fun extractRenderState(ctx: net.minecraft.client.gui.GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        // Dark panel background
        val panelW = buttonW * 4 + padding * 5 + 20
        val panelH = 228
        val panelX = width / 2 - panelW / 2
        val panelY = height / 2 - 96
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xC0101010.toInt())

        // Title
        ctx.centeredText(font, title, width / 2, panelY + 8, 0xFFFFAA)

        // Section labels
        ctx.text(font, Component.translatable("recruitsfabric.section.movement"), panelX + 8, panelY + 28, 0xAAAAAA)
        ctx.text(font, Component.translatable("recruitsfabric.section.combat"), panelX + 8, panelY + 88, 0xAAAAAA)
        ctx.text(font, Component.translatable("recruitsfabric.section.utility"), panelX + 8, panelY + 148, 0xAAAAAA)

        // Current state indicators
        ctx.text(font, Component.literal("▶ ${currentAggro.name}"), panelX + 8, panelY + 194, 0x55FF55)
        ctx.text(font, Component.literal("▶ ${currentFollow.name}"), panelX + 8, panelY + 206, 0x55AAFF)

        super.extractRenderState(ctx, mouseX, mouseY, delta)
    }

    private fun sendFollow(state: FollowState) {
        currentFollow = state
        ClientNetworking.sendCommand(entityId, CommandAction.SET_FOLLOW, state.id)
    }

    private fun sendAggro(state: AggroState) {
        currentAggro = state
        ClientNetworking.sendCommand(entityId, CommandAction.SET_AGGRO, state.id)
    }

    private fun sendHoldPosition() {
        currentFollow = FollowState.HOLD_POSITION
        ClientNetworking.sendCommand(entityId, CommandAction.SET_HOLD_POS, 0)
    }

    private fun sendMoveHere() {
        val player = minecraft?.player ?: return
        currentFollow = FollowState.BACK_TO_POS
        ClientNetworking.sendCommand(
            entityId,
            CommandAction.SET_MOVE_POS,
            0,
            player.blockX,
            player.blockY,
            player.blockZ
        )
    }

    private fun toggleKey(baseKey: String, enabled: Boolean): String =
        if (enabled) "$baseKey.on" else "$baseKey.off"

    private fun btn(key: String, action: () -> Unit): Button.Builder =
        Button.builder(Component.translatable(key)) { action() }

    override fun isPauseScreen() = false
}