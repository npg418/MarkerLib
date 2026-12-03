package com.npg418.markerlib.server

import com.npg418.markerlib.Platform
import com.npg418.markerlib.common.*
import com.npg418.markerlib.config.ServerConfig
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.*

internal class MarkerSync(private val server: MinecraftServer) {
    private data class Sent(val serverMarker: ServerMarker, val viewers: Set<UUID>)

    private val lastSent = mutableMapOf<String, Sent>()

    private fun UUID.toPlayer(): ServerPlayer? = server.playerList.getPlayer(this)
    private fun Set<UUID>.toPlayers() = mapNotNull { it.toPlayer() }

    private var dirty = false
    private var lastRefresh = 0

    fun markDirty() {
        dirty = true
    }

    fun tick(serverMarkers: Collection<ServerMarker>) {
        val now = server.tickCount
        val periodic = now % ServerConfig.EntitySearch.interval == 0
        val onDemand = dirty && now - lastRefresh >= ServerConfig.EntitySearch.minGap
        if (!periodic && !onDemand) return
        dirty = false
        lastRefresh = now
        serverMarkers.forEach(::update)
    }

    fun update(serverMarker: ServerMarker) {
        val nowViewers = serverMarker.viewers(server.createCommandSourceStack())
        val last = lastSent[serverMarker.id]
        val lastViewers = last?.viewers.orEmpty()

        (lastViewers - nowViewers).takeIf { it.isNotEmpty() }?.let {
            Platform.sendPacket(it.toPlayers(), RemovePacket(serverMarker.id))
        }
        nowViewers.forEach {
            val player = it.toPlayer() ?: return@forEach
            val marker = serverMarker.toMarker(player.createCommandSourceStack().withPermission(2))
            if (last?.serverMarker != serverMarker || it !in lastViewers) {
                Platform.sendPacket(player, AddPacket(marker))
            } else if (marker.target is MarkerTarget.Entities) {
                Platform.sendPacket(player, EntitiesUpdatePacket(marker.id, marker.target))
            }
        }

        lastSent[serverMarker.id] = Sent(serverMarker, nowViewers)
    }

    fun remove(id: String) {
        lastSent.remove(id)
        Platform.sendPacket(server.playerList.players, RemovePacket(id))
    }

    fun clear() {
        lastSent.clear()
        Platform.sendPacket(server.playerList.players, SyncPacket(emptyList()))
    }

    fun syncTo(player: ServerPlayer, serverMarkers: Collection<ServerMarker>) {
        val markers = serverMarkers.filter {
            player.uuid in it.viewers(server.createCommandSourceStack())
        }.onEach {
            val old = lastSent[it.id]
            lastSent[it.id] = old?.copy(viewers = old.viewers + player.uuid)
                ?: Sent(it, setOf(player.uuid))
        }.map {
            it.toMarker(player.createCommandSourceStack().withPermission(2))
        }
        Platform.sendPacket(player, SyncPacket(markers))
    }
}