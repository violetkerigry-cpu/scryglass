package miyucomics.scryglass

import miyucomics.scryglass.misc.ClientManager
import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RenderGuiEvent
import net.neoforged.neoforge.common.NeoForge

object ScryglassClient {
	var previousWidth = 0
	var previousHeight = 0
	var previousFov = 0

	fun init(@Suppress("UNUSED_PARAMETER") modBus: IEventBus) {
		NeoForge.EVENT_BUS.addListener<RenderGuiEvent.Post> { event ->
			ClientManager.render(event.guiGraphics, event.partialTick.getGameTimeDeltaPartialTick(false))
		}

		NeoForge.EVENT_BUS.addListener<ClientTickEvent.Post> {
			val client = Minecraft.getInstance()
			if (client.level == null || client.connection == null) {
				previousWidth = 0
				previousHeight = 0
				previousFov = 0
				return@addListener
			}
			val width = client.window.guiScaledWidth
			val height = client.window.guiScaledHeight
			val fov = client.options.fov().get()
			if (width == previousWidth && height == previousHeight && fov == previousFov)
				return@addListener
			sendDimensions(client)
			previousWidth = width
			previousHeight = height
			previousFov = fov
		}
	}

	private fun sendDimensions(client: Minecraft) {
		ScryglassNetworking.sendDimensions(
			client.window.guiScaledWidth.toDouble(),
			client.window.guiScaledHeight.toDouble(),
			Mth.DEG_TO_RAD.toDouble() * client.options.fov().get().toDouble()
		)
	}
}
