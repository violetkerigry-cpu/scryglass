package miyucomics.scryglass

import miyucomics.scryglass.misc.PlayerEntityMinterface
import miyucomics.scryglass.misc.ScryglassActions
import miyucomics.scryglass.visions.*
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.FastColor
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.registries.NewRegistryEvent
import net.neoforged.neoforge.registries.RegisterEvent
import net.neoforged.neoforge.registries.RegistryBuilder
import org.joml.Vector3f

@Mod(ScryglassMain.MOD_ID)
class ScryglassMain(modBus: IEventBus) {
	init {
		ScryglassActions.init(modBus)

		modBus.addListener<NewRegistryEvent> { event ->
			event.register(VISION_REGISTRY)
		}
		modBus.addListener<RegisterEvent> { event ->
			event.register(VISION_REGISTRY_KEY) { helper ->
				helper.register(LineVision.TYPE.identifier, LineVision.TYPE)
				helper.register(TextVision.TYPE.identifier, TextVision.TYPE)
				helper.register(RectVision.TYPE.identifier, RectVision.TYPE)
			}
		}
		modBus.addListener(ScryglassNetworking::register)

		NeoForge.EVENT_BUS.addListener<PlayerEvent.PlayerLoggedInEvent> { event ->
			val player = event.entity as? ServerPlayer ?: return@addListener
			(player as PlayerEntityMinterface).getScryglassState().prime(player)
		}

		NeoForge.EVENT_BUS.addListener<PlayerEvent.Clone> { event ->
			if (!event.isWasDeath) return@addListener
			val oldPlayer = event.original as? PlayerEntityMinterface ?: return@addListener
			val newPlayer = event.entity as? PlayerEntityMinterface ?: return@addListener
			newPlayer.setWindowSize(oldPlayer.getWindowSize())
		}

		if (FMLEnvironment.dist == Dist.CLIENT) {
			ScryglassClient.init(modBus)
		}
	}

	companion object {
		const val MOD_ID = "scryglass"

		val VISION_REGISTRY_KEY: ResourceKey<Registry<VisionType<out AbstractVision>>> =
			ResourceKey.createRegistryKey(id("visions"))
		val VISION_REGISTRY: Registry<VisionType<out AbstractVision>> =
			RegistryBuilder(VISION_REGISTRY_KEY).create()

		fun id(string: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, string)

		fun floatVector(vec: Vec3) = Vector3f(vec.x.toFloat(), vec.y.toFloat(), vec.z.toFloat())
		fun interpretColor(vec: Vec3) =
			FastColor.ARGB32.color(255, (vec.x * 255).toInt(), (vec.y * 255).toInt(), (vec.z * 255).toInt())
	}
}
