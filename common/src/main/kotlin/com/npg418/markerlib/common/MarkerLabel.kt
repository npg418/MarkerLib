package com.npg418.markerlib.common

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.utils.nullableFieldOf
import net.minecraft.network.FriendlyByteBuf

data class MarkerLabel(val top: String? = null, val bottom: String? = null) {
    companion object {
        val CODEC: Codec<MarkerLabel> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.STRING.nullableFieldOf("top").forGetter { it.top },
                Codec.STRING.nullableFieldOf("bottom").forGetter { it.bottom },
            ).apply(instance, ::MarkerLabel)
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