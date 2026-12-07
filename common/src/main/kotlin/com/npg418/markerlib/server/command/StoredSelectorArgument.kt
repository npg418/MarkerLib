package com.npg418.markerlib.server.command

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.npg418.markerlib.server.StoredSelector
import net.minecraft.commands.arguments.EntityArgument
import java.util.concurrent.CompletableFuture

class StoredSelectorArgument private constructor(private val delegate: EntityArgument) : ArgumentType<StoredSelector> {
    override fun parse(reader: StringReader): StoredSelector {
        val start = reader.cursor
        val selector = delegate.parse(reader)
        return StoredSelector(selector, reader.string.substring(start, reader.cursor))
    }

    override fun <S> listSuggestions(
        context: CommandContext<S>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> = delegate.listSuggestions(context, builder)

    override fun getExamples(): Collection<String> = delegate.examples

    companion object {
        fun entities() = StoredSelectorArgument(EntityArgument.entities())
        fun players() = StoredSelectorArgument(EntityArgument.players())
    }
}