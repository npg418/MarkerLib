package com.npg418.markerlib.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.FriendlyByteBuf
import kotlin.random.Random

data class MarkerAppearance(
    val color: Int = randomRGB(),
    val blend: Float = 1f,
    val entityOffset: Double = DEFAULT_OFFSET,
    val hideByBlock: Boolean = false,
) {
    init {
        require(color in MIN_RGB..MAX_RGB) { "Marker color must be valid RGB value" }
        require(blend in MIN_BLEND..MAX_BLEND) { "Color blend intensity must be in $MIN_BLEND..$MAX_BLEND" }
    }

    companion object {
        const val MIN_RGB = 0x000000
        const val MAX_RGB = 0xFFFFFF

        const val MIN_BLEND = 0f
        const val MAX_BLEND = 1f

        const val DEFAULT_OFFSET = 0.2

        fun randomRGB(): Int = Random.nextInt(MIN_RGB, MAX_RGB + 1)

        val CODEC: Codec<MarkerAppearance> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.intRange(MIN_RGB, MAX_RGB).fieldOf("color").forGetter(MarkerAppearance::color),
                Codec.floatRange(MIN_BLEND, MAX_BLEND).fieldOf("blend").forGetter(MarkerAppearance::blend),
                Codec.DOUBLE.fieldOf("entityOffset").forGetter(MarkerAppearance::entityOffset),
                Codec.BOOL.fieldOf("hideByBlock").forGetter(MarkerAppearance::hideByBlock),
            ).apply(instance, ::MarkerAppearance)
        }
    }
}

fun FriendlyByteBuf.writeMarkerAppearance(appearance: MarkerAppearance) {
    with(appearance) {
        writeInt(color)
        writeFloat(blend)
        writeDouble(entityOffset)
        writeBoolean(hideByBlock)
    }
}

fun FriendlyByteBuf.readMarkerAppearance() = MarkerAppearance(
    color = readInt(),
    blend = readFloat(),
    entityOffset = readDouble(),
    hideByBlock = readBoolean(),
)