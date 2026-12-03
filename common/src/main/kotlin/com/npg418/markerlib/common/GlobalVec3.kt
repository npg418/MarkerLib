package com.npg418.markerlib.common

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.npg418.markerlib.utils.VEC3_EPSILON
import com.npg418.markerlib.utils.isClose
import com.npg418.markerlib.utils.readVec3
import com.npg418.markerlib.utils.writeVec3
import net.minecraft.core.registries.Registries
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

data class GlobalVec3(val pos: Vec3, val dimension: ResourceKey<Level> = Level.OVERWORLD) {
    fun isClose(other: GlobalVec3, epsilon: Double = VEC3_EPSILON) =
        dimension == other.dimension && pos.isClose(other.pos, epsilon)

    override fun toString(): String = if (dimension != Level.OVERWORLD) "$pos@$dimension" else pos.toString()

    companion object {
        private val RECORD_CODEC: Codec<GlobalVec3> = RecordCodecBuilder.create { instance ->
            instance.group(
                Vec3.CODEC.fieldOf("pos").forGetter { it.pos },
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter { it.dimension },
            ).apply(instance, ::GlobalVec3)
        }

        val CODEC: Codec<GlobalVec3> = Codec.either(Vec3.CODEC, RECORD_CODEC).xmap(
            { either -> either.map({ GlobalVec3(it) }, { it }) },
            { dp -> if (dp.dimension == Level.OVERWORLD) Either.left(dp.pos) else Either.right(dp) },
        )
    }
}

fun FriendlyByteBuf.writeGlobalVec3(globalVec3: GlobalVec3) {
    with(globalVec3) {
        writeVec3(pos)
        writeNullable(dimension.takeIf { it != Level.OVERWORLD }) { b, d -> b.writeResourceKey(d) }
    }
}

fun FriendlyByteBuf.readGlobalVec3() = GlobalVec3(
    pos = readVec3(),
    dimension = readNullable { it.readResourceKey(Registries.DIMENSION) } ?: Level.OVERWORLD,
)