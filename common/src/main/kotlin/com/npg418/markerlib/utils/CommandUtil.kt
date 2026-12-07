package com.npg418.markerlib.utils

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

fun literal(
    name: String,
    block: LiteralArgumentBuilder<CommandSourceStack>.() -> Unit,
): LiteralArgumentBuilder<CommandSourceStack> = Commands.literal(name).apply(block)

inline fun <reified A : Any> argument(
    name: String,
    type: ArgumentType<A>,
    block: RequiredArgumentBuilder<CommandSourceStack, A>.(CommandContext<CommandSourceStack>.() -> A) -> Unit,
): RequiredArgumentBuilder<CommandSourceStack, A> {
    val lookup: CommandContext<CommandSourceStack>.() -> A = { getArgument<A>(name) }
    return Commands.argument(name, type).apply { block(lookup) }
}

fun <T : ArgumentBuilder<CommandSourceStack, T>> T.literal(
    name: String,
    block: LiteralArgumentBuilder<CommandSourceStack>.() -> Unit,
): T = then(Commands.literal(name).apply(block))

inline fun <T : ArgumentBuilder<CommandSourceStack, T>, reified A : Any> T.argument(
    name: String,
    type: ArgumentType<A>,
    block: RequiredArgumentBuilder<CommandSourceStack, A>.(CommandContext<CommandSourceStack>.() -> A) -> Unit,
): T {
    val lookup: CommandContext<CommandSourceStack>.() -> A = { getArgument<A>(name) }
    return then(Commands.argument(name, type).apply { block(lookup) })
}

fun <T : ArgumentBuilder<CommandSourceStack, T>> ArgumentBuilder<CommandSourceStack, T>.runs(
    block: CommandContext<CommandSourceStack>.() -> Int,
): ArgumentBuilder<CommandSourceStack, T> = executes {
    it.block()
}

inline fun <reified T> CommandContext<CommandSourceStack>.getArgument(name: String): T =
    getArgument(name, T::class.java)