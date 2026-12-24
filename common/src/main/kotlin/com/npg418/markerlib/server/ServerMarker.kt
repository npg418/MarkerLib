package com.npg418.markerlib.server

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.common.Marker
import com.npg418.markerlib.common.MarkerAppearance
import com.npg418.markerlib.common.MarkerIcon
import com.npg418.markerlib.common.MarkerLabel
import net.minecraft.commands.CommandSourceStack
import java.util.*
import kotlin.jvm.optionals.getOrNull

data class ServerMarker(
    val id: String,
    val target: ServerTarget,
    val icon: MarkerIcon = MarkerIcon(),
    val appearance: MarkerAppearance = MarkerAppearance(),
    val label: MarkerLabel = MarkerLabel(),
    val visibleTo: StoredEntitySelector? = null,
) {
    fun toMarker(source: CommandSourceStack) = Marker(
        id,
        target.resolve(source, appearance.entityOffset),
        icon,
        appearance,
        label,
    )

    fun viewers(source: CommandSourceStack): Set<UUID> {
        val players = visibleTo?.players(source) ?: source.server.playerList.players
        return players.mapTo(HashSet()) { it.uuid }
    }

    companion object {
        val CODEC: Codec<ServerMarker> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.STRING.fieldOf("id").forGetter(ServerMarker::id),
                ServerTarget.CODEC.fieldOf("target").forGetter(ServerMarker::target),
                MarkerIcon.CODEC.fieldOf("icon").forGetter(ServerMarker::icon),
                MarkerAppearance.CODEC.fieldOf("appearance").forGetter(ServerMarker::appearance),
                MarkerLabel.CODEC.optionalFieldOf("label", MarkerLabel()).forGetter(ServerMarker::label),
                StoredEntitySelector.CODEC.optionalFieldOf("visibleTo").forGetter { Optional.ofNullable(it.visibleTo) },
            ).apply(instance) { id, target, icon, appearance, label, visibleTo ->
                ServerMarker(id, target, icon, appearance, label, visibleTo.getOrNull())
            }
        }
    }
}