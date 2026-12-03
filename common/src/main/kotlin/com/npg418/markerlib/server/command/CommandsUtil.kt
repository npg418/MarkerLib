package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

typealias Ctx = CommandContext<CommandSourceStack>

fun literal(
    name: String, block: LiteralArgumentBuilder<CommandSourceStack>.() -> Unit
): LiteralArgumentBuilder<CommandSourceStack> = Commands.literal(name).apply(block)

fun ArgumentBuilder<CommandSourceStack, *>.literal(
    name: String, block: LiteralArgumentBuilder<CommandSourceStack>.() -> Unit
) {
    then(Commands.literal(name).apply(block))
}

fun ArgumentBuilder<CommandSourceStack, *>.argument(
    name: String,
    type: ArgumentType<*>,
    block: RequiredArgumentBuilder<CommandSourceStack, *>.() -> Unit,
) {
    then(Commands.argument(name, type).apply(block))
}

fun ArgumentBuilder<CommandSourceStack, *>.runs(block: CommandContext<CommandSourceStack>.() -> Unit) {
    executes { it.block(); Command.SINGLE_SUCCESS }
}

inline fun <reified T> CommandContext<CommandSourceStack>.arg(name: String): T = getArgument(name, T::class.java)