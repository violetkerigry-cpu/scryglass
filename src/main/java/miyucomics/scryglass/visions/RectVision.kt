package miyucomics.scryglass.visions

import miyucomics.scryglass.ScryglassMain.Companion.id
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.RenderType
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import org.joml.Vector3f

class RectVision(visionType: VisionType<RectVision>) : AbstractVision(visionType) {
	private lateinit var position: Vector3f
	private lateinit var size: Vector3f
	private var color: Int = 0

	constructor(position: Vector3f, size: Vector3f, color: Int) : this(TYPE) {
		this.position = position
		this.size = size
		this.color = color
	}

	override fun renderCustom(matrices: PoseStack, drawContext: GuiGraphics, deltaTime: Float) {
		val buffer = drawContext.bufferSource().getBuffer(RenderType.guiOverlay())
		val matrix = matrices.last().pose()

		buffer.addVertex(matrix, position.x + size.x, position.y, 0f).setColor(color)
		buffer.addVertex(matrix, position.x + size.x, position.y - size.y, 0f).setColor(color)
		buffer.addVertex(matrix, position.x, position.y - size.y, 0f).setColor(color)
		buffer.addVertex(matrix, position.x, position.y, 0f).setColor(color)

		drawContext.flush()
	}

	override fun writeNBTCustom(compound: CompoundTag) {
		compound.putFloat("x", position.x)
		compound.putFloat("y", position.y)
		compound.putFloat("z", position.z)
		compound.putFloat("width", size.x)
		compound.putFloat("height", size.y)
		compound.putFloat("depth", size.z)
		compound.putInt("color", color)
	}

	override fun readNBTCustom(compound: CompoundTag) {
		position = Vector3f(compound.getFloat("x"), compound.getFloat("y"), compound.getFloat("z"))
		size = Vector3f(compound.getFloat("width"), compound.getFloat("height"), compound.getFloat("depth"))
		color = compound.getInt("color")
	}

	override fun writeBufCustom(buf: FriendlyByteBuf) {
		buf.writeVector3f(position)
		buf.writeVector3f(size)
		buf.writeInt(color)
	}

	override fun readBufCustom(buf: FriendlyByteBuf) {
		position = buf.readVector3f()
		size = buf.readVector3f()
		color = buf.readInt()
	}

	companion object {
		val TYPE = visionType(::RectVision, id("rect"))
	}
}