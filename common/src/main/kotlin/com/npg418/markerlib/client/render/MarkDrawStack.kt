package com.npg418.markerlib.client.render

import com.mojang.math.Axis
import com.npg418.markerlib.MarkerLib
import com.npg418.markerlib.config.ClientConfig
import com.npg418.markerlib.utils.pose
import com.npg418.markerlib.utils.resetColor
import com.npg418.markerlib.utils.setColor
import com.npg418.markerlib.utils.withStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.PlayerFaceRenderer
import net.minecraft.resources.ResourceLocation
import java.util.*

fun GuiGraphics.drawMarkStack(alignment: HorizontalAlignment, color: Int, block: MarkDrawStack.() -> Unit) =
    MarkDrawStack(alignment, color).apply(block).draw(this)

enum class HorizontalAlignment {
    TOP,
    MIDDLE,
    BOTTOM,
}

class MarkDrawStack(val alignment: HorizontalAlignment, val color: Int) {
    private val items = mutableListOf<DrawItem>()

    fun gap(height: Float) {
        items += Gap(height)
    }

    fun text(font: Font, text: String) {
        items += Text(font, text, color)
    }

    fun icon(scale: Float, texture: ResourceLocation) {
        items += Icon(scale, texture, color)
    }

    fun arrow(scale: Float, angle: Float, texture: ResourceLocation) {
        items += Arrow(scale, texture, angle, color)
    }

    fun face(scale: Float, uuid: UUID?) {
        items += Face(scale, uuid, color)
    }

    fun draw(g: GuiGraphics) = with(g) {
        pose.withStack {
            val totalHeight = items.map { it.height }.sum()
            when (alignment) {
                HorizontalAlignment.TOP -> {}
                HorizontalAlignment.MIDDLE -> pose.translate(0f, -totalHeight / 2, 0f)
                HorizontalAlignment.BOTTOM -> pose.translate(0f, -totalHeight, 0f)
            }
            items.forEach {
                it.draw(this)
                pose.translate(0f, it.height, 0f)
            }
        }
    }

    private sealed interface DrawItem {
        val height: Float
        fun draw(g: GuiGraphics)
    }

    private class Gap(override val height: Float) : DrawItem {
        override fun draw(g: GuiGraphics) = g.pose.translate(0f, height, 0f)
    }

    private class Text(val font: Font, val text: String, val color: Int) : DrawItem {
        override val height: Float = font.lineHeight * ClientConfig.textScale
        override fun draw(g: GuiGraphics) = g.drawCenteredString(font, text, 0, 0, color)
    }

    private class Icon(val scale: Float, val texture: ResourceLocation, val color: Int) : DrawItem {
        override val height: Float = ClientConfig.baseIconSize * scale
        override fun draw(g: GuiGraphics) = with(g) {
            val base = ClientConfig.baseIconSize
            pose.withStack {
                pose.scale(scale, scale, 1f)
                pose.translate(-base / 2.0, .0, .0)
                setColor(color)
                blit(texture, 0, 0, base, base, 0f, 0f, 1, 1, 1, 1)
                resetColor()
            }
        }
    }

    private class Arrow(val scale: Float, val texture: ResourceLocation, val angle: Float, val color: Int) : DrawItem {
        override val height: Float = ClientConfig.baseIconSize * scale
        override fun draw(g: GuiGraphics) = with(g) {
            val base = ClientConfig.baseIconSize
            pose.withStack {
                pose.scale(scale, scale, 1f)
                pose.mulPose(Axis.ZP.rotation(angle))
                pose.translate(-base / 2.0, .0, .0)
                setColor(color)
                blit(texture, 0, 0, base, base, 0f, 0f, 1, 1, 1, 1)
                resetColor()
            }
        }
    }

    private class Face(val scale: Float, val uuid: UUID?, val color: Int) : DrawItem {
        override val height: Float = ClientConfig.baseIconSize * scale
        override fun draw(g: GuiGraphics) = with(g) {
            val base = ClientConfig.baseIconSize
            val skin = uuid?.let { Minecraft.getInstance().connection?.getPlayerInfo(uuid)?.skinLocation }
            pose.withStack {
                pose.scale(scale, scale, 1f)
                pose.translate(-base / 2.0, .0, .0)
                fill(0, 0, base, base, color)
                if (skin != null) {
                    PlayerFaceRenderer.draw(g, skin, 1, 1, base)
                } else {
                    blit(UNKNOWN_PLAYER, 1, 1, base - 2, base - 2, 0f, 0f, 1, 1, 1, 1)
                }
            }
        }

        companion object {
            private val UNKNOWN_PLAYER = ResourceLocation(
                MarkerLib.MODID,
                "textures/marker/unknown_player.png",
            )
        }
    }
}