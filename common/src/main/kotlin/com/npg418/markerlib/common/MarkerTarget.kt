package com.npg418.markerlib.common

import net.minecraft.network.FriendlyByteBuf
import java.util.*

sealed interface MarkerTarget {
    data class Fixed(val points: List<GlobalVec3>) : MarkerTarget
    data class Entities(val tracked: Map<UUID, GlobalVec3>) : MarkerTarget
}

fun FriendlyByteBuf.writeMarkerTarget(target: MarkerTarget) {
    when (target) {
        is MarkerTarget.Fixed -> {
            writeByte(0)
            writeCollection(target.points) { b, p -> b.writeGlobalVec3(p) }
        }

        is MarkerTarget.Entities -> {
            writeByte(1)
            writeMap(target.tracked, { b, k -> b.writeUUID(k) }, { b, v -> b.writeGlobalVec3(v) })
        }
    }
}

fun FriendlyByteBuf.readMarkerTarget() = when (val tag = readByte().toInt()) {
    0 -> MarkerTarget.Fixed(readList { it.readGlobalVec3() })
    1 -> MarkerTarget.Entities(readMap({ it.readUUID() }, { it.readGlobalVec3() }))
    else -> error("Unknown MarkerTarget tag: $tag")
}