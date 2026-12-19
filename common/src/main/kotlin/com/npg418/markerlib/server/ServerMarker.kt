package com.npg418.markerlib.server

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.common.Marker
import com.npg418.markerlib.common.MarkerAppearance
import com.npg418.markerlib.common.MarkerIcon
import com.npg418.markerlib.common.MarkerLabel
import com.npg418.markerlib.utils.nullableFieldOf
import net.minecraft.commands.CommandSourceStack
import java.util.*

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
                Codec.STRING.fieldOf("id").forGetter { it.id },
                ServerTarget.CODEC.fieldOf("target").forGetter { it.target },
                MarkerIcon.CODEC.fieldOf("icon").forGetter { it.icon },
                MarkerAppearance.CODEC.fieldOf("appearance").forGetter { it.appearance },
                MarkerLabel.CODEC.fieldOf("label").forGetter { it.label },
                StoredEntitySelector.CODEC.nullableFieldOf("visibleTo").forGetter { it.visibleTo },
            ).apply(instance, ::ServerMarker)
        }
    }
}