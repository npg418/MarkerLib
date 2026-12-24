package com.npg418.markerlib.client

import com.npg418.markerlib.client.render.Mark
import com.npg418.markerlib.utils.format
import net.minecraft.client.Minecraft
import kotlin.math.roundToInt

object LabelTokens {
    private val regex = Regex("""\{([\w:]+)}""")
    private val tokens = HashMap<String, (Mark) -> String?>()

    init {
        register("distance") { it.distance.roundToInt().toString() }
        register("position") { it.position.format() }
        register("name") {
            it.uuid?.let { uuid ->
                LiveEntities[uuid]?.displayName?.string
                    ?: Minecraft.getInstance().connection?.getPlayerInfo(uuid)?.profile?.name
            }
        }
    }

    fun register(key: String, resolver: (Mark) -> String?) {
        tokens[key] = resolver
    }

    fun expand(template: String, mark: Mark): String {
        if ('{' !in template) return template
        return regex.replace(template) { tokens[it.groupValues[1]]?.invoke(mark) ?: it.value }
    }
}