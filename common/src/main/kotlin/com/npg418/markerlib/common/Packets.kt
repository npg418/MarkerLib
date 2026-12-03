package com.npg418.markerlib.common

import net.minecraft.network.FriendlyByteBuf

sealed interface MarkerPacket

data class SyncPacket(val markers: List<Marker>) : MarkerPacket {
    fun encode(buf: FriendlyByteBuf) {
        buf.writeCollection(markers) { b, m -> b.writeMarker(m) }
    }

    companion object {
        fun decode(buf: FriendlyByteBuf) = SyncPacket(buf.readList { it.readMarker() })
    }
}

data class AddPacket(val marker: Marker) : MarkerPacket {
    fun encode(buf: FriendlyByteBuf) {
        buf.writeMarker(marker)
    }

    companion object {
        fun decode(buf: FriendlyByteBuf) = AddPacket(buf.readMarker())
    }
}

data class RemovePacket(val id: String) : MarkerPacket {
    fun encode(buf: FriendlyByteBuf) {
        buf.writeUtf(id)
    }

    companion object {
        fun decode(buf: FriendlyByteBuf) = RemovePacket(buf.readUtf())
    }
}

data class EntitiesUpdatePacket(val id: String, val target: MarkerTarget.Entities) : MarkerPacket {
    fun encode(buf: FriendlyByteBuf) {
        buf.writeUtf(id)
        buf.writeMap(target.tracked, { b, k -> b.writeUUID(k) }, { b, v -> b.writeGlobalVec3(v) })
    }

    companion object {
        fun decode(buf: FriendlyByteBuf) = EntitiesUpdatePacket(
            id = buf.readUtf(),
            target = MarkerTarget.Entities(buf.readMap({ it.readUUID() }, { it.readGlobalVec3() })),
        )
    }
}