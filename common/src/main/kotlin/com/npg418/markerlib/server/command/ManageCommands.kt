package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.utils.literal
import com.npg418.markerlib.utils.runs
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component

object ManageCommands {
    fun removeNode(): LiteralArgumentBuilder<CommandSourceStack> = literal("remove") {
        idArgument(suggestExisting = true) { id ->
            runs {
                val id = id()
                ServerMarkers.of(source.server).remove(id) ?: throw CommandErrors.NOT_FOUND.create(id)
                source.sendSuccess({ Component.literal("Removed marker $id") }, true)
                Command.SINGLE_SUCCESS
            }
        }
    }

    fun clearNode(): LiteralArgumentBuilder<CommandSourceStack> = literal("clear") {
        runs {
            ServerMarkers.of(source.server).clear()
            source.sendSuccess({ Component.literal("Cleared all markers") }, true)
            Command.SINGLE_SUCCESS
        }
    }

    fun listNode(): LiteralArgumentBuilder<CommandSourceStack> = literal("list") {
        runs {
            val entries = ServerMarkers.of(source.server).all
            val text = entries.joinToString(separator = "\n") { "${it.id}(${it.target})" }
            source.sendSuccess({ Component.literal("Markers (${entries.size}):\n$text") }, false)
            entries.size
        }
    }
}