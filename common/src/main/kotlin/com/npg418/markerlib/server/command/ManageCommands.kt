package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.npg418.markerlib.server.ServerMarkers
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.literal
import net.minecraft.network.chat.Component

object ManageCommands {
    fun removeNode(): LiteralArgumentBuilder<CommandSourceStack> = literal("remove").then(
        idArgumentNode().suggests(idSuggestions).executes { ctx ->
            ServerMarkers.of(ctx.source.server).remove(ctx.id) ?: throw CommandErrors.NOT_FOUND.create(ctx.id)
            ctx.source.sendSuccess({ Component.literal("Removed marker ${ctx.id}") }, true)
            Command.SINGLE_SUCCESS
        },
    )

    fun clearNode(): LiteralArgumentBuilder<CommandSourceStack> = literal("clear").executes { ctx ->
        ServerMarkers.of(ctx.source.server).clear()
        ctx.source.sendSuccess({ Component.literal("Cleared all markers") }, true)
        Command.SINGLE_SUCCESS
    }

    fun listNode(): LiteralArgumentBuilder<CommandSourceStack> = literal("list").executes { ctx ->
        val entries = ServerMarkers.of(ctx.source.server).all
        val text = entries.joinToString(separator = "\n") { "${it.id}(${it.target})" }
        ctx.source.sendSuccess({ Component.literal("Markers (${entries.size}):\n$text") }, false)
        entries.size
    }
}