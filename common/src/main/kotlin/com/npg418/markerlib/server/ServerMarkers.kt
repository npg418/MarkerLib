package com.npg418.markerlib.server

import com.npg418.markerlib.MarkerLib
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.saveddata.SavedData

class ServerMarkers private constructor(val server: MinecraftServer) : SavedData() {
    private val markers = mutableMapOf<String, ServerMarker>()
    private val sync = MarkerSync(server)

    val all: Collection<ServerMarker> get() = markers.values
    operator fun get(id: String) = markers[id]

    fun put(marker: ServerMarker) {
        markers[marker.id] = marker
        setDirty()
        sync.update(marker)
    }

    fun remove(id: String) = markers.remove(id)?.also {
        setDirty()
        sync.remove(id)
    }

    fun clear() {
        markers.clear()
        setDirty()
        sync.clear()
    }

    fun tick() = sync.tick(all)

    fun markDirty() = sync.markDirty()

    fun syncTo(player: ServerPlayer) = sync.syncTo(player, all)

    override fun save(tag: CompoundTag): CompoundTag = tag.apply {
        put(
            "markers",
            ServerMarker.CODEC.listOf().encodeStart(
                NbtOps.INSTANCE,
                markers.values.toList(),
            ).getOrThrow(false, ::error),
        )
    }

    companion object {
        private const val NAME = "markerlib_markers"

        private fun load(server: MinecraftServer, tag: CompoundTag) = ServerMarkers(server).apply {
            tag.getList("markers", Tag.TAG_COMPOUND.toInt()).forEach { raw ->
                ServerMarker.CODEC.parse(NbtOps.INSTANCE, raw)
                    .resultOrPartial { MarkerLib.LOGGER.error("Failed to load marker: $it") }
                    .ifPresent { markers[it.id] = it }
            }
        }

        fun of(server: MinecraftServer): ServerMarkers =
            server.overworld().dataStorage.computeIfAbsent({ load(server, it) }, { ServerMarkers(server) }, NAME)
    }
}