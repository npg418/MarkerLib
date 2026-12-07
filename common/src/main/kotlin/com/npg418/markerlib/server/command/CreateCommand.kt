package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.npg418.markerlib.server.ServerMarker
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.server.ServerTarget
import com.npg418.markerlib.utils.argument
import com.npg418.markerlib.utils.literal
import com.npg418.markerlib.utils.runs
import com.npg418.markerlib.utils.withDimension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component

object CreateCommand {
    fun node(): LiteralArgumentBuilder<CommandSourceStack> = literal("create") {
        idArgument { id ->
            pointsArgument { points ->
                runs {
                    val dimension = source.level.dimension()
                    createMarker(id(), ServerTarget.Fixed(points().map { it.withDimension(dimension) }))
                }
            }
            argument("selector", StoredSelectorArgument.entities()) { selector ->
                runs {
                    createMarker(id(), ServerTarget.Entities(selector()))
                }
            }
        }
    }

    private fun CommandContext<CommandSourceStack>.createMarker(id: String, target: ServerTarget): Int {
        val markers = ServerMarkers.of(source.server)
        if (markers[id] != null) throw CommandErrors.EXISTS.create(id)
        val marker = ServerMarker(id, target)
        markers.put(marker)
        source.sendSuccess({ Component.literal("Created marker: $marker") }, true)
        return Command.SINGLE_SUCCESS
    }
}