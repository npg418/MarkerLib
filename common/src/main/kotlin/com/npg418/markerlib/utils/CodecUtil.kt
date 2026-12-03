package com.npg418.markerlib.utils

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import java.util.*
import kotlin.jvm.optionals.getOrNull

fun <A : Any> Codec<A>.nullableFieldOf(name: String): MapCodec<A?> = optionalFieldOf(name).xmap(
    { it.getOrNull() },
    { Optional.ofNullable(it) },
)