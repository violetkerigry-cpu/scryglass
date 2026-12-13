package miyucomics.scryglass.visions

import miyucomics.scryglass.ScryglassMain.Companion.VISION_REGISTRY
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import com.mojang.math.Axis

abstract class AbstractVision(val type: VisionType<out AbstractVision>) {
	var scale: Float = 1f
	var rotation: Float = 0f

	fun render(drawContext: GuiGraphics, deltaTime: Float) {
		val matrices = drawContext.pose()
		matrices.pushPose()
		matrices.translate(Minecraft.getInstance().window.guiScaledWidth / 2.0, Minecraft.getInstance().window.guiScaledHeight / 2.0, 0.0)
		matrices.scale(scale, scale, scale)
		matrices.mulPose(Axis.ZN.rotation(rotation * 6.283f))
		renderCustom(matrices, drawContext, deltaTime)
		matrices.popPose()
	}

	fun writeToCompound(compound: CompoundTag) {
		compound.putFloat("scale", this.scale)
		compound.putFloat("rotation", this.rotation)
		writeNBTCustom(compound)
	}

	fun writeToBuf(buf: FriendlyByteBuf) {
		buf.writeResourceLocation(this.type.identifier)
		buf.writeFloat(this.scale)
		buf.writeFloat(this.rotation)
		writeBufCustom(buf)
	}

	abstract fun renderCustom(matrices: PoseStack, drawContext: GuiGraphics, deltaTime: Float)

	abstract fun writeNBTCustom(compound: CompoundTag)
	abstract fun readNBTCustom(compound: CompoundTag)

	abstract fun writeBufCustom(buf: FriendlyByteBuf)
	abstract fun readBufCustom(buf: FriendlyByteBuf)

	companion object {
		fun createFromNbt(compound: CompoundTag) = VISION_REGISTRY.get(ResourceLocation.parse(compound.getString("type")))!!.create().apply {
			this.scale = compound.getFloat("scale")
			this.rotation = compound.getFloat("rotation")
			this.readNBTCustom(compound)
		}

		fun createFromBuf(buf: FriendlyByteBuf) = VISION_REGISTRY.get(buf.readResourceLocation())!!.create().apply {
			this.scale = buf.readFloat()
			this.rotation = buf.readFloat()
			this.readBufCustom(buf)
		}
	}
}

fun <T> visionType(factory: (VisionType<T>) -> T, identifier: ResourceLocation): VisionType<T> where T : AbstractVision {
	return object : VisionType<T> {
		override val identifier = identifier
		override fun create() = factory(this)
	}
}

interface VisionType<T : AbstractVision> {
	val identifier: ResourceLocation
	fun create(): T
}