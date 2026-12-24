package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.npg418.markerlib.common.GlobalVec3
import com.npg418.markerlib.common.MarkerAppearance
import com.npg418.markerlib.common.MarkerIcon
import com.npg418.markerlib.common.MarkerLabel
import com.npg418.markerlib.server.ServerMarker
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.server.ServerTarget
import com.npg418.markerlib.utils.argument
import com.npg418.markerlib.utils.format
import com.npg418.markerlib.utils.literal
import com.npg418.markerlib.utils.runs
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.ResourceLocationArgument
import java.util.concurrent.CompletableFuture

object ModifyCommand {
    private val HEX_COLOR = Regex("[0-9a-fA-F]{6}")

    fun node(): LiteralArgumentBuilder<CommandSourceStack> = literal("modify") {
        idArgument { id ->
            literal("target") {
                literal("add") {
                    pointsArgument { points ->
                        runs {
                            updateFixed(id) { ServerTarget.Fixed(this.points + points()) }
                        }
                    }
                }
                literal("remove") {
                    pointsArgument { points ->
                        suggests { context, builder ->
                            suggestRemainingPoints(context, builder, id, points)
                        }
                        runs {
                            updateFixed(id) { ServerTarget.Fixed(this.points.excludingClose(points())) }
                        }
                    }
                }
                literal("selector") {
                    selectorArgument(EntityArgument.entities()) { selector ->
                        runs {
                            updateEntities(id) { ServerTarget.Entities(selector()) }
                        }
                    }
                }
            }
            literal("icon") {
                literal("default") {
                    runs { updateIcon(id) { copy(texture = MarkerIcon.DEFAULT_ICON) } }
                }
                literal("face") {
                    runs { updateIcon(id) { copy(texture = MarkerIcon.PLAYER_FACE) } }
                }
                argument("texture", ResourceLocationArgument.id()) { texture ->
                    runs { updateIcon(id) { copy(texture = texture()) } }
                }
            }
            literal("arrow") {
                runs { updateIcon(id) { copy(arrow = null) } }
                literal("default") {
                    runs { updateIcon(id) { copy(arrow = MarkerIcon.DEFAULT_ARROW) } }
                }
                literal("face") {
                    runs { updateIcon(id) { copy(arrow = MarkerIcon.PLAYER_FACE) } }
                }
                argument("texture", ResourceLocationArgument.id()) { texture ->
                    runs { updateIcon(id) { copy(arrow = texture()) } }
                }
            }
            literal("scale") {
                argument(
                    "scale",
                    FloatArgumentType.floatArg(MarkerIcon.MIN_SCALE, MarkerIcon.MAX_SCALE),
                ) { scale ->
                    runs { updateIcon(id) { copy(scale = scale()) } }
                }
            }
            literal("color") {
                literal("random") {
                    runs { updateAppearance(id) { copy(color = MarkerAppearance.randomRGB()) } }
                }
                argument("color", StringArgumentType.word()) { rawColor ->
                    runs { updateAppearance(id) { copy(color = parseColor(rawColor())) } }
                }
            }
            literal("blend") {
                argument(
                    "blend",
                    FloatArgumentType.floatArg(MarkerAppearance.MIN_BLEND, MarkerAppearance.MAX_BLEND),
                ) { blend ->
                    runs { updateAppearance(id) { copy(blend = blend()) } }
                }
            }
            literal("entity_offset") {
                literal("reset") {
                    runs { updateAppearance(id) { copy(entityOffset = MarkerAppearance.DEFAULT_OFFSET) } }
                }
                argument("offset", DoubleArgumentType.doubleArg()) { offset ->
                    runs { updateAppearance(id) { copy(entityOffset = offset()) } }
                }
            }
            literal("hide_by_block") {
                argument("hide_by_block", BoolArgumentType.bool()) { hideByBlock ->
                    runs { updateAppearance(id) { copy(hideByBlock = hideByBlock()) } }
                }
            }
            literal("top_text") {
                runs { updateLabel(id) { copy(top = null) } }
                argument("text", StringArgumentType.greedyString()) { text ->
                    runs { updateLabel(id) { copy(top = text()) } }
                }
            }
            literal("bottom_text") {
                runs { updateLabel(id) { copy(bottom = null) } }
                argument("text", StringArgumentType.greedyString()) { text ->
                    runs { updateLabel(id) { copy(bottom = text()) } }
                }
            }
        }
    }

    private fun suggestRemainingPoints(
        context: CommandContext<CommandSourceStack>,
        builder: SuggestionsBuilder,
        id: CommandContext<CommandSourceStack>.() -> String,
        points: CommandContext<CommandSourceStack>.() -> Iterable<GlobalVec3>,
    ): CompletableFuture<Suggestions> {
        val target = ServerMarkers.of(context.source.server)[context.id()]?.target
        if (target !is ServerTarget.Fixed) return Suggestions.empty()
        val rest = target.points.excludingClose(context.points())
        return SharedSuggestionProvider.suggest(rest.map { it.position.format() }, builder)
    }

    private fun CommandContext<CommandSourceStack>.updateMarker(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: ServerMarker.() -> ServerMarker,
    ): Int {
        val markerId = id()
        val markers = ServerMarkers.of(source.server)
        val existing = markers[markerId] ?: throw CommandErrors.NOT_FOUND.create(markerId)
        markers.put(existing.block())
        return Command.SINGLE_SUCCESS
    }

    private fun CommandContext<CommandSourceStack>.updateTarget(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: ServerTarget.() -> ServerTarget,
    ): Int = updateMarker(id) { copy(target = target.block()) }

    private fun CommandContext<CommandSourceStack>.updateFixed(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: ServerTarget.Fixed.() -> ServerTarget,
    ): Int = updateTarget(id) {
        val fixed = this as? ServerTarget.Fixed ?: throw CommandErrors.WRONG_TARGET.create(id(), "fixed")
        fixed.block()
    }

    private fun CommandContext<CommandSourceStack>.updateEntities(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: ServerTarget.Entities.() -> ServerTarget,
    ): Int = updateTarget(id) {
        val entities = this as? ServerTarget.Entities ?: throw CommandErrors.WRONG_TARGET.create(id(), "entities")
        entities.block()
    }

    private fun CommandContext<CommandSourceStack>.updateIcon(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: MarkerIcon.() -> MarkerIcon,
    ): Int = updateMarker(id) { copy(icon = icon.block()) }

    private fun CommandContext<CommandSourceStack>.updateAppearance(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: MarkerAppearance.() -> MarkerAppearance,
    ): Int = updateMarker(id) { copy(appearance = appearance.block()) }

    private fun CommandContext<CommandSourceStack>.updateLabel(
        id: CommandContext<CommandSourceStack>.() -> String,
        block: MarkerLabel.() -> MarkerLabel,
    ): Int = updateMarker(id) { copy(label = label.block()) }

    private fun List<GlobalVec3>.excludingClose(others: Iterable<GlobalVec3>): List<GlobalVec3> {
        val targets = others.toSet()
        return filter { pos -> targets.none { pos.isClose(it) } }
    }

    private fun parseColor(s: String): Int {
        val hex = s.removePrefix("#")
        if (!HEX_COLOR.matches(hex)) throw CommandErrors.BAD_COLOR.create()
        return hex.toInt(16)
    }
}