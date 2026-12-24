package com.npg418.markerlib.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.MarkerLib
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import java.util.*
import kotlin.jvm.optionals.getOrNull

data class MarkerIcon(
    val texture: ResourceLocation = DEFAULT_ICON,
    val arrow: ResourceLocation? = DEFAULT_ARROW,
    val scale: Float = 1f,
) {
    init {
        require(scale in MIN_SCALE..MAX_SCALE) { "Icon scale must be in $MIN_SCALE..$MAX_SCALE" }
    }

    companion object {
        val DEFAULT_ICON = ResourceLocation(MarkerLib.MODID, "textures/gui/marker.png")
        val DEFAULT_ARROW = ResourceLocation(MarkerLib.MODID, "textures/gui/arrow.png")
        val PLAYER_FACE = ResourceLocation(MarkerLib.MODID, "player_face")

        const val MIN_SCALE = 0.25f
        const val MAX_SCALE = 4f

        val CODEC: Codec<MarkerIcon> = RecordCodecBuilder.create { instance ->
            instance.group(
                ResourceLocation.CODEC.fieldOf("texture").forGetter(MarkerIcon::texture),
                ResourceLocation.CODEC.optionalFieldOf("arrow").forGetter { Optional.ofNullable(it.arrow) },
                Codec.floatRange(MIN_SCALE, MAX_SCALE).fieldOf("scale").forGetter(MarkerIcon::scale),
            ).apply(instance) { texture, arrow, scale ->
                MarkerIcon(texture, arrow.getOrNull(), scale)
            }
        }
    }
}

fun FriendlyByteBuf.writeMarkerIcon(markerIcon: MarkerIcon): Unit = with(markerIcon) {
    writeResourceLocation(texture)
    writeNullable(arrow) { b, r -> b.writeResourceLocation(r) }
    writeFloat(scale)
}

fun FriendlyByteBuf.readMarkerIcon() = MarkerIcon(
    texture = readResourceLocation(),
    arrow = readNullable { it.readResourceLocation() },
    scale = readFloat(),
)