package com.npg418.markerlib.client.render

import com.npg418.markerlib.utils.component1
import com.npg418.markerlib.utils.component2
import com.npg418.markerlib.utils.component3
import com.npg418.markerlib.utils.minus
import net.minecraft.client.Minecraft
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Vector4f
import kotlin.math.abs
import kotlin.math.tan

data class ProjectedPoint(val x: Float, val y: Float, val behind: Boolean)

object Camera {
    private const val MIN_W = 1e-6f

    private val mc get() = Minecraft.getInstance()
    private val viewProjection = Matrix4f()
    private val scratch = Vector4f()
    val position: Vec3 get() = mc.gameRenderer.mainCamera.position
    var zoom = 1f
        private set

    fun distance(position: Vec3) = Camera.position.distanceTo(position)

    fun capture(projection: Matrix4f, view: Matrix4f) {
        viewProjection.set(projection).mul(view)
        val baseFov = Math.toRadians(mc.options.fov().get().toDouble())
        zoom = (projection.m11() * tan(baseFov / 2.0)).toFloat()
    }

    fun isBlocked(target: Vec3): Boolean {
        val level = mc.level ?: return false
        val entity = mc.cameraEntity ?: return false
        val from = position
        val to = target - (target - from).normalize().scale(.05)
        val hit = level.clip(
            ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity),
        )
        return hit.type != HitResult.Type.MISS
    }

    fun project(position: Vec3, screen: Screen): ProjectedPoint {
        val (vx, vy, vz) = position - Camera.position
        val v = scratch.set(
            vx.toFloat(),
            vy.toFloat(),
            vz.toFloat(),
            1f,
        ).mul(viewProjection)
        val behind = v.w < 0f
        val invW = 1f / (if (abs(v.w) < MIN_W) MIN_W else v.w)
        val flip = if (behind) -1f else 1f
        return ProjectedPoint(
            (v.x * invW * flip * 0.5f + 0.5f) * screen.width,
            (0.5f - v.y * invW * flip * 0.5f) * screen.height,
            behind,
        )
    }
}