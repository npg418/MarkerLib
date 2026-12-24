package com.npg418.markerlib.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.FriendlyByteBuf
import java.util.*
import kotlin.jvm.optionals.getOrNull

data class MarkerLabel(val top: String? = null, val bottom: String? = null) {
    companion object {
        val CODEC: Codec<MarkerLabel> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.STRING.optionalFieldOf("top").forGetter { Optional.ofNullable(it.top) },
                Codec.STRING.optionalFieldOf("bottom").forGetter { Optional.ofNullable(it.bottom) },
            ).apply(instance) { top, bottom ->
                MarkerLabel(top.getOrNull(), bottom.getOrNull())
            }
        }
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