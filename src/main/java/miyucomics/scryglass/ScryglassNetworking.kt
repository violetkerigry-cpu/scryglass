package miyucomics.scryglass

import miyucomics.scryglass.misc.ClientManager
import miyucomics.scryglass.misc.PlayerEntityMinterface
import miyucomics.scryglass.visions.AbstractVision
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext

object ScryglassNetworking {
	fun register(event: RegisterPayloadHandlersEvent) {
		val registrar = event.registrar("1")
		registrar.playToServer(DimensionsPayload.TYPE, DimensionsPayload.STREAM_CODEC, DimensionsPayload::handle)
		registrar.playToClient(PrimerPayload.TYPE, PrimerPayload.STREAM_CODEC, PrimerPayload::handle)
		registrar.playToClient(UpdatePayload.TYPE, UpdatePayload.STREAM_CODEC, UpdatePayload::handle)
	}

	fun sendDimensions(width: Double, height: Double, fov: Double) {
		PacketDistributor.sendToServer(DimensionsPayload(width, height, fov))
	}

	fun sendPrimer(player: ServerPlayer, visions: Map<Int, AbstractVision>) {
		PacketDistributor.sendToPlayer(player, PrimerPayload(visions.toMap()))
	}

	fun sendUpdate(player: ServerPlayer, removals: List<Int>, additions: Map<Int, AbstractVision>) {
		PacketDistributor.sendToPlayer(player, UpdatePayload(removals.toList(), additions.toMap()))
	}

	data class DimensionsPayload(val width: Double, val height: Double, val fov: Double) : CustomPacketPayload {
		override fun type() = TYPE

		companion object {
			val TYPE = CustomPacketPayload.Type<DimensionsPayload>(ScryglassMain.id("dimensions"))
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DimensionsPayload> = StreamCodec.of(
				{ buf, msg ->
					buf.writeDouble(msg.width)
					buf.writeDouble(msg.height)
					buf.writeDouble(msg.fov)
				},
				{ buf ->
					DimensionsPayload(buf.readDouble(), buf.readDouble(), buf.readDouble())
				}
			)

			fun handle(msg: DimensionsPayload, ctx: IPayloadContext) {
				ctx.enqueueWork {
					val player = ctx.player() as? ServerPlayer ?: return@enqueueWork
					(player as PlayerEntityMinterface).setWindowSize(Vec3(msg.width, msg.height, msg.fov))
				}
			}
		}
	}

	data class PrimerPayload(val visions: Map<Int, AbstractVision>) : CustomPacketPayload {
		override fun type() = TYPE

		companion object {
			val TYPE = CustomPacketPayload.Type<PrimerPayload>(ScryglassMain.id("full_sync"))
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, PrimerPayload> = StreamCodec.of(
				{ buf, msg ->
					buf.writeInt(msg.visions.size)
					msg.visions.forEach { (index, vision) ->
						buf.writeInt(index)
						vision.writeToBuf(buf)
					}
				},
				{ buf ->
					val count = buf.readInt()
					val map = mutableMapOf<Int, AbstractVision>()
					for (i in 0 until count) {
						map[buf.readInt()] = AbstractVision.createFromBuf(buf)
					}
					PrimerPayload(map)
				}
			)

			fun handle(msg: PrimerPayload, ctx: IPayloadContext) {
				ctx.enqueueWork {
					ClientManager.frame = msg.visions.toMutableMap()
				}
			}
		}
	}

	data class UpdatePayload(val removals: List<Int>, val additions: Map<Int, AbstractVision>) : CustomPacketPayload {
		override fun type() = TYPE

		companion object {
			val TYPE = CustomPacketPayload.Type<UpdatePayload>(ScryglassMain.id("update"))
			val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, UpdatePayload> = StreamCodec.of(
				{ buf, msg ->
					buf.writeInt(msg.removals.size)
					msg.removals.forEach(buf::writeInt)
					buf.writeInt(msg.additions.size)
					msg.additions.forEach { (index, vision) ->
						buf.writeInt(index)
						vision.writeToBuf(buf)
					}
				},
				{ buf ->
					val removals = List(buf.readInt()) { buf.readInt() }
					val additionCount = buf.readInt()
					val additions = mutableMapOf<Int, AbstractVision>()
					for (i in 0 until additionCount) {
						additions[buf.readInt()] = AbstractVision.createFromBuf(buf)
					}
					UpdatePayload(removals, additions)
				}
			)

			fun handle(msg: UpdatePayload, ctx: IPayloadContext) {
				ctx.enqueueWork {
					msg.removals.forEach(ClientManager.frame::remove)
					msg.additions.forEach { (index, vision) -> ClientManager.frame[index] = vision }
				}
			}
		}
	}
}
