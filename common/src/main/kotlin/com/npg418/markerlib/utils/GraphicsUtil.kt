package com.npg418.markerlib.utils

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.GuiGraphics

val GuiGraphics.pose: PoseStack get() = pose()

inline fun PoseStack.withStack(block: () -> Unit) {
    pushPose()
    try {
        block()
    } finally {
        popPose()
    }
}

fun GuiGraphics.setColor(color: Int) = setColor(
    (color ushr 24 and 0xFF) / 255f,
    (color ushr 16 and 0xFF) / 255f,
    (color ushr 8 and 0xFF) / 255f,
    (color and 0XFF) / 255f,
)

fun GuiGraphics.resetColor() = setColor(1f, 1f, 1f, 1f)