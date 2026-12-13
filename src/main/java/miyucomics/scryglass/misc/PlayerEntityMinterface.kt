package miyucomics.scryglass.misc

import net.minecraft.world.phys.Vec3

interface PlayerEntityMinterface {
	fun getScryglassState(): ScryglassState
	fun getWindowSize(): Vec3
	fun setWindowSize(size: Vec3)
}
