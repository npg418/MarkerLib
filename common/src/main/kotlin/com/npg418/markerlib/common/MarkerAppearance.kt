package com.npg418.markerlib.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.utils.nullableFieldOf
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import kotlin.random.Random

data class MarkerAppearance(
    val icon: ResourceLocation = DEFAULT_ICON,
    val arrow: ResourceLocation? = null,
    val scale: Float = 1f,
    val color: Int = randomRGB(),
    val blend: Float = 1f,
    val entityOffset: Double = DEFAULT_OFFSET,
    val hideByBlock: Boolean = false,
) {
    companion object {
        val DEFAULT_ICON = ResourceLocation("markerlib", "textures/gui/marker.png")
        val DEFAULT_ARROW = ResourceLocation("markerlib", "textures/gui/arrow.png")
        val PLAYER_FACE = ResourceLocation("markerlib", "player_face")

        const val MIN_SCALE = 0.25f
        const val MAX_SCALE = 4f

        const val MIN_RGB = 0x000000
        const val MAX_RGB = 0xFFFFFF

        const val MIN_BLEND = 0f
        const val MAX_BLEND = 1f

        const val DEFAULT_OFFSET = 0.2

        fun randomRGB(): Int = Random.nextInt(MIN_RGB, MAX_RGB + 1)

        val CODEC: Codec<MarkerAppearance> = RecordCodecBuilder.create { instance ->
            instance.group(
                ResourceLocation.CODEC.fieldOf("texture").forGetter { it.icon },
                ResourceLocation.CODEC.nullableFieldOf("arrow").forGetter { it.arrow },
                Codec.floatRange(MIN_SCALE, MAX_SCALE).fieldOf("scale").forGetter { it.scale },
                Codec.intRange(MIN_RGB, MAX_RGB).fieldOf("color").forGetter { it.color },
                Codec.floatRange(MIN_BLEND, MAX_BLEND).fieldOf("blend").forGetter { it.blend },
                Codec.DOUBLE.fieldOf("entityOffset").forGetter { it.entityOffset },
                Codec.BOOL.fieldOf("hideByBlock").forGetter { it.hideByBlock },
            ).apply(instance, ::MarkerAppearance)
        }
    }
}

fun FriendlyByteBuf.writeMarkerAppearance(appearance: MarkerAppearance) {
    with(appearance) {
        writeResourceLocation(icon)
        writeNullable(arrow) { b, r -> b.writeResourceLocation(r) }
        writeFloat(scale)
        writeInt(color)
        writeFloat(blend)
        writeBoolean(hideByBlock)
    }
}

fun FriendlyByteBuf.readMarkerAppearance() = MarkerAppearance(
    icon = readResourceLocation(),
    arrow = readNullable { it.readResourceLocation() },
    scale = readFloat(),
    color = readInt(),
    blend = readFloat(),
    hideByBlock = readBoolean(),
)