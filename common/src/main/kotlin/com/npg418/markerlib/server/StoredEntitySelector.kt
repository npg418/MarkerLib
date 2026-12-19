package com.npg418.markerlib.server

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.CommandSyntaxException
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.selector.EntitySelector
import net.minecraft.commands.arguments.selector.EntitySelectorParser
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity

class StoredEntitySelector(private val parsed: EntitySelector, val raw: String) {
    fun entities(source: CommandSourceStack): List<Entity> = parsed.findEntities(source)
    fun players(source: CommandSourceStack): List<ServerPlayer> = parsed.findPlayers(source)

    override fun toString(): String = raw

    companion object {
        val CODEC: Codec<StoredEntitySelector> = Codec.STRING.comapFlatMap(
            { raw ->
                try {
                    DataResult.success(parse(raw))
                } catch (e: CommandSyntaxException) {
                    DataResult.error { "Invalid selector '$raw': ${e.message}" }
                }
            },
            StoredEntitySelector::raw,
        )

        fun parse(raw: String): StoredEntitySelector =
            StoredEntitySelector(EntitySelectorParser(StringReader(raw)).parse(), raw)
    }
}