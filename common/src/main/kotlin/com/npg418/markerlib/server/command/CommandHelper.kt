package com.npg418.markerlib.server.command

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.utils.argument
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.coordinates.Coordinates
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.Vec3

internal object CommandErrors {
    val NOT_FOUND = DynamicCommandExceptionType { Component.literal("Marker not found: $it") }
    val EXISTS = DynamicCommandExceptionType { Component.literal("Marker already exists: $it") }
    val BAD_COLOR = SimpleCommandExceptionType(Component.literal("Color must be RRGGBB (hex)"))
    val NO_SUCH_POINT = SimpleCommandExceptionType(Component.literal("No matching point"))
    val SELECTOR_REQUIRED = SimpleCommandExceptionType(Component.literal("Selector argument is required"))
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
) {
    if (suggestExisting) suggests(idSuggestions)
    block(it)
}

private const val MAX_POINTS = 16

fun <T : ArgumentBuilder<CommandSourceStack, T>> T.pointsArgument(
    block: RequiredArgumentBuilder<CommandSourceStack, Coordinates>.(
        CommandContext<CommandSourceStack>.() -> List<Vec3>,
    ) -> Unit,
): T = pointsArgument(1, emptyList(), block)

private fun <T : ArgumentBuilder<CommandSourceStack, T>> T.pointsArgument(
    index: Int,
    previous: List<CommandContext<CommandSourceStack>.() -> Coordinates>,
    block: RequiredArgumentBuilder<CommandSourceStack, Coordinates>.(
        CommandContext<CommandSourceStack>.() -> List<Vec3>,
    ) -> Unit,
): T = argument("pos$index", Vec3Argument.vec3()) { getter ->
    val getters = previous + getter
    block { getters.map { it().getPosition(source) } }
    if (index < MAX_POINTS) pointsArgument(index + 1, getters, block)
}

//
// internal fun Ctx.rawArgument(name: String): String? = nodes.lastOrNull { it.node.name == name }?.range?.get(input)
//
// internal fun idArgumentNode() = Commands.argument("id", StringArgumentType.word())
// internal val Ctx.id get() = StringArgumentType.getString(this, "id")
//
// internal fun positionsArgumentNode(
//    index: Int = 1,
//    suggestions: ((Ctx, Int) -> Collection<String>)? = null,
//    action: ((Ctx, Int) -> Int),
// ): RequiredArgumentBuilder<CommandSourceStack, Coordinates> {
//    val node = Commands.argument("pos$index", Vec3Argument.vec3()).executes { action(it, index) }
//    if (suggestions != null) {
//        node.suggests { ctx, builder ->
//            SharedSuggestionProvider.suggest(
//                suggestions(ctx, index),
//                builder,
//            )
//        }
//    }
//    if (index < MAX_POINTS) node.then(positionsArgumentNode(index + 1, suggestions, action))
//    return node
// }
//
// internal fun Ctx.positions(index: Int): List<Vec3> = (1..index).map { Vec3Argument.getVec3(this, "pos$it") }
//
// internal fun updateMarker(ctx: Ctx, transform: (ServerMarker) -> ServerMarker): Int {
//    val id = ctx.id
//    val markers = ServerMarkers.of(ctx.source.server)
//    val marker = markers[id] ?: throw CommandErrors.NOT_FOUND.create(id)
//    val transformed = transform(marker)
//    markers.put(transformed)
//    ctx.source.sendSuccess({ Component.literal("Updated marker $id") }, true)
//    return 1
// }
//
// internal fun parseColor(s: String): Int {
//    val hex = s.removePrefix("#")
//    if (hex.length != 6 || !hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
//        throw CommandErrors.BAD_COLOR.create()
//    }
//    return hex.toInt(16)
// }