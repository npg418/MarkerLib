package com.npg418.markerlib.server.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.npg418.markerlib.common.GlobalVec3
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.server.StoredEntitySelector
import com.npg418.markerlib.utils.argument
import com.npg418.markerlib.utils.withDimension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.coordinates.Coordinates
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.minecraft.commands.arguments.selector.EntitySelector
import net.minecraft.network.chat.Component

internal object CommandErrors {
    val NOT_FOUND = DynamicCommandExceptionType { Component.literal("Marker not found: $it") }
    val EXISTS = DynamicCommandExceptionType { Component.literal("Marker already exists: $it") }
    val BAD_COLOR = SimpleCommandExceptionType(Component.literal("Color must be RRGGBB (hex)"))
    val NO_SUCH_POINT = SimpleCommandExceptionType(Component.literal("No matching point"))
    val SELECTOR_REQUIRED = SimpleCommandExceptionType(Component.literal("Selector argument is required"))
    val WRONG_TARGET = Dynamic2CommandExceptionType { id, kind ->
        Component.literal("Marker $id has a different target type (expected: $kind)")
    }
}

private val idSuggestions = SuggestionProvider<CommandSourceStack> { ctx, builder ->
    SharedSuggestionProvider.suggest(ServerMarkers.of(ctx.source.server).all.map { it.id }, builder)
}

fun <T : ArgumentBuilder<CommandSourceStack, T>> T.idArgument(
    suggestExisting: Boolean = false,
    block: RequiredArgumentBuilder<CommandSourceStack, String>.(
        CommandContext<CommandSourceStack>.() -> String,
    ) -> Unit,
) = argument(
    "id",
    StringArgumentType.word(),
) { id ->
    if (suggestExisting) suggests(idSuggestions)
    block(id)
}

private const val MAX_POINTS = 16

fun <T : ArgumentBuilder<CommandSourceStack, T>> T.pointsArgument(
    block: RequiredArgumentBuilder<CommandSourceStack, Coordinates>.(
        CommandContext<CommandSourceStack>.() -> List<GlobalVec3>,
    ) -> Unit,
): T = pointsArgument(1, emptyList(), block)

private fun <T : ArgumentBuilder<CommandSourceStack, T>> T.pointsArgument(
    index: Int,
    previous: List<CommandContext<CommandSourceStack>.() -> Coordinates>,
    block: RequiredArgumentBuilder<CommandSourceStack, Coordinates>.(
        CommandContext<CommandSourceStack>.() -> List<GlobalVec3>,
    ) -> Unit,
): T = argument("pos$index", Vec3Argument.vec3()) { getter ->
    val getters = previous + getter
    block {
        val dimension = source.level.dimension()
        getters.map { it().getPosition(source).withDimension(dimension) }
    }
    if (index < MAX_POINTS) pointsArgument(index + 1, getters, block)
}

fun <T : ArgumentBuilder<CommandSourceStack, T>> T.selectorArgument(
    type: EntityArgument, block: RequiredArgumentBuilder<CommandSourceStack, EntitySelector>.(
        CommandContext<CommandSourceStack>.() -> StoredEntitySelector,
    ) -> Unit
): T = argument("selector", type) { selector ->
    val getter: CommandContext<CommandSourceStack>.() -> StoredEntitySelector =
        { StoredEntitySelector(selector(), nodes.first { it.node.name == "selector" }.range.get(input)) }
    block(getter)
}
