package com.npg418.markerlib.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.utils.format
import com.npg418.markerlib.utils.nullableFieldOf
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.phys.Vec3

class LabelInterpolator(val name: String, val distance: Double, val position: Vec3)

data class MarkerLabel(val top: String? = null, val bottom: String? = null) {
    class Expanded internal constructor(val top: String?, val bottom: String?)

    fun expand(interpolator: LabelInterpolator) = Expanded(top?.expand(interpolator), bottom?.expand(interpolator))

    private fun String.expand(interpolator: LabelInterpolator): String = TOKEN_REGEX.replace(this) { m ->
        when (m.groupValues[1]) {
            "name" -> interpolator.name
            "distance" -> interpolator.distance.toString()
            "position" -> interpolator.position.format()
            else -> m.value
        }
    }

    companion object {
        val CODEC: Codec<MarkerLabel> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.STRING.nullableFieldOf("top").forGetter { it.top },
                Codec.STRING.nullableFieldOf("bottom").forGetter { it.bottom },
            ).apply(instance, ::MarkerLabel)
        }
        private val TOKEN_REGEX = Regex("""\{(\w+)}""")
    }
}

fun FriendlyByteBuf.writeMarkerLabel(label: MarkerLabel) = with(label) {
    writeNullable(top) { b, t -> b.writeUtf(t) }
    writeNullable(bottom) { b, t -> b.writeUtf(t) }
}

fun FriendlyByteBuf.readMarkerLabel() = MarkerLabel(
    top = readNullable { it.readUtf() },
    bottom = readNullable { it.readUtf() },
)