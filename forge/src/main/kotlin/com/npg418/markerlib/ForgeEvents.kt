package com.npg418.markerlib

import com.npg418.markerlib.client.ClientMarkers
import com.npg418.markerlib.client.render.MarkerRenderer
import com.npg418.markerlib.datagen.ModItemModelProvider
import com.npg418.markerlib.datagen.ModLanguageProvider
import com.npg418.markerlib.server.ServerMarkers
import com.npg418.markerlib.server.command.MarkerCommand
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.data.event.GatherDataEvent
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.entity.living.LivingDeathEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.server.ServerStartedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod

@Mod.EventBusSubscriber(modid = MarkerLib.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
object CommonModEvents {
    @SubscribeEvent
    fun gatherData(e: GatherDataEvent) {
        val generator = e.generator
        val output = generator.packOutput
        val existingFileHelper = e.existingFileHelper

        generator.addProvider(e.includeClient(), ModItemModelProvider(output, existingFileHelper))
        generator.addProvider(e.includeClient(), ModLanguageProvider(output))
    }
}

@Mod.EventBusSubscriber(modid = MarkerLib.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
object CommonForgeEvents {
    private fun markers(level: Level): ServerMarkers? =
        if (level.isClientSide) null else level.server?.let(ServerMarkers::of)

    @SubscribeEvent
    fun onServerTick(e: TickEvent.ServerTickEvent) {
        if (e.phase == TickEvent.Phase.END) ServerMarkers.of(e.server).tick()
    }

    @SubscribeEvent
    fun onServerStarted(e: ServerStartedEvent) {
        ServerMarkers.of(e.server).markDirty()
    }

    @SubscribeEvent
    fun onEntityJoin(e: EntityJoinLevelEvent) {
        markers(e.level)?.markDirty()
    }

    @SubscribeEvent
    fun onEntityLeave(e: EntityLeaveLevelEvent) {
        markers(e.level)?.markDirty()
    }

    @SubscribeEvent
    fun onLivingDeath(e: LivingDeathEvent) {
        markers(e.entity.level())?.markDirty()
    }

    @SubscribeEvent
    fun onLogin(e: PlayerEvent.PlayerLoggedInEvent) {
        (e.entity as? ServerPlayer)?.let {
            ServerMarkers.of(it.server).apply {
                markDirty()
                syncTo(it)
            }
        }
    }

    @SubscribeEvent
    fun onLogout(e: PlayerEvent.PlayerLoggedOutEvent) {
        markers(e.entity.level())?.markDirty()
    }

    @SubscribeEvent
    fun onRegisterCommands(e: RegisterCommandsEvent) {
        MarkerCommand.register(e.dispatcher)
    }
}

@Mod.EventBusSubscriber(modid = MarkerLib.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.MOD)
object ClientModEvents {
    @SubscribeEvent
    fun onRegisterOverlays(e: RegisterGuiOverlaysEvent) {
        e.registerBelowAll("markers") { _, g, partialTicks, _, _ ->
            MarkerRenderer.render(g, ClientMarkers.all, partialTicks)
        }
    }
}

@Mod.EventBusSubscriber(modid = MarkerLib.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.FORGE)
object ClientForgeEvents {
    @SubscribeEvent
    fun onRenderLevel(e: RenderLevelStageEvent) {
        if (e.stage == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            MarkerRenderer.captureMatrices(e.projectionMatrix, e.poseStack.last().pose())
        }
    }

    @SubscribeEvent
    fun onLoggingOut(@Suppress("UNUSED_PARAMETER") e: ClientPlayerNetworkEvent.LoggingOut) {
        ClientMarkers.clear()
    }
}