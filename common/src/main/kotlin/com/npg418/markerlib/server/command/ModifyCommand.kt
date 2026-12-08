package com.npg418.markerlib.server.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.npg418.markerlib.common.GlobalVec3
import com.npg418.markerlib.common.MarkerAppearance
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

object ModifyCommand {
    fun node(): LiteralArgumentBuilder<CommandSourceStack> = literal("modify") {
        idArgument { id ->
            literal("target") {
                literal("add") {
                    pointsArgument { points ->
                        runs {
                            updateMarker(id) {
                                if (target !is ServerTarget.Fixed) throw CommandErrors.WRONG_TARGET.create(id(), "fixed")
                                copy(target = ServerTarget.Fixed(target.points + points()))
                            }
                        }
                    }
                }
                literal("remove") {
                    pointsArgument { points ->
                        suggests { context, builder ->
                            val marker =
                                ServerMarkers.of(context.source.server)[context.id()] ?: return@suggests Suggestions.empty()
                            if (marker.target !is ServerTarget.Fixed) return@suggests Suggestions.empty()
                            val specified = context.points()
                            val rest = marker.target.points - specified.toSet()
                            SharedSuggestionProvider.suggest(rest.map { it.pos.format() }, builder)
                        }
                        runs {
                            updateMarker(id) {
                                if (target !is ServerTarget.Fixed) throw CommandErrors.WRONG_TARGET.create(id(), "fixed")
                                copy(target = ServerTarget.Fixed(target.points - points().toSet()))
                            }
                        }
                    }
                }
                literal("selector") {
                    selectorArgument(EntityArgument.entities()) { selector ->
                        runs {
                            updateMarker(id) {
                                if (target !is ServerTarget.Entities) throw CommandErrors.WRONG_TARGET.create(
                                    id(), "entities"
                                )
                                copy(target = ServerTarget.Entities(selector()))
                            }
                        }
                    }
                }
            }
            literal("icon") {
                literal("default") {
                    runs {
                        updateAppearance(id) { copy(icon = MarkerAppearance.DEFAULT_ICON) }
                    }
                }
                literal("face") {
                    runs {
                        updateAppearance(id) { copy(icon = MarkerAppearance.PLAYER_FACE) }
                    }
                }
                argument("texture", ResourceLocationArgument.id()) { texture ->
                    runs {
                        updateAppearance(id) { copy(icon = texture()) }
                    }
                }
            }
            literal("arrow") {
                runs {
                    updateAppearance(id) { copy(arrow = null) }
                }
                literal("default") {
                    runs {
                        updateAppearance(id) { copy(arrow = MarkerAppearance.DEFAULT_ARROW) }
                    }
                }
                literal("face") {
                    runs {
                        updateAppearance(id) { copy(arrow = MarkerAppearance.PLAYER_FACE) }
                    }
                }
                argument("texture", ResourceLocationArgument.id()) { texture ->
                    runs {
                        updateAppearance(id) { copy(arrow = texture()) }
                    }
                }
            }
            literal("scale") {
                argument(
                    "scale", FloatArgumentType.floatArg(MarkerAppearance.MIN_SCALE, MarkerAppearance.MAX_SCALE)
                ) { scale ->
                    runs {
                        updateAppearance(id) { copy(scale = scale()) }
                    }
                }
            }
            literal("color") {
                literal("random") {
                    runs {
                        updateAppearance(id) { copy(color = MarkerAppearance.randomRGB()) }
                    }
                }
                argument("color", StringArgumentType.word()) { rawColor ->
                    runs {
                        updateAppearance(id) { copy(color = parseColor(rawColor())) }
                    }
                }
            }
            literal("blend") {
                argument(
                    "blend", FloatArgumentType.floatArg(MarkerAppearance.MIN_BLEND, MarkerAppearance.MAX_BLEND)
                ) { blend ->
                    runs {
                        updateAppearance(id) { copy(blend = blend()) }
                    }
                }
            }
            literal("entity_offset") {
                literal("reset") {
                    runs {
                        updateAppearance(id) { copy(entityOffset = MarkerAppearance.DEFAULT_OFFSET) }
                    }
                }
                argument("offset", DoubleArgumentType.doubleArg()) { offset ->
                    runs {
                        updateAppearance(id) { copy(entityOffset = offset()) }
                    }
                }
            }
            literal("hide_by_block") {
                argument("hide_by_block", BoolArgumentType.bool()) { hideByBlock ->
                    runs {
                        updateAppearance(id) { copy(hideByBlock = hideByBlock()) }
                    }
                }
            }
            literal("top_text") {
                runs {
                    updateMarker(id) { copy(label = label.copy(top = null)) }
                }
                argument("text", StringArgumentType.greedyString()) { text ->
                    runs {
                        updateMarker(id) { copy(label = label.copy(top = text())) }
                    }
                }
            }
            literal("bottom_text") {
                runs {
                    updateMarker(id) { copy(label = label.copy(bottom = null)) }
                }
                argument("text", StringArgumentType.greedyString()) { text ->
                    runs {
                        updateMarker(id) { copy(label = label.copy(bottom = text())) }
                    }
                }
            }
        }
    }

    private fun CommandContext<CommandSourceStack>.updateMarker(
        id: CommandContext<CommandSourceStack>.() -> String, block: ServerMarker.() -> ServerMarker
    ): Int {
        val id = id()
        val markers = ServerMarkers.of(source.server)
        val existing = markers[id] ?: throw CommandErrors.NOT_FOUND.create(id)
        markers.put(existing.block())
        return Command.SINGLE_SUCCESS
    }

    private fun CommandContext<CommandSourceStack>.updateAppearance(
        id: CommandContext<CommandSourceStack>.() -> String, block: MarkerAppearance.() -> MarkerAppearance
    ): Int = updateMarker(id) { copy(appearance = appearance.block()) }

    private operator fun List<GlobalVec3>.minus(other: Set<GlobalVec3>) =
        filter { pos -> other.none { pos.isClose(it) } }

    private fun parseColor(s: String): Int {
        val hex = s.removePrefix("#")
        if (hex.length != 6 || !hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
            throw CommandErrors.BAD_COLOR.create()
        }
        return hex.toInt(16)
    }
}