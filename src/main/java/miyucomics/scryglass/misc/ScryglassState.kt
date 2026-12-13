package miyucomics.scryglass.misc

import at.petrak.hexcasting.api.utils.asCompound
import miyucomics.scryglass.ScryglassMain.Companion.VISION_REGISTRY
import miyucomics.scryglass.ScryglassNetworking
import miyucomics.scryglass.visions.AbstractVision
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerPlayer

class ScryglassState(val frame: MutableMap<Int, AbstractVision>) {
	private val additions: MutableMap<Int, AbstractVision> = mutableMapOf()
	private val removals: MutableList<Int> = mutableListOf()

	constructor() : this(mutableMapOf())

	fun setVision(index: Int, vision: AbstractVision) {
		frame[index] = vision
		additions[index] = vision
		removals.remove(index)
	}

	fun removeVision(index: Int) {
		frame.remove(index)
		additions.remove(index)
		removals.add(index)
	}

	fun prime(player: ServerPlayer) {
		ScryglassNetworking.sendPrimer(player, frame)
	}

	fun push(player: ServerPlayer) {
		if (additions.isEmpty() && removals.isEmpty())
			return

		ScryglassNetworking.sendUpdate(player, removals, additions)

		additions.clear()
		removals.clear()
	}

	fun serialize(): ListTag {
		val list = ListTag()
		for ((index, vision) in frame) {
			list.add(CompoundTag().apply {
				putInt("index", index)
				putString("type", VISION_REGISTRY.getKey(vision.type)!!.toString())
				vision.writeToCompound(this)
			})
		}
		return list
	}

	companion object {
		@JvmStatic
		fun deserialize(list: ListTag): ScryglassState {
			return ScryglassState(list.map { it.asCompound }.associate { it.getInt("index") to AbstractVision.createFromNbt(it) }.toMutableMap())
		}
	}
}
