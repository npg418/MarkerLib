package com.npg418.markerlib.client.render

import com.npg418.markerlib.client.LabelTokens
import com.npg418.markerlib.common.MarkerAppearance
import com.npg418.markerlib.common.MarkerIcon
import com.npg418.markerlib.common.MarkerLabel
import com.npg418.markerlib.config.ClientConfig
import com.npg418.markerlib.utils.pose
import com.npg418.markerlib.utils.withStack
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.phys.Vec3
import java.util.*

sealed interface Placement {
    val x: Float
    val y: Float

    class OnScreen(override val x: Float, override val y: Float) : Placement
    class AtEdge(override val x: Float, override val y: Float, val angle: Float) : Placement
}

class Mark(
    val icon: MarkerIcon,
    val appearance: MarkerAppearance,
    val label: MarkerLabel,
    val position: Vec3,
    val distance: Double,
    val uuid: UUID?,
    val placement: Placement,
) {
    val isOnScreen = placement is Placement.OnScreen
    val distanceScale by lazy {
        with(ClientConfig.DistanceScale) {
            val base = (refDistance / distance.coerceAtLeast(0.1)).toFloat().coerceIn(minScale, maxScale)
            base * Camera.zoom.coerceIn(1f, maxZoomScale)
        }
    }
    val topText: String? by lazy {
        label.top?.let { LabelTokens.expand(it, this) }
    }
    val bottomText: String? by lazy {
        label.bottom?.let { LabelTokens.expand(it, this) }
    }

    companion object {
        val DRAW_ORDER = Comparator<Mark> { a, b ->
            when {
                a.isOnScreen != b.isOnScreen -> if (a.isOnScreen) 1 else -1
                else -> b.distance.compareTo(a.distance)
            }
        }

        const val TEXT_GAP = 2f
    }
}

fun GuiGraphics.drawMark(mark: Mark, font: Font) = with(mark) {
    val alignment = when (placement) {
        is Placement.OnScreen -> HorizontalAlignment.BOTTOM
        is Placement.AtEdge -> HorizontalAlignment.MIDDLE
    }
    pose.withStack {
        pose.translate(placement.x, placement.y, 0f)
        if (placement is Placement.OnScreen) {
            pose.scale(distanceScale, distanceScale, 1f)
        }
        drawMarkStack(alignment, appearance.color) {
            topText?.let {
                text(font, it)
                gap(Mark.TEXT_GAP)
            }
            when (placement) {
                is Placement.OnScreen -> if (icon.texture == MarkerIcon.PLAYER_FACE) {
                    face(icon.scale, uuid)
                } else {
                    icon(icon.scale, icon.texture)
                }

                is Placement.AtEdge -> if (icon.arrow == MarkerIcon.PLAYER_FACE) {
                    face(icon.scale, uuid)
                } else {
                    arrow(icon.scale, placement.angle, icon.arrow!!)
                }
            }
            bottomText?.let {
                gap(Mark.TEXT_GAP)
                text(font, it)
            }
        }
    }
}