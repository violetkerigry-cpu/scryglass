package miyucomics.scryglass.visions

import net.minecraft.core.RegistryAccess

import miyucomics.scryglass.ScryglassMain.Companion.id
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import org.joml.Vector3f

class TextVision(visionType: VisionType<TextVision>) : AbstractVision(visionType) {
	lateinit var text: Component
	lateinit var position: Vector3f
	lateinit var justification: TextJustification

	constructor(text: Component, position: Vector3f, justification: TextJustification) : this(TYPE) {
		this.text = text
		this.position = position
		this.justification = justification
	}

	override fun renderCustom(matrices: PoseStack, drawContext: GuiGraphics, deltaTime: Float) {
		val width = Minecraft.getInstance().font.width(text)
		val xOffset = when (justification) {
			TextJustification.LEFT -> 0
			TextJustification.CENTER -> width / 2
			TextJustification.RIGHT -> width
		}

		val height = Minecraft.getInstance().font.lineHeight
		drawContext.drawString(Minecraft.getInstance().font, text, position.x.toInt() - xOffset, position.y.toInt() - height / 2, 0xff_ffffff.toInt())
	}

	override fun writeNBTCustom(compound: CompoundTag) {
		compound.putString("text", Component.Serializer.toJson(text, RegistryAccess.EMPTY))
		compound.putFloat("x", position.x)
		compound.putFloat("y", position.y)
		compound.putFloat("z", position.z)
		compound.putInt("justification", justification.ordinal)
	}

	override fun readNBTCustom(compound: CompoundTag) {
		text = Component.Serializer.fromJson(compound.getString("text"), RegistryAccess.EMPTY)!!
		position = Vector3f(compound.getFloat("x"), compound.getFloat("y"), compound.getFloat("z"))
		justification = enumValues<TextJustification>()[compound.getInt("justification")]
	}

	override fun writeBufCustom(buf: FriendlyByteBuf) {
		buf.writeUtf(Component.Serializer.toJson(text, RegistryAccess.EMPTY))
		buf.writeVector3f(position)
		buf.writeEnum(justification)
	}

	override fun readBufCustom(buf: FriendlyByteBuf) {
		text = Component.Serializer.fromJson(buf.readUtf(), RegistryAccess.EMPTY)!!
		position = buf.readVector3f()
		justification = buf.readEnum(TextJustification::class.java)
	}

	companion object {
		val TYPE = visionType(::TextVision, id("text"))
	}
}

enum class TextJustification {
	CENTER,
	LEFT,
	RIGHT
}