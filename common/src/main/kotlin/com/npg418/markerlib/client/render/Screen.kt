package com.npg418.markerlib.client.render

import com.npg418.markerlib.config.ClientConfig
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.min

class Screen(val width: Float, val height: Float, private val margin: Float, extraBottomMargin: Float) {
    private val bottomMargin = margin + extraBottomMargin

    val centerX = width / 2f
    val centerY = height / 2f

    fun contains(x: Float, y: Float) = x in margin..(width - margin) && y in margin..(height - bottomMargin)

    fun place(point: Vec3): Placement {
        val (x, y, behind) = Camera.project(point, this)
        return if (behind || !contains(x, y)) {
            val dx = x - centerX
            var dy = y - centerY
            if (abs(dx) < EPS && abs(dy) < EPS) dy = -1f
            val angle = atan2(dy, dx)

            val roomX = (centerX - margin).coerceAtLeast(0f)
            val roomY = (centerY - if (dy > 0f) bottomMargin else margin).coerceAtLeast(0f)
            val k = min(fit(roomX, abs(dx)), fit(roomY, abs(dy)))
            Placement.AtEdge(centerX + dx * k, centerY + dy * k, angle)
        } else {
            Placement.OnScreen(x, y)
        }
    }

    private fun fit(room: Float, delta: Float) = if (delta < EPS) Float.POSITIVE_INFINITY else room / delta

    companion object {
        private const val EPS = 1e-6f

        fun of(g: GuiGraphics) = Screen(
            g.guiWidth().toFloat(),
            g.guiHeight().toFloat(),
            ClientConfig.edgeMargin,
            ClientConfig.extraBottomMargin,
        )
    }
}