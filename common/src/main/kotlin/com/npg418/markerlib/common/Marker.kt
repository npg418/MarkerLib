package com.npg418.markerlib.common

import net.minecraft.network.FriendlyByteBuf

data class Marker(val id: String, val target: MarkerTarget, val appearance: MarkerAppearance, val label: MarkerLabel)

internal fun FriendlyByteBuf.writeMarker(marker: Marker) {
    with(marker) {
        writeUtf(id)
        writeMarkerTarget(target)
        writeMarkerAppearance(appearance)
        writeMarkerLabel(label)
    }
}

internal fun FriendlyByteBuf.readMarker() = Marker(
    id = readUtf(),
    target = readMarkerTarget(),
    appearance = readMarkerAppearance(),
    label = readMarkerLabel(),
)