package com.npg418.markerlib.client.render

import com.npg418.markerlib.client.LiveEntities
import com.npg418.markerlib.client.forEachPoint
import com.npg418.markerlib.common.Marker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientLevel
import org.joml.Matrix4f

object MarkerRenderer {
    private val marks = mutableListOf<Mark>()

    fun captureMatrices(projection: Matrix4f, view: Matrix4f) = Camera.capture(projection, view)

    fun render(g: GuiGraphics, markers: Collection<Marker>, partialTicks: Float) {
        val mc = Minecraft.getInstance()
        if (mc.options.hideGui) return
        val level = mc.level ?: return
        val screen = Screen.of(g)

        marks.clear()
        collect(markers, partialTicks, level, screen)
        marks.sortWith(Mark.DRAW_ORDER)
        marks.forEach { g.drawMark(it, mc.font) }
    }

    private fun collect(markers: Collection<Marker>, partialTicks: Float, level: ClientLevel, screen: Screen) {
        LiveEntities.refresh(level)
        for ((_, target, icon, appearance, label) in markers) {
            target.forEachPoint(level, appearance.entityOffset, partialTicks) { position, uuid ->
                val placement = screen.place(position)
                if (placement is Placement.AtEdge && (appearance.hideByBlock || icon.arrow == null)) return@forEachPoint
                if (appearance.hideByBlock && Camera.isBlocked(position)) return@forEachPoint
                val distance = Camera.distance(position)
                marks += Mark(
                    icon = icon,
                    appearance = appearance,
                    label = label,
                    position = position,
                    distance = distance,
                    uuid = uuid,
                    placement = placement,
                )
            }
        }
    }
}