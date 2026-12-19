package com.npg418.markerlib.server

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.npg418.markerlib.common.GlobalVec3
import com.npg418.markerlib.common.MarkerTarget
import net.minecraft.commands.CommandSourceStack

sealed interface ServerTarget {
    fun resolve(source: CommandSourceStack, yOffset: Double): MarkerTarget

    data class Fixed(val points: List<GlobalVec3>) : ServerTarget {
        override fun resolve(source: CommandSourceStack, yOffset: Double) = MarkerTarget.Fixed(points)

        override fun toString(): String = points.toString()

        companion object {
            val CODEC: Codec<Fixed> = GlobalVec3.CODEC.listOf().xmap(::Fixed, Fixed::points)
        }
    }

    data class Entities(val selector: StoredEntitySelector) : ServerTarget {
        override fun resolve(source: CommandSourceStack, yOffset: Double): MarkerTarget = MarkerTarget.Entities(
            selector.entities(source).associate {
                it.uuid to GlobalVec3(
                    position = it.position().add(0.0, it.bbHeight + yOffset, 0.0),
                    dimension = it.level().dimension(),
                )
            },
        )

        override fun toString(): String = selector.toString()

        companion object {
            val CODEC: Codec<Entities> = StoredEntitySelector.CODEC.xmap(::Entities, Entities::selector)
        }
    }

    companion object {
        val CODEC: Codec<ServerTarget> = Codec.either(Fixed.CODEC, Entities.CODEC).xmap(
            { either -> either.map({ it }, { it }) },
            { target: ServerTarget ->
                when (target) {
                    is Fixed -> Either.left(target)
                    is Entities -> Either.right(target)
                }
            },
        )
    }
}