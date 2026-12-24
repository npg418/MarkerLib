package com.npg418.markerlib.client

import com.npg418.markerlib.common.Marker
import com.npg418.markerlib.common.MarkerTarget
import java.util.*

object ClientMarkers {
    private val markers = mutableMapOf<String, Marker>()

    val trackingEntities: Set<UUID>
        field = mutableSetOf()

    val all get() = markers.values

    operator fun get(id: String) = markers[id]

    fun put(marker: Marker) {
        markers[marker.id] = marker
        updateTracking()
    }

    fun remove(id: String) = markers.remove(id)?.also { updateTracking() }

    fun clear() {
        markers.clear()
        trackingEntities.clear()
    }

    fun replaceAll(collection: Collection<Marker>) {
        markers.clear()
        collection.forEach { markers[it.id] = it }
        updateTracking()
    }

    fun updateEntities(id: String, target: MarkerTarget.Entities) {
        val marker = markers[id] ?: return
        if (marker.target !is MarkerTarget.Entities) return
        markers[id] = marker.copy(target = target)
        updateTracking()
    }

    private fun updateTracking() {
        trackingEntities.clear()
        for ((_, target) in all) {
            if (target is MarkerTarget.Entities) {
                trackingEntities.addAll(target.tracked.keys)
            }
        }
    }
}