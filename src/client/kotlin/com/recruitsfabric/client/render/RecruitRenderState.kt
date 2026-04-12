package com.recruitsfabric.client.render

import net.minecraft.client.renderer.entity.state.HumanoidRenderState

class RecruitRenderState : HumanoidRenderState() {
    var variant: Int = 0
    var aggroStateId: Int = 1
    var texturePath: String = "textures/entity/recruit/recruit.png"
}
