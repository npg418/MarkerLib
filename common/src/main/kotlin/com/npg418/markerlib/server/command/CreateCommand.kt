package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.npg418.markerlib.server.ServerMarker
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.server.ServerTarget
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component

object CreateCommand {
    fun node(): LiteralArgumentBuilder<CommandSourceStack> = literal("create") {
        idArgumentNode()
    }

//    fun node(): LiteralArgumentBuilder<CommandSourceStack> = literal("create").then(
//        idArgumentNode().then(
//            positionsArgumentNode { ctx, i ->
//                val dimension = ctx.source.level.dimension()
//                val target = ServerTarget.Fixed(ctx.positions(i).map { it.withDimension(dimension) })
//                createMarker(ctx, target)
//            }
//        ).then(
//            argument("selector", EntityArgument.entities()).executes { ctx ->
//                val selector = ctx.rawArgument("selector") ?: throw CommandErrors.SELECTOR_REQUIRED.create()
//                val target = ServerTarget.Entities(Selector.parse(selector))
//                createMarker(ctx, target)
//            }
//        ),
//    )

    private fun createMarker(ctx: Ctx, target: ServerTarget): Int {
        val id = ctx.id
        val markers = ServerMarkers.of(ctx.source.server)
        if (markers[id] != null) throw CommandErrors.EXISTS.create(id)
        val marker = ServerMarker(id, target)
        markers.put(marker)
        ctx.source.sendSuccess({ Component.literal("Created marker: $marker") }, true)
        return Command.SINGLE_SUCCESS
    }
}