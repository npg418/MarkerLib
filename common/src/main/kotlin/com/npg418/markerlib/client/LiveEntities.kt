package com.npg418.markerlib.client

import com.npg418.markerlib.common.MarkerTarget
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import java.util.*

object LiveEntities {
    private val map = mutableMapOf<UUID, Entity>()

    fun refresh(level: ClientLevel) {
        map.clear()
        val wanted = ClientMarkers.all.mapNotNull { (it.target as? MarkerTarget.Entities)?.tracked?.keys }.flatten()
        if (wanted.isEmpty()) return
        for (e in level.entitiesForRendering()) {
            if (e.uuid in wanted) map[e.uuid] = e
        }
    }

    operator fun get(uuid: UUID) = map[uuid]
}

inline fun MarkerTarget.forEachPoint(
    level: ClientLevel,
    entityOffset: Double,
    partialTicks: Float,
    action: (point: Vec3, uuid: UUID?) -> Unit,
) {
    val dimension = level.dimension()
    when (this) {
        is MarkerTarget.Fixed -> for ((position, dim) in points) {
            if (dim == dimension) {
                action(position, null)
            }
        }

        is MarkerTarget.Entities -> for ((uuid, last) in tracked) {
            if (last.dimension != dimension) continue
            val live = LiveEntities[uuid]?.let { it.getPosition(partialTicks).add(.0, it.bbHeight + entityOffset, .0) }
            action(live ?: last.position, uuid)
        }
    }
}