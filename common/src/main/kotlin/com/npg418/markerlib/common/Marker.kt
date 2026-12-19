package com.npg418.markerlib.common

import net.minecraft.network.FriendlyByteBuf

data class Marker(
    val id: String,
    val target: MarkerTarget,
    val icon: MarkerIcon = MarkerIcon(),
    val appearance: MarkerAppearance = MarkerAppearance(),
    val label: MarkerLabel = MarkerLabel(),
)

internal fun FriendlyByteBuf.writeMarker(marker: Marker) {
    with(marker) {
        writeUtf(id)
        writeMarkerTarget(target)
        writeMarkerIcon(icon)
        writeMarkerAppearance(appearance)
        writeMarkerLabel(label)
    }
}

internal fun FriendlyByteBuf.readMarker() = Marker(
    id = readUtf(),
    target = readMarkerTarget(),
    icon = readMarkerIcon(),
    appearance = readMarkerAppearance(),
    label = readMarkerLabel(),
)