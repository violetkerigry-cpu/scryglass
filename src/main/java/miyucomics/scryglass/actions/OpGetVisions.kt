package miyucomics.scryglass.actions

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import miyucomics.scryglass.misc.PlayerEntityMinterface
import net.minecraft.server.level.ServerPlayer

object OpGetVisions : ConstMediaAction {
	override val argc = 0
	override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
		if (env.castingEntity !is ServerPlayer)
			throw MishapBadCaster()
		val scryglassState = (env.castingEntity!! as PlayerEntityMinterface).getScryglassState()
		return scryglassState.frame.map { DoubleIota(it.key.toDouble()) }.asActionResult
	}
}